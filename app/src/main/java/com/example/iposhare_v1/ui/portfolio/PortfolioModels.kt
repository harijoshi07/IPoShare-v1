package com.example.iposhare_v1.ui.portfolio

internal data class PortfolioAccountUiModel(
    val id: String,
    val displayName: String,
)

internal data class PortfolioSummaryUiModel(
    val previousCloseValue: String,
    val lastTransactionValue: String,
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
)

internal data class PortfolioApplicationUiModel(
    val accountId: String,
    val companyName: String,
    val symbol: String,
    val audience: String,
    val appliedUnits: Long,
    val allottedUnits: Long?,
    val statusDetail: String,
    val outcome: PortfolioApplicationOutcome,
)

internal data class PortfolioActivityDayUiModel(
    val id: String,
    val label: String,
    val intensity: PortfolioActivityIntensity,
    val transactionCount: Int,
    val applicationCount: Int,
)

internal enum class PortfolioApplicationOutcome {
    Pending,
    Allotted,
    Rejected,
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
