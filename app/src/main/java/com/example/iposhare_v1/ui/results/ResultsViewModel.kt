package com.example.iposhare_v1.ui.results

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iposhare_v1.domain.model.IssueType
import com.example.iposhare_v1.domain.model.PublicIssue
import com.example.iposhare_v1.domain.model.ResultAvailability
import com.example.iposhare_v1.domain.repository.PublicIssueRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val STATE_STOP_TIMEOUT_MILLIS = 5_000L

internal class ResultsViewModel(
    private val repository: PublicIssueRepository,
) : ViewModel() {
    private val controls = MutableStateFlow(ResultsControls())
    private val refreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    private var hasRequestedInitialRefresh = false

    private val catalogLoad = repository.observeIssues()
        .map<List<PublicIssue>, CatalogLoad> { issues -> CatalogLoad.Loaded(issues) }
        .onStart { emit(CatalogLoad.Loading) }
        .catch { emit(CatalogLoad.Failed) }

    val uiState: StateFlow<ResultsUiState> = combine(
        catalogLoad,
        controls,
        refreshState,
    ) { catalog, currentControls, currentRefresh ->
        val issues = (catalog as? CatalogLoad.Loaded)?.issues.orEmpty()
        ResultsUiState(
            issues = issues,
            visibleIssues = issues.filterForResults(currentControls),
            isInitialLoading = catalog is CatalogLoad.Loading,
            isRefreshing = currentRefresh is RefreshState.Refreshing,
            refreshError = when {
                catalog is CatalogLoad.Failed -> ResultsRefreshError.CacheUnavailable
                currentRefresh is RefreshState.Failed -> ResultsRefreshError.RefreshFailed
                else -> null
            },
            searchQuery = currentControls.searchQuery,
            statusFilter = currentControls.statusFilter,
            issueTypeFilter = currentControls.issueTypeFilter,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STATE_STOP_TIMEOUT_MILLIS),
        initialValue = ResultsUiState(),
    )

    fun refresh() {
        if (refreshState.value is RefreshState.Refreshing) return

        viewModelScope.launch {
            refreshState.value = RefreshState.Refreshing
            refreshState.value = if (repository.refresh().isSuccess) {
                RefreshState.Idle
            } else {
                RefreshState.Failed
            }
        }
    }

    fun refreshOnFirstOpen() {
        if (hasRequestedInitialRefresh) return

        hasRequestedInitialRefresh = true
        refresh()
    }

    fun onSearchQueryChange(query: String) {
        controls.update { current -> current.copy(searchQuery = query) }
    }

    fun applyFilters(
        status: ResultsStatusFilter,
        issueType: ResultsIssueTypeFilter,
    ) {
        controls.update { current ->
            current.copy(
                statusFilter = status,
                issueTypeFilter = issueType,
            )
        }
    }

    fun clearSearch() {
        controls.update { current -> current.copy(searchQuery = "") }
    }
}

private data class ResultsControls(
    val searchQuery: String = "",
    val statusFilter: ResultsStatusFilter = ResultsStatusFilter.All,
    val issueTypeFilter: ResultsIssueTypeFilter = ResultsIssueTypeFilter.All,
)

private sealed interface CatalogLoad {
    data object Loading : CatalogLoad
    data class Loaded(val issues: List<PublicIssue>) : CatalogLoad
    data object Failed : CatalogLoad
}

private sealed interface RefreshState {
    data object Idle : RefreshState
    data object Refreshing : RefreshState
    data object Failed : RefreshState
}

private fun List<PublicIssue>.filterForResults(
    controls: ResultsControls,
): List<PublicIssue> = filter { issue ->
    issue.resultAvailability != ResultAvailability.NotApplicable &&
        issue.matchesQuery(controls.searchQuery) &&
        issue.matchesStatus(controls.statusFilter) &&
        issue.matchesType(controls.issueTypeFilter)
}

private fun PublicIssue.matchesQuery(query: String): Boolean {
    val normalizedQuery = query.trim().lowercase()
    if (normalizedQuery.isEmpty()) return true

    val words = companyName.split(Regex("\\s+"))
    val initials = words.mapNotNull { word -> word.firstOrNull() }.joinToString("").lowercase()
    return companyName.lowercase().contains(normalizedQuery) ||
        symbol.lowercase().startsWith(normalizedQuery) ||
        issueManager?.lowercase()?.contains(normalizedQuery) == true ||
        initials.startsWith(normalizedQuery)
}

private fun PublicIssue.matchesStatus(filter: ResultsStatusFilter): Boolean = when (filter) {
    ResultsStatusFilter.All -> true
    ResultsStatusFilter.Published -> resultAvailability == ResultAvailability.Published
    ResultsStatusFilter.ExpectedSoon -> resultAvailability == ResultAvailability.ExpectedSoon
    ResultsStatusFilter.Pending -> resultAvailability == ResultAvailability.Pending
}

private fun PublicIssue.matchesType(filter: ResultsIssueTypeFilter): Boolean = when (filter) {
    ResultsIssueTypeFilter.All -> true
    ResultsIssueTypeFilter.Ipo -> type == IssueType.Ipo
    ResultsIssueTypeFilter.Fpo -> type == IssueType.Fpo
    ResultsIssueTypeFilter.RightShare -> type == IssueType.RightShare
    ResultsIssueTypeFilter.MutualFund -> type == IssueType.MutualFund
    ResultsIssueTypeFilter.Debenture -> type == IssueType.Debenture
}
