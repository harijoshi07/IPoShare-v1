package com.example.iposhare_v1.ui.issues

internal data class IssuesUiState(
    val issues: List<IssueCardModel> = emptyList(),
    val visibleIssues: List<IssueCardModel> = emptyList(),
    val openCount: Int = 0,
    val upcomingCount: Int = 0,
    val isCatalogReady: Boolean = false,
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val refreshError: IssuesRefreshError? = null,
    val isOnline: Boolean = false,
    val searchQuery: String = "",
    val statusFilter: IssuesStatusFilter = IssuesStatusFilter.All,
)

internal enum class IssuesStatusFilter {
    All,
    Open,
    Upcoming,
}

internal enum class IssuesRefreshError {
    CacheUnavailable,
    RefreshFailed,
}

internal sealed interface IssuesEffect {
    data class ShowSnackbar(val message: String) : IssuesEffect
}
