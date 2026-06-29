package com.example.iposhare_v1.ui.portfolio

private const val ACCOUNT_A = "applicant-a"
private const val ACCOUNT_B = "applicant-b"

internal fun portfolioSampleState(selectedAccountId: String? = null): PortfolioUiState {
    val accounts = listOf(
        PortfolioAccountUiModel(ACCOUNT_A, "Applicant A"),
        PortfolioAccountUiModel(ACCOUNT_B, "Applicant B"),
    )
    val applications = sampleApplications()
        .filterForAccount(selectedAccountId) { it.accountId }
    val holdings = sampleHoldings()
        .filterForAccount(selectedAccountId) { it.accountId }

    return PortfolioUiState(
        accounts = accounts,
        selectedAccountId = selectedAccountId,
        summary = sampleSummary(selectedAccountId),
        concentration = sampleConcentration(selectedAccountId),
        topHoldingsConcentrationBasisPoints = when (selectedAccountId) {
            ACCOUNT_A -> 6100
            ACCOUNT_B -> 5740
            else -> 5250
        },
        applicationOutcomes = if (selectedAccountId == null) {
            PortfolioApplicationOutcomeSummary(
                pendingCount = 3,
                allottedCount = 6,
                rejectedCount = 2,
            )
        } else {
            PortfolioApplicationOutcomeSummary(
                pendingCount = applications.count {
                    it.outcome == PortfolioApplicationOutcome.Pending
                },
                allottedCount = applications.count {
                    it.outcome == PortfolioApplicationOutcome.Allotted
                },
                rejectedCount = applications.count {
                    it.outcome == PortfolioApplicationOutcome.Rejected
                },
            )
        },
        holdings = holdings,
        applications = applications,
        activityDays = sampleActivityDays(selectedAccountId),
    )
}

private fun sampleSummary(accountId: String?): PortfolioSummaryUiModel = when (accountId) {
    ACCOUNT_A -> PortfolioSummaryUiModel(
        previousCloseValue = "Rs 3.12L",
        lastTransactionValue = "Rs 3.06L",
        holdingCount = 11,
        applicationCount = 6,
    )
    ACCOUNT_B -> PortfolioSummaryUiModel(
        previousCloseValue = "Rs 1.70L",
        lastTransactionValue = "Rs 1.65L",
        holdingCount = 7,
        applicationCount = 5,
    )
    else -> PortfolioSummaryUiModel(
        previousCloseValue = "Rs 4.82L",
        lastTransactionValue = "Rs 4.71L",
        holdingCount = 18,
        applicationCount = 11,
    )
}

private fun sampleConcentration(accountId: String?): List<PortfolioConcentrationUiModel> =
    when (accountId) {
        ACCOUNT_A -> listOf(
            PortfolioConcentrationUiModel("HML", 2200),
            PortfolioConcentrationUiModel("NRB", 1680),
            PortfolioConcentrationUiModel("SIL", 1240),
            PortfolioConcentrationUiModel("Others", 4880),
        )
        ACCOUNT_B -> listOf(
            PortfolioConcentrationUiModel("SAHAS", 1940),
            PortfolioConcentrationUiModel("SKYH", 1520),
            PortfolioConcentrationUiModel("NABIL", 1080),
            PortfolioConcentrationUiModel("Others", 5460),
        )
        else -> listOf(
            PortfolioConcentrationUiModel("HML", 1590),
            PortfolioConcentrationUiModel("NRB", 1120),
            PortfolioConcentrationUiModel("SIL", 960),
            PortfolioConcentrationUiModel("Others", 6330),
        )
    }

