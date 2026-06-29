package com.example.iposhare_v1.ui.portfolio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iposhare_v1.domain.connectivity.ConnectivityMonitor
import com.example.iposhare_v1.domain.model.PortfolioAccountId
import com.example.iposhare_v1.domain.model.PortfolioAccountRefreshOutcome
import com.example.iposhare_v1.domain.model.PortfolioRefreshPolicy
import com.example.iposhare_v1.domain.model.PortfolioSyncFailure
import com.example.iposhare_v1.domain.model.SavedApplicant
import com.example.iposhare_v1.domain.repository.ApplicantRepository
import com.example.iposhare_v1.domain.repository.PortfolioRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.time.Clock

internal class PortfolioViewModel(
    applicantRepository: ApplicantRepository,
    private val portfolioRepository: PortfolioRepository,
    private val connectivityMonitor: ConnectivityMonitor,
    private val currentEpochMillis: () -> Long = {
        Clock.System.now().toEpochMilliseconds()
    },
) : ViewModel() {
    private val localState = MutableStateFlow(PortfolioLocalState())
    private val effectChannel = Channel<PortfolioEffect>(Channel.BUFFERED)
    val effects = effectChannel.receiveAsFlow()
    private var refreshJob: Job? = null
    private var applicationDetailQueueJob: Job? = null
    private var applicationsOpen = false
    private var forcedRefreshPending = false
    private val applicantLoad = applicantRepository.observeApplicants()
        .map<List<SavedApplicant>, ApplicantLoad> { ApplicantLoad.Loaded(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ApplicantLoad.Loading,
        )

    val uiState: StateFlow<PortfolioUiState> = combine(
        applicantLoad,
        portfolioRepository.observePortfolio(),
        localState,
        connectivityMonitor.isOnline,
    ) { load, snapshot, local, isOnline ->
        val savedApplicants = (load as? ApplicantLoad.Loaded)?.applicants.orEmpty()
        toPortfolioUiState(
            savedApplicants,
            snapshot,
            local,
            isOnline,
            load is ApplicantLoad.Loaded,
            currentEpochMillis(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PortfolioUiState(),
    )
    private val applicationDetailQueue by lazy {
        PortfolioApplicationDetailQueue(
            repository = portfolioRepository,
            connectivityMonitor = connectivityMonitor,
            applications = { uiState.value.applicationDetailQueueItems },
            currentEpochMillis = currentEpochMillis,
            updateState = ::updateApplicationDetailStates,
            onAuthenticationFailure = {
                localState.update {
                    it.copy(applicationDetailAuthenticationFailed = true)
                }
            },
        )
    }

    init {
        viewModelScope.launch {
            combine(
                applicantLoad.map { load ->
                    (load as? ApplicantLoad.Loaded)
                        ?.applicants
                        .orEmpty()
                        .map { PortfolioAccountId(it.id) }
                },
                connectivityMonitor.isOnline,
            ) { accountIds, isOnline -> accountIds to isOnline }
                .distinctUntilChanged()
                .collect { (accountIds, isOnline) ->
                    applicationDetailQueue.wake()
                    if (accountIds.isNotEmpty() && isOnline) {
                        requestRefresh(
                            accountIds = accountIds,
                            policy = PortfolioRefreshPolicy.IfStale(),
                            showFailureFeedback = false,
                        )
                    }
                }
        }
        viewModelScope.launch {
            uiState.map { state -> state.applicationDetailQueueItems.map { it.id } }
                .distinctUntilChanged()
                .collect {
                    if (applicationsOpen) applicationDetailQueue.wake()
                }
        }
    }

    fun refresh() {
        val accountIds = uiState.value.accounts.map { PortfolioAccountId(it.id) }
        if (accountIds.isEmpty()) return
        if (!connectivityMonitor.hasValidatedInternet()) {
            localState.update {
                it.copy(refreshErrorOverride = PortfolioRefreshError.Offline)
            }
            effectChannel.trySend(PortfolioEffect.ShowSnackbar(REFRESH_OFFLINE_MESSAGE))
            return
        }
        requestRefresh(
            accountIds = accountIds,
            policy = PortfolioRefreshPolicy.Force,
            showFailureFeedback = true,
        )
    }

    fun selectHomeAccount(accountId: String?) {
        localState.update {
            it.copy(
                selectedAccountId = accountId,
                refreshErrorOverride = null,
            )
        }
    }

    fun openApplicationFilters() {
        localState.update {
            it.copy(
                applicationFilterDraft = it.applicationFilters,
                activeSheet = PortfolioSheet.ApplicationFilters,
            )
        }
    }

    fun selectApplicationFilterAccount(accountId: String?) {
        localState.update {
            it.copy(applicationFilterDraft = it.applicationFilterDraft.copy(accountId = accountId))
        }
    }

    fun selectApplicationOutcome(outcome: PortfolioApplicationOutcome?) {
        localState.update {
            it.copy(applicationFilterDraft = it.applicationFilterDraft.copy(outcome = outcome))
        }
    }

    fun resetApplicationFilterDraft() {
        localState.update { it.copy(applicationFilterDraft = PortfolioApplicationFilters()) }
    }

    fun applyApplicationFilters() {
        localState.update {
            it.copy(
                applicationFilters = it.applicationFilterDraft,
                activeSheet = null,
            )
        }
        applicationDetailQueue.wake()
    }

    fun openHoldingFilters() {
        localState.update {
            it.copy(
                holdingFilterDraft = it.holdingFilters,
                activeSheet = PortfolioSheet.HoldingFilters,
            )
        }
    }

    fun selectHoldingFilterAccount(accountId: String?) {
        localState.update {
            it.copy(
                holdingFilterDraft = it.holdingFilterDraft.copy(accountId = accountId),
                refreshErrorOverride = null,
            )
        }
    }

    fun selectHoldingSort(sort: PortfolioHoldingSort) {
        localState.update {
            it.copy(holdingFilterDraft = it.holdingFilterDraft.copy(sort = sort))
        }
    }

    fun resetHoldingFilterDraft() {
        localState.update { it.copy(holdingFilterDraft = PortfolioHoldingFilters()) }
    }

    fun applyHoldingFilters() {
        localState.update {
            it.copy(
                holdingFilters = it.holdingFilterDraft,
                activeSheet = null,
            )
        }
    }

    fun dismissFilterSheet() {
        localState.update { it.copy(activeSheet = null) }
    }

    fun onApplicationVisible(id: PortfolioApplicationUiId) {
        applicationDetailQueue.prioritize(id)
    }

    fun setApplicationsOpen(open: Boolean) {
        if (applicationsOpen == open) return
        applicationsOpen = open
        if (open) {
            applicationDetailQueueJob = viewModelScope.launch {
                applicationDetailQueue.run()
            }
        } else {
            applicationDetailQueueJob?.cancel()
            applicationDetailQueueJob = null
            applicationDetailQueue.reset()
            localState.update { it.copy(applicationDetailLoads = emptyMap()) }
        }
    }

    private fun updateApplicationDetailStates(
        ids: Collection<PortfolioApplicationUiId>,
        state: PortfolioApplicationDetailState,
    ) {
        if (ids.isEmpty()) return
        localState.update { current ->
            current.copy(
                applicationDetailLoads = current.applicationDetailLoads +
                    ids.associateWith { state },
            )
        }
    }

    private fun rescanApplicationDetails(manual: Boolean) {
        if (applicationsOpen) {
            applicationDetailQueue.requestRescan(manual)
        }
    }

    private fun onPortfolioRefreshCompleted(policy: PortfolioRefreshPolicy) {
        rescanApplicationDetails(manual = policy is PortfolioRefreshPolicy.Force)
    }

    private fun requestRefresh(
        accountIds: List<PortfolioAccountId>,
        policy: PortfolioRefreshPolicy,
        showFailureFeedback: Boolean,
    ) {
        if (refreshJob?.isActive == true) {
            if (policy is PortfolioRefreshPolicy.Force) forcedRefreshPending = true
            return
        }
        refreshJob = viewModelScope.launch {
            localState.update {
                it.copy(
                    isRefreshRequested = true,
                    refreshErrorOverride = null,
                    applicationDetailAuthenticationFailed = false,
                )
            }
            try {
                val result = portfolioRepository.refresh(accountIds, policy)
                onPortfolioRefreshCompleted(policy)
                val failures = result.accounts.flatMap { it.datasets }.mapNotNull { it.failure }
                val hasFailure = result.accounts.any {
                    it.outcome == PortfolioAccountRefreshOutcome.Failed ||
                        it.outcome == PortfolioAccountRefreshOutcome.PartiallyRefreshed
                }
                if (hasFailure) {
                    val error = if (failures.any {
                            it == PortfolioSyncFailure.CredentialsUnavailable ||
                                it == PortfolioSyncFailure.AuthenticationExpired
                        }
                    ) {
                        PortfolioRefreshError.AuthenticationFailed
                    } else {
                        PortfolioRefreshError.SyncFailed
                    }
                    localState.update { it.copy(refreshErrorOverride = error) }
                    if (showFailureFeedback) {
                        effectChannel.trySend(
                            PortfolioEffect.ShowSnackbar(REFRESH_FAILED_MESSAGE),
                        )
                    }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (_: Exception) {
                localState.update {
                    it.copy(refreshErrorOverride = PortfolioRefreshError.SyncFailed)
                }
                if (showFailureFeedback) {
                    effectChannel.trySend(PortfolioEffect.ShowSnackbar(REFRESH_FAILED_MESSAGE))
                }
            } finally {
                val runPendingForce = forcedRefreshPending &&
                    currentCoroutineContext().isActive
                forcedRefreshPending = false
                refreshJob = null
                localState.update { it.copy(isRefreshRequested = false) }
                if (runPendingForce) {
                    requestRefresh(
                        accountIds = uiState.value.accounts.map {
                            PortfolioAccountId(it.id)
                        },
                        policy = PortfolioRefreshPolicy.Force,
                        showFailureFeedback = true,
                    )
                }
            }
        }
    }
}

internal data class PortfolioLocalState(
    val selectedAccountId: String? = null,
    val applicationFilters: PortfolioApplicationFilters = PortfolioApplicationFilters(),
    val holdingFilters: PortfolioHoldingFilters = PortfolioHoldingFilters(),
    val applicationFilterDraft: PortfolioApplicationFilters = PortfolioApplicationFilters(),
    val holdingFilterDraft: PortfolioHoldingFilters = PortfolioHoldingFilters(),
    val activeSheet: PortfolioSheet? = null,
    val isRefreshRequested: Boolean = false,
    val refreshErrorOverride: PortfolioRefreshError? = null,
    val applicationDetailAuthenticationFailed: Boolean = false,
    val applicationDetailLoads: Map<
        PortfolioApplicationUiId,
        PortfolioApplicationDetailState,
    > = emptyMap(),
)

private const val REFRESH_OFFLINE_MESSAGE =
    "Internet connection is required to refresh Portfolio."
private const val REFRESH_FAILED_MESSAGE =
    "Could not fully refresh Portfolio. Cached data is still available."

private sealed interface ApplicantLoad {
    data object Loading : ApplicantLoad
    data class Loaded(val applicants: List<SavedApplicant>) : ApplicantLoad
}
