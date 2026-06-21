package com.example.iposhare_v1.ui.issues

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iposhare_v1.domain.connectivity.ConnectivityMonitor
import com.example.iposhare_v1.domain.model.PublicIssue
import com.example.iposhare_v1.domain.repository.PublicIssueRefreshPolicy
import com.example.iposhare_v1.domain.repository.PublicIssueRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import kotlin.time.Clock

private const val STATE_STOP_TIMEOUT_MILLIS = 5_000L
private const val INITIAL_LOADING_DELAY_MILLIS = 250L
private const val ENTRY_CACHE_TTL_MILLIS = 2 * 60 * 60 * 1_000L
private const val RECONNECT_CACHE_TTL_MILLIS = 15 * 60 * 1_000L
private const val MANUAL_REFRESH_COOLDOWN_MILLIS = 2_000L
private val NepalTimeZone = TimeZone.of("Asia/Kathmandu")

internal class IssuesViewModel(
    private val repository: PublicIssueRepository,
    private val connectivityMonitor: ConnectivityMonitor,
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
    private val today: () -> LocalDate = {
        Clock.System.todayIn(NepalTimeZone)
    },
) : ViewModel() {
    private val controls = MutableStateFlow(IssuesControls())
    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    private val delayedLoadingVisible = MutableStateFlow(false)
    private val effectChannel = Channel<IssuesEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()

    private var refreshJob: Job? = null
    private var delayedLoadingJob: Job? = null
    private var activeRefreshWillFetch = false
    private var forcedRefreshPending = false
    private var lastManualRefreshEpochMillis: Long? = null
    private var lastObservedOnline = connectivityMonitor.isOnline.value
    private var hasObservedConnectivity = false

    private val catalogLoad = repository.observeIssues()
        .map<List<PublicIssue>, CatalogLoad> { issues -> CatalogLoad.Loaded(issues) }
        .onStart { emit(CatalogLoad.Loading) }
        .catch { emit(CatalogLoad.Failed) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = CatalogLoad.Loading,
        )

    private val catalogPresentation = combine(
        catalogLoad,
        delayedLoadingVisible,
    ) { load, showDelayedLoading ->
        CatalogPresentation(load, showDelayedLoading)
    }

    val uiState: StateFlow<IssuesUiState> = combine(
        catalogPresentation,
        controls,
        refreshState,
        connectivityMonitor.isOnline,
    ) { catalogState, currentControls, currentRefresh, isOnline ->
        val catalog = catalogState.load
        val issues = (catalog as? CatalogLoad.Loaded)
            ?.issues
            .orEmpty()
            .toIssuesCatalog(today())
        IssuesUiState(
            issues = issues,
            visibleIssues = issues.filter(currentControls),
            openCount = issues.count { issue -> issue.tone == IssueTone.Open },
            upcomingCount = issues.count { issue -> issue.tone == IssueTone.Upcoming },
            isCatalogReady = catalog !is CatalogLoad.Loading,
            isInitialLoading = catalog is CatalogLoad.Loading &&
                catalogState.showDelayedLoading,
            isRefreshing = currentRefresh is RefreshState.Refreshing,
            refreshError = when {
                catalog is CatalogLoad.Failed -> IssuesRefreshError.CacheUnavailable
                currentRefresh is RefreshState.Failed -> IssuesRefreshError.RefreshFailed
                else -> null
            },
            isOnline = isOnline,
            searchQuery = currentControls.searchQuery,
            statusFilter = currentControls.statusFilter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_STOP_TIMEOUT_MILLIS),
        initialValue = IssuesUiState(),
    )

    fun onIssuesEntered() {
        scheduleDelayedInitialLoading()
        requestRefresh(
            policy = PublicIssueRefreshPolicy.IfStale(ENTRY_CACHE_TTL_MILLIS),
            showOfflineFeedback = false,
        )
    }

    fun onConnectivityChanged(isOnline: Boolean) {
        if (!hasObservedConnectivity) {
            hasObservedConnectivity = true
            lastObservedOnline = isOnline
            return
        }
        val recovered = !lastObservedOnline && isOnline
        lastObservedOnline = isOnline
        if (recovered) {
            requestRefresh(
                policy = PublicIssueRefreshPolicy.IfStale(RECONNECT_CACHE_TTL_MILLIS),
                showOfflineFeedback = false,
            )
        }
    }

    fun refresh() {
        val now = currentEpochMillis()
        val elapsed = lastManualRefreshEpochMillis?.let { lastRefresh -> now - lastRefresh }
        if (elapsed != null && elapsed >= 0L && elapsed < MANUAL_REFRESH_COOLDOWN_MILLIS) {
            return
        }
        lastManualRefreshEpochMillis = now
        requestRefresh(
            policy = PublicIssueRefreshPolicy.Force,
            showOfflineFeedback = true,
        )
    }

    fun onSearchQueryChange(query: String) {
        controls.update { current -> current.copy(searchQuery = query) }
    }

    fun clearSearch() {
        controls.update { current -> current.copy(searchQuery = "") }
    }

    fun onStatusFilterChange(filter: IssuesStatusFilter) {
        controls.update { current -> current.copy(statusFilter = filter) }
    }

    private fun requestRefresh(
        policy: PublicIssueRefreshPolicy,
        showOfflineFeedback: Boolean,
    ) {
        if (refreshJob?.isActive == true) {
            if (policy is PublicIssueRefreshPolicy.Force && !activeRefreshWillFetch) {
                forcedRefreshPending = true
            }
            return
        }
        if (!connectivityMonitor.hasValidatedInternet()) {
            if (showOfflineFeedback) {
                effectChannel.trySend(IssuesEffect.ShowSnackbar(REFRESH_OFFLINE_MESSAGE))
            }
            return
        }

        activeRefreshWillFetch = policy is PublicIssueRefreshPolicy.Force
        refreshJob = viewModelScope.launch {
            try {
                if (policy is PublicIssueRefreshPolicy.IfStale) {
                    val cacheInfo = repository.getCacheInfo().getOrNull()
                    if (
                        cacheInfo != null &&
                        !cacheInfo.isStale(currentEpochMillis(), policy.maxAgeMillis)
                    ) {
                        refreshState.value = RefreshState.Idle
                        return@launch
                    }
                }

                forcedRefreshPending = false
                activeRefreshWillFetch = true
                refreshState.value = RefreshState.Refreshing
                val refreshed = repository.refresh(policy).isSuccess
                refreshState.value = if (refreshed) RefreshState.Idle else RefreshState.Failed
                if (!refreshed) {
                    effectChannel.trySend(IssuesEffect.ShowSnackbar(REFRESH_FAILED_MESSAGE))
                }
            } finally {
                val runPendingForce = forcedRefreshPending
                forcedRefreshPending = false
                activeRefreshWillFetch = false
                refreshJob = null
                if (runPendingForce) {
                    requestRefresh(
                        policy = PublicIssueRefreshPolicy.Force,
                        showOfflineFeedback = true,
                    )
                }
            }
        }
    }

    private fun scheduleDelayedInitialLoading() {
        if (catalogLoad.value !is CatalogLoad.Loading) {
            delayedLoadingVisible.value = false
            return
        }
        if (delayedLoadingJob?.isActive == true) return

        delayedLoadingVisible.value = false
        delayedLoadingJob = viewModelScope.launch {
            delay(INITIAL_LOADING_DELAY_MILLIS)
            if (catalogLoad.value is CatalogLoad.Loading) {
                delayedLoadingVisible.value = true
            }
            delayedLoadingJob = null
        }
    }
}

