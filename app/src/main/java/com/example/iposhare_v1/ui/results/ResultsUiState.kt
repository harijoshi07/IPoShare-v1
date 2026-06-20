package com.example.iposhare_v1.ui.results

import com.example.iposhare_v1.domain.model.PublicIssue

internal data class ResultsUiState(
    val issues: List<PublicIssue> = emptyList(),
    val visibleIssues: List<PublicIssue> = emptyList(),
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val refreshError: ResultsRefreshError? = null,
    val searchQuery: String = "",
    val statusFilter: ResultsStatusFilter = ResultsStatusFilter.All,
    val issueTypeFilter: ResultsIssueTypeFilter = ResultsIssueTypeFilter.All,
    val boid: String = "",
    val activeSavedBoidEnding: String? = null,
    val saveLocally: Boolean = true,
    val savedAccounts: List<SavedBoidAccount> = emptyList(),
    val selectedAccountIds: Set<String> = emptySet(),
)

internal enum class ResultsStatusFilter {
    All,
    Published,
    ExpectedSoon,
    Pending,
}

internal enum class ResultsIssueTypeFilter {
    All,
    Ipo,
    Fpo,
    RightShare,
    MutualFund,
    Debenture,
}

internal enum class ResultsRefreshError {
    CacheUnavailable,
    RefreshFailed,
}