private fun sampleHoldings(): List<PortfolioHoldingUiModel> = listOf(
    PortfolioHoldingUiModel(
        accountId = ACCOUNT_B,
        symbol = "SAHAS",
        companyName = "Sahas Urja",
        balanceUnits = 620,
        previousClosePrice = "704.50",
        lastTransactionPrice = "702.00",
        previousCloseValue = "4,36,790",
        lastTransactionValue = "4,35,240",
    ),
    PortfolioHoldingUiModel(
        accountId = ACCOUNT_A,
        symbol = "SKYH",
        companyName = "Sky Hydro",
        balanceUnits = 180,
        previousClosePrice = "421.50",
        lastTransactionPrice = "420.00",
        previousCloseValue = "75,870",
        lastTransactionValue = "75,600",
    ),
    PortfolioHoldingUiModel(
        accountId = ACCOUNT_A,
        symbol = "HML",
        companyName = "Himal Micro",
        balanceUnits = 320,
        previousClosePrice = "236.50",
        lastTransactionPrice = "234.00",
        previousCloseValue = "75,680",
        lastTransactionValue = "74,880",
    ),
    PortfolioHoldingUiModel(
        accountId = ACCOUNT_A,
        symbol = "NRB",
        companyName = "Naya Rural",
        balanceUnits = 150,
        previousClosePrice = "360.00",
        lastTransactionPrice = "360.00",
        previousCloseValue = "54,000",
        lastTransactionValue = "54,000",
    ),
    PortfolioHoldingUiModel(
        accountId = ACCOUNT_B,
        symbol = "NABIL",
        companyName = "Nabil Bank",
        balanceUnits = 90,
        previousClosePrice = "534.00",
        lastTransactionPrice = "532.00",
        previousCloseValue = "48,060",
        lastTransactionValue = "47,880",
    ),
    PortfolioHoldingUiModel(
        accountId = ACCOUNT_B,
        symbol = "SIL",
        companyName = "Sagarmatha Insurance",
        balanceUnits = 290,
        previousClosePrice = "157.50",
        lastTransactionPrice = "155.00",
        previousCloseValue = "45,675",
        lastTransactionValue = "44,950",
    ),
)

private fun sampleApplications(): List<PortfolioApplicationUiModel> = listOf(
    PortfolioApplicationUiModel(
        accountId = ACCOUNT_A,
        companyName = "Green Valley FPO",
        symbol = "GVFPO",
        audience = "General Public",
        appliedUnits = 20,
        allottedUnits = null,
        statusDetail = "Bank verified",
        outcome = PortfolioApplicationOutcome.Pending,
    ),
    PortfolioApplicationUiModel(
        accountId = ACCOUNT_B,
        companyName = "Himal Power IPO",
        symbol = "HPO",
        audience = "Local",
        appliedUnits = 10,
        allottedUnits = 10,
        statusDetail = "Completed",
        outcome = PortfolioApplicationOutcome.Allotted,
    ),
    PortfolioApplicationUiModel(
        accountId = ACCOUNT_A,
        companyName = "Naya Laghubitta IPO",
        symbol = "NLIPO",
        audience = "General Public",
        appliedUnits = 10,
        allottedUnits = 0,
        statusDetail = "Insufficient balance",
        outcome = PortfolioApplicationOutcome.Rejected,
    ),
)

private fun sampleActivityDays(accountId: String?): List<PortfolioActivityDayUiModel> =
    List(33) { index ->
        val intensity = when {
            index % 11 == 7 -> PortfolioActivityIntensity.High
            index % 7 == 4 -> PortfolioActivityIntensity.Medium
            index % 4 == 1 -> PortfolioActivityIntensity.Low
            else -> PortfolioActivityIntensity.None
        }
        val accountOffset = if (accountId == ACCOUNT_B) 1 else 0
        PortfolioActivityDayUiModel(
            id = "day-$index",
            label = "May ${index + 1}",
            intensity = intensity,
            transactionCount = if ((index + accountOffset) % 9 == 0) 2 else 0,
            applicationCount = if ((index + accountOffset) % 10 == 0) 1 else 0,
        )
    }

private inline fun <T> List<T>.filterForAccount(
    accountId: String?,
    accountSelector: (T) -> String,
): List<T> = if (accountId == null) this else filter { accountSelector(it) == accountId }