private data class IssuesControls(
    val searchQuery: String = "",
    val statusFilter: IssuesStatusFilter = IssuesStatusFilter.All,
)

private fun List<IssueCardModel>.filter(controls: IssuesControls): List<IssueCardModel> =
    filter { issue ->
        issue.matchesQuery(controls.searchQuery) &&
            when (controls.statusFilter) {
                IssuesStatusFilter.All -> true
                IssuesStatusFilter.Open -> issue.tone == IssueTone.Open
                IssuesStatusFilter.Upcoming -> issue.tone == IssueTone.Upcoming
            }
    }

private fun IssueCardModel.matchesQuery(query: String): Boolean {
    val normalizedQuery = query.trim().lowercase()
    if (normalizedQuery.isEmpty()) return true
    return company.lowercase().contains(normalizedQuery) ||
        meta.substringBefore(" • ").lowercase().startsWith(normalizedQuery)
}

private sealed interface CatalogLoad {
    data object Loading : CatalogLoad
    data class Loaded(val issues: List<PublicIssue>) : CatalogLoad
    data object Failed : CatalogLoad
}

private data class CatalogPresentation(
    val load: CatalogLoad,
    val showDelayedLoading: Boolean,
)

private sealed interface RefreshState {
    data object Idle : RefreshState
    data object Refreshing : RefreshState
    data object Failed : RefreshState
}

private const val REFRESH_OFFLINE_MESSAGE =
    "Internet connection is required to refresh public issues."
private const val REFRESH_FAILED_MESSAGE =
    "Could not refresh public issues. Cached issues are still available."
