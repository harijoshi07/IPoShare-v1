package com.example.iposhare_v1.ui.portfolio

internal data class PortfolioAccountUiModel(
    val id: String,
    val displayName: String,
)

internal data class PortfolioCachedAccountUiModel(
    val accountId: String,
    val previousCloseValueMinor: Long?,
    val lastTransactionValueMinor: Long?,
    val valuationHistory: List<PortfolioCachedValuationUiModel>,
    val holdings: List<PortfolioCachedHoldingUiModel>,
    val transactions: List<PortfolioCachedTransactionUiModel>,
    val applications: List<PortfolioCachedApplicationUiModel>,
    val syncStatus: PortfolioAccountSyncUiModel,
)

internal data class PortfolioCachedValuationUiModel(
    val recordedAtEpochMillis: Long,
    val previousCloseValueMinor: Long,
    val lastTransactionValueMinor: Long,
)

internal data class PortfolioCachedHoldingUiModel(
    val symbol: String,
    val companyName: String,
    val balanceUnits: Long,
    val previousClosePriceMinor: Long?,
    val lastTransactionPriceMinor: Long?,
    val previousCloseValueMinor: Long?,
    val lastTransactionValueMinor: Long?,
)

internal data class PortfolioCachedTransactionUiModel(
    val symbol: String,
    val companyName: String,
    val occurredAtEpochMillis: Long,
    val code: String,
    val description: String,
    val transactionUnits: Long,
    val creditUnits: Long,
    val debitUnits: Long,
    val balanceAfterUnits: Long,
)

internal data class PortfolioCachedApplicationUiModel(
    val source: PortfolioApplicationSourceUiModel,
    val remoteId: Long,
    val companyName: String,
    val symbol: String,
    val shareGroupName: String?,
    val shareTypeName: String?,
    val subGroupName: String?,
    val statusName: String,
    val outcome: PortfolioCachedApplicationOutcomeUiModel,
    val detail: PortfolioCachedApplicationDetailUiModel?,
)

internal data class PortfolioCachedApplicationDetailUiModel(
    val appliedAtEpochMillis: Long,
    val issueClosedAtEpochMillis: Long?,
    val appliedUnits: Long,
    val receivedUnits: Long?,
    val amountMinor: Long,
    val statusDescription: String?,
    val remarks: String?,
    val reason: String?,
    val outcome: PortfolioCachedApplicationOutcomeUiModel,
)

internal enum class PortfolioApplicationSourceUiModel {
    Current,
    Migrated,
}

internal enum class PortfolioCachedApplicationOutcomeUiModel {
    Pending,
    Allotted,
    Rejected,
    Unknown,
}

internal data class PortfolioAccountSyncUiModel(
    val isRefreshing: Boolean,
    val lastAttemptAtEpochMillis: Long?,
    val lastSuccessfulFullSyncAtEpochMillis: Long?,
    val datasets: List<PortfolioDatasetSyncUiModel>,
)

internal data class PortfolioDatasetSyncUiModel(
    val dataset: PortfolioDatasetUiModel,
    val lastSuccessfulSyncAtEpochMillis: Long?,
    val failure: PortfolioSyncFailureUiModel?,
)

internal enum class PortfolioDatasetUiModel {
    Holdings,
    Transactions,
    CurrentApplications,
    MigratedApplications,
}

internal enum class PortfolioSyncFailureUiModel {
    CredentialsUnavailable,
    AuthenticationExpired,
    Network,
    InvalidResponse,
    Unknown,
}

internal data class PortfolioSummaryUiModel(
    val previousCloseValue: String,
    val lastTransactionValue: String,
    val valueChange: String,
    val valueDirection: PortfolioValueDirection,
    val upCount: Int,
    val downCount: Int,
    val flatCount: Int,
    val holdingCount: Int,
    val applicationCount: Int,
)

internal data class PortfolioConcentrationUiModel(
    val symbol: String,
    val shareBasisPoints: Int,
)

internal data class PortfolioApplicationOutcomeSummary(
    val pendingCount: Int,
    val allottedCount: Int,
    val rejectedCount: Int,
    val unknownCount: Int = 0,
)

internal data class PortfolioHoldingUiModel(
    val accountId: String,
    val symbol: String,
    val companyName: String,
    val balanceUnits: Long,
    val previousClosePrice: String,
    val lastTransactionPrice: String,
    val previousCloseValue: String,
    val lastTransactionValue: String,
    val valueChange: String,
    val valueDirection: PortfolioValueDirection,
)

internal enum class PortfolioValueDirection {
    Up,
    Down,
    Flat,
}

internal data class PortfolioApplicationUiModel(
    val id: PortfolioApplicationUiId,
    val accountId: String,
    val accountLabel: String,
    val companyName: String,
    val symbol: String,
    val audience: String,
    val appliedUnits: Long?,
    val allottedUnits: Long?,
    val amount: String?,
    val statusDetail: String,
    val outcome: PortfolioApplicationOutcome,
    val detailState: PortfolioApplicationDetailState,
)

internal data class PortfolioApplicationUiId(
    val accountId: String,
    val source: PortfolioApplicationSourceUiModel,
    val remoteId: Long,
)

internal enum class PortfolioApplicationDetailState {
    Queued,
    Loading,
    Retrying,
    Loaded,
    Unavailable,
}

internal data class PortfolioActivityDayUiModel(
    val id: String,
    val label: String,
    val intensity: PortfolioActivityIntensity,
    val transactionCount: Int,
    val applicationCount: Int,
)

internal data class PortfolioActivityEventUiModel(
    val id: String,
    val occurredAtEpochMillis: Long,
    val title: String,
    val detail: String,
    val accountLabel: String,
    val occurredLabel: String,
    val kind: PortfolioActivityKind,
)

internal enum class PortfolioActivityKind {
    Transaction,
    Application,
}

internal enum class PortfolioApplicationOutcome {
    Pending,
    Allotted,
    Rejected,
    Unknown,
}

internal enum class PortfolioActivityIntensity {
    None,
    Low,
    Medium,
    High,
}

internal enum class PortfolioHoldingSort {
    ValueHighToLow,
    ValueLowToHigh,
}
