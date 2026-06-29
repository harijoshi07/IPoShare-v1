package com.example.iposhare_v1.ui.portfolio

private const val TEMPLATE_ACCOUNT_A = "template-a"
private const val TEMPLATE_ACCOUNT_B = "template-b"

internal fun sampleHoldingTemplates(): List<PortfolioHoldingUiModel> = listOf(
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_B,
        symbol = "SAHAS",
        companyName = "Sahas Urja",
        balanceUnits = 620,
        previousClosePrice = "704.50",
        lastTransactionPrice = "702.00",
        previousCloseValue = "4,36,790",
        lastTransactionValue = "4,35,240",
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_A,
        symbol = "SKYH",
        companyName = "Sky Hydro",
        balanceUnits = 180,
        previousClosePrice = "421.50",
        lastTransactionPrice = "420.00",
        previousCloseValue = "75,870",
        lastTransactionValue = "75,600",
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_A,
        symbol = "HML",
        companyName = "Himal Micro",
        balanceUnits = 320,
        previousClosePrice = "236.50",
        lastTransactionPrice = "234.00",
        previousCloseValue = "75,680",
        lastTransactionValue = "74,880",
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_A,
        symbol = "NRB",
        companyName = "Naya Rural",
        balanceUnits = 150,
        previousClosePrice = "360.00",
        lastTransactionPrice = "360.00",
        previousCloseValue = "54,000",
        lastTransactionValue = "54,000",
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_B,
        symbol = "NABIL",
        companyName = "Nabil Bank",
        balanceUnits = 90,
        previousClosePrice = "534.00",
        lastTransactionPrice = "532.00",
        previousCloseValue = "48,060",
        lastTransactionValue = "47,880",
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_B,
        symbol = "SIL",
        companyName = "Sagarmatha Insurance",
        balanceUnits = 290,
        previousClosePrice = "157.50",
        lastTransactionPrice = "155.00",
        previousCloseValue = "45,675",
        lastTransactionValue = "44,950",
    ),
)

internal fun sampleApplicationTemplates(): List<PortfolioApplicationUiModel> = listOf(
    PortfolioApplicationUiModel(
        id = PortfolioApplicationUiId(
            TEMPLATE_ACCOUNT_A,
            PortfolioApplicationSourceUiModel.Current,
            1,
        ),
        accountId = TEMPLATE_ACCOUNT_A,
        accountLabel = "Applicant A",
        companyName = "Green Valley FPO",
        symbol = "GVFPO",
        audience = "General Public",
        appliedUnits = 20,
        allottedUnits = null,
        amount = "Rs 2,000.00",
        statusDetail = "Bank verified",
        outcome = PortfolioApplicationOutcome.Pending,
        detailState = PortfolioApplicationDetailState.Loaded,
    ),
    PortfolioApplicationUiModel(
        id = PortfolioApplicationUiId(
            TEMPLATE_ACCOUNT_B,
            PortfolioApplicationSourceUiModel.Migrated,
            2,
        ),
        accountId = TEMPLATE_ACCOUNT_B,
        accountLabel = "Applicant B",
        companyName = "Himal Power IPO",
        symbol = "HPO",
        audience = "Local",
        appliedUnits = 10,
        allottedUnits = 10,
        amount = "Rs 1,000.00",
        statusDetail = "Completed",
        outcome = PortfolioApplicationOutcome.Allotted,
        detailState = PortfolioApplicationDetailState.Loaded,
    ),
    PortfolioApplicationUiModel(
        id = PortfolioApplicationUiId(
            TEMPLATE_ACCOUNT_A,
            PortfolioApplicationSourceUiModel.Current,
            3,
        ),
        accountId = TEMPLATE_ACCOUNT_A,
        accountLabel = "Applicant A",
        companyName = "Naya Laghubitta IPO",
        symbol = "NLIPO",
        audience = "General Public",
        appliedUnits = 10,
        allottedUnits = 0,
        amount = "Rs 1,000.00",
        statusDetail = "Insufficient balance",
        outcome = PortfolioApplicationOutcome.Rejected,
        detailState = PortfolioApplicationDetailState.Loaded,
    ),
)

internal fun sampleActivityDays(
    accountOffset: Int,
): List<PortfolioActivityDayUiModel> = List(33) { index ->
    val intensity = when {
        index % 11 == 7 -> PortfolioActivityIntensity.High
        index % 7 == 4 -> PortfolioActivityIntensity.Medium
        index % 4 == 1 -> PortfolioActivityIntensity.Low
        else -> PortfolioActivityIntensity.None
    }
    PortfolioActivityDayUiModel(
        id = "day-$index",
        label = "May ${index + 1}",
        intensity = intensity,
        transactionCount = if ((index + accountOffset) % 9 == 0) 2 else 0,
        applicationCount = if ((index + accountOffset) % 10 == 0) 1 else 0,
    )
}
