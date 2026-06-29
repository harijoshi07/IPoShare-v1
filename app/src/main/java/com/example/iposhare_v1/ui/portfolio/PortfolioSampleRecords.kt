package com.example.iposhare_v1.ui.portfolio

private const val TEMPLATE_ACCOUNT_A = "template-a"
private const val TEMPLATE_ACCOUNT_B = "template-b"

internal fun sampleHoldingTemplates(): List<PortfolioHoldingUiModel> = listOf(
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_B,
        symbol = "SAHAS",
        companyName = "Sahas Urja",
        balanceUnits = 620,
        previousClosePrice = "687.00",
        lastTransactionPrice = "704.50",
        previousCloseValue = "4,25,940",
        lastTransactionValue = "4,36,790",
        valueChange = "10,850",
        valueDirection = PortfolioValueDirection.Up,
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_A,
        symbol = "SKYH",
        companyName = "Sky Hydro",
        balanceUnits = 180,
        previousClosePrice = "412.00",
        lastTransactionPrice = "421.50",
        previousCloseValue = "74,160",
        lastTransactionValue = "75,870",
        valueChange = "1,710",
        valueDirection = PortfolioValueDirection.Up,
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_A,
        symbol = "HML",
        companyName = "Himal Micro",
        balanceUnits = 320,
        previousClosePrice = "240.00",
        lastTransactionPrice = "236.50",
        previousCloseValue = "76,800",
        lastTransactionValue = "75,680",
        valueChange = "-1,120",
        valueDirection = PortfolioValueDirection.Down,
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
        valueChange = "0",
        valueDirection = PortfolioValueDirection.Flat,
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_B,
        symbol = "NABIL",
        companyName = "Nabil Bank",
        balanceUnits = 90,
        previousClosePrice = "528.00",
        lastTransactionPrice = "534.00",
        previousCloseValue = "47,520",
        lastTransactionValue = "48,060",
        valueChange = "540",
        valueDirection = PortfolioValueDirection.Up,
    ),
    PortfolioHoldingUiModel(
        accountId = TEMPLATE_ACCOUNT_B,
        symbol = "SIL",
        companyName = "Sagarmatha Insurance",
        balanceUnits = 290,
        previousClosePrice = "160.00",
        lastTransactionPrice = "157.50",
        previousCloseValue = "46,400",
        lastTransactionValue = "45,675",
        valueChange = "-725",
        valueDirection = PortfolioValueDirection.Down,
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
        appliedUnits = 10,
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
