package com.example.iposhare_v1.ui.portfolio

import java.text.NumberFormat
import java.util.Locale

private const val TEMPLATE_ACCOUNT_A = "template-a"
private const val TEMPLATE_ACCOUNT_B = "template-b"

private val PreviewPortfolioAccounts = listOf(
    PortfolioAccountUiModel("applicant-a", "Applicant A"),
    PortfolioAccountUiModel("applicant-b", "Applicant B"),
)

internal fun portfolioSampleState(
    selectedAccountId: String? = null,
): PortfolioUiState = portfolioSampleState(
    accounts = PreviewPortfolioAccounts,
    selectedAccountId = selectedAccountId,
)

internal fun portfolioSampleState(
    accounts: List<PortfolioAccountUiModel>,
    selectedAccountId: String? = null,
): PortfolioUiState {
    if (accounts.isEmpty()) return PortfolioUiState(isApplicantDataReady = true)

    val normalizedSelectedId = selectedAccountId?.takeIf { selectedId ->
        accounts.any { account -> account.id == selectedId }
    }
    val allHoldings = accounts.flatMapIndexed { index, account ->
        sampleHoldingTemplates()
            .filter { it.accountId == templateAccountId(index) }
            .map { holding -> holding.copy(accountId = account.id) }
    }
    val allApplications = accounts.flatMapIndexed { index, account ->
        sampleApplicationTemplates()
            .filter { it.accountId == templateAccountId(index) }
            .map { application ->
                application.copy(
                    id = application.id.copy(accountId = account.id),
                    accountId = account.id,
                    accountLabel = account.displayName,
                )
            }
    }
    val holdings = allHoldings.filterForAccount(normalizedSelectedId) { it.accountId }
    val applications = allApplications.filterForAccount(normalizedSelectedId) { it.accountId }
    val concentration = holdings.toConcentration()

    return PortfolioUiState(
        isApplicantDataReady = true,
        accounts = accounts,
        selectedAccountId = normalizedSelectedId,
        summary = portfolioSummary(holdings, applications),
        concentration = concentration,
        topHoldingsConcentrationBasisPoints = holdings
            .sortedByDescending { it.lastTransactionValue.numericPortfolioValue() }
            .take(5)
            .sumOf { it.lastTransactionValue.numericPortfolioValue() }
            .let { topValue ->
                val total = holdings.sumOf { it.lastTransactionValue.numericPortfolioValue() }
                if (total > 0L) (topValue * 10_000L / total).toInt() else 0
            },
        applicationOutcomes = applications.toOutcomeSummary(),
        holdings = holdings,
        applications = applications,
        filteredHoldings = holdings,
        filteredApplications = applications,
        holdingSummary = portfolioSummary(holdings, applications),
        activityDays = sampleActivityDays(
            accountOffset = normalizedSelectedId
                ?.let { selectedId -> accounts.indexOfFirst { it.id == selectedId } }
                ?.coerceAtLeast(0)
                ?: 0,
        ),
        activityRangeLabel = "May",
        cacheState = PortfolioCacheState.Available,
        holdingCacheState = PortfolioCacheState.Available,
        applicationCacheState = PortfolioCacheState.Available,
        isOnline = true,
    )
}

internal fun portfolioSummary(
    holdings: List<PortfolioHoldingUiModel>,
    applications: List<PortfolioApplicationUiModel>,
): PortfolioSummaryUiModel {
    val previousValue = holdings.sumOf { it.previousCloseValue.numericPortfolioValue() }
    val currentValue = holdings.sumOf { it.lastTransactionValue.numericPortfolioValue() }
    val difference = currentValue - previousValue
    return PortfolioSummaryUiModel(
        previousCloseValue = previousValue.formatNpr(),
        lastTransactionValue = currentValue.formatNpr(),
        valueChange = difference.formatNpr(),
        valueDirection = difference.toValueDirection(),
        upCount = holdings.count { it.valueDirection == PortfolioValueDirection.Up },
        downCount = holdings.count { it.valueDirection == PortfolioValueDirection.Down },
        flatCount = holdings.count { it.valueDirection == PortfolioValueDirection.Flat },
        holdingCount = holdings.size,
        applicationCount = applications.size,
    )
}

internal fun List<PortfolioApplicationUiModel>.toOutcomeSummary() =
    PortfolioApplicationOutcomeSummary(
        pendingCount = count { it.outcome == PortfolioApplicationOutcome.Pending },
        allottedCount = count { it.outcome == PortfolioApplicationOutcome.Allotted },
        rejectedCount = count { it.outcome == PortfolioApplicationOutcome.Rejected },
        unknownCount = count { it.outcome == PortfolioApplicationOutcome.Unknown },
    )

private fun List<PortfolioHoldingUiModel>.toConcentration(): List<PortfolioConcentrationUiModel> {
    val total = sumOf { it.lastTransactionValue.numericPortfolioValue() }
    if (total <= 0L) return emptyList()

    val ranked = sortedByDescending { it.lastTransactionValue.numericPortfolioValue() }
    val leaders = ranked.take(3).map { holding ->
        PortfolioConcentrationUiModel(
            symbol = holding.symbol,
            shareBasisPoints = (
                holding.lastTransactionValue.numericPortfolioValue() * 10_000L / total
                ).toInt(),
        )
    }
    val leaderShare = leaders.sumOf { it.shareBasisPoints }
    return leaders + PortfolioConcentrationUiModel(
        symbol = "Others",
        shareBasisPoints = (10_000 - leaderShare).coerceAtLeast(0),
    )
}

private fun templateAccountId(index: Int): String =
    if (index % 2 == 0) TEMPLATE_ACCOUNT_A else TEMPLATE_ACCOUNT_B

internal fun String.numericPortfolioValue(): Long =
    filter(Char::isDigit).toLongOrNull() ?: 0L

private fun Long.formatNpr(): String =
    "Rs ${NumberFormat.getIntegerInstance(Locale("en", "IN")).format(this)}"

private fun Long.toValueDirection(): PortfolioValueDirection = when {
    this > 0L -> PortfolioValueDirection.Up
    this < 0L -> PortfolioValueDirection.Down
    else -> PortfolioValueDirection.Flat
}

private inline fun <T> List<T>.filterForAccount(
    accountId: String?,
    accountSelector: (T) -> String,
): List<T> = if (accountId == null) this else filter { accountSelector(it) == accountId }
