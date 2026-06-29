package com.example.iposhare_v1.ui.portfolio

internal data class PortfolioUiState(
    val isApplicantDataReady: Boolean = false,
    val accounts: List<PortfolioAccountUiModel> = emptyList(),
    val cachedAccounts: List<PortfolioCachedAccountUiModel> = emptyList(),
    val selectedAccountId: String? = null,
    val selectedHomeSection: PortfolioHomeSection = PortfolioHomeSection.Overview,
    val summary: PortfolioSummaryUiModel? = null,
    val concentration: List<PortfolioConcentrationUiModel> = emptyList(),
    val topHoldingsConcentrationBasisPoints: Int = 0,
    val applicationOutcomes: PortfolioApplicationOutcomeSummary? = null,
    val holdings: List<PortfolioHoldingUiModel> = emptyList(),
    val applications: List<PortfolioApplicationUiModel> = emptyList(),
    val filteredHoldings: List<PortfolioHoldingUiModel> = emptyList(),
    val filteredApplications: List<PortfolioApplicationUiModel> = emptyList(),
    val holdingSummary: PortfolioSummaryUiModel? = null,
    val activityDays: List<PortfolioActivityDayUiModel> = emptyList(),
    val applicationFilters: PortfolioApplicationFilters = PortfolioApplicationFilters(),
    val holdingFilters: PortfolioHoldingFilters = PortfolioHoldingFilters(),
    val applicationFilterDraft: PortfolioApplicationFilters = PortfolioApplicationFilters(),
    val holdingFilterDraft: PortfolioHoldingFilters = PortfolioHoldingFilters(),
    val activeSheet: PortfolioSheet? = null,
    val isRefreshing: Boolean = false,
    val refreshError: PortfolioRefreshError? = null,
    val holdingRefreshError: PortfolioRefreshError? = null,
    val applicationRefreshError: PortfolioRefreshError? = null,
    val cacheState: PortfolioCacheState = PortfolioCacheState.Loading,
    val holdingCacheState: PortfolioCacheState = PortfolioCacheState.Loading,
    val applicationCacheState: PortfolioCacheState = PortfolioCacheState.Loading,
    val isOnline: Boolean = false,
    val lastSyncLabel: String? = null,
    val holdingLastSyncLabel: String? = null,
    val applicationLastSyncLabel: String? = null,
    val isSampleData: Boolean = true,
) {
    val isPreLogin: Boolean
        get() = isApplicantDataReady && accounts.isEmpty()

    val selectedAccountLabel: String
        get() = selectedAccountId
            ?.let { selectedId ->
                accounts.firstOrNull { account -> account.id == selectedId }?.displayName
            }
            ?: "All accounts"

    fun dataSubtitle(accountLabel: String): String =
        if (isSampleData) {
            "Sample data • $accountLabel"
        } else {
            "$accountLabel • ${lastSyncLabel ?: "Not synced"}"
        }

    fun holdingDataSubtitle(accountLabel: String): String =
        if (isSampleData) {
            "Sample data • $accountLabel"
        } else {
            "$accountLabel • ${holdingLastSyncLabel ?: "Not synced"}"
        }

    fun applicationDataSubtitle(accountLabel: String): String =
        if (isSampleData) {
            "Sample data • $accountLabel"
        } else {
            "$accountLabel • ${applicationLastSyncLabel ?: "Not synced"}"
        }
}

internal data class PortfolioApplicationFilters(
    val accountId: String? = null,
    val outcome: PortfolioApplicationOutcome? = null,
)

internal data class PortfolioHoldingFilters(
    val accountId: String? = null,
    val sort: PortfolioHoldingSort = PortfolioHoldingSort.ValueHighToLow,
)

internal enum class PortfolioHomeSection {
    Overview,
    Holdings,
    Applications,
}

internal enum class PortfolioSheet {
    ApplicationFilters,
    HoldingFilters,
}

internal enum class PortfolioRefreshError {
    Offline,
    AuthenticationFailed,
    SyncFailed,
}

internal enum class PortfolioCacheState {
    Loading,
    Available,
    Empty,
    Offline,
    Error,
}

internal sealed interface PortfolioEffect {
    data class ShowSnackbar(val message: String) : PortfolioEffect
}
