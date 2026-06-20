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
    val activeResultIssue: PublicIssue? = null,
    val singleCheck: SingleResultCheckUiState = SingleResultCheckUiState.Idle,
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

internal sealed interface SingleResultCheckUiState {
    data object Idle : SingleResultCheckUiState
    data object Checking : SingleResultCheckUiState
    data class Allotted(val quantity: Long?) : SingleResultCheckUiState
    data object NotAllotted : SingleResultCheckUiState
    data object NotFound : SingleResultCheckUiState
    data class ConfirmCdscFallback(
        val reason: CdscFallbackReason,
    ) : SingleResultCheckUiState
}

internal enum class CdscFallbackReason {
    UnsupportedProvider,
    TechnicalFailure,
}
