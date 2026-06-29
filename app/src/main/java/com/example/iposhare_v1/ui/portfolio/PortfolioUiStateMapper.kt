package com.example.iposhare_v1.ui.portfolio

import com.example.iposhare_v1.domain.model.PortfolioSnapshot
import com.example.iposhare_v1.domain.model.SavedApplicant
import java.text.NumberFormat
import java.util.Locale
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private val NepalTimeZone = TimeZone.of("Asia/Kathmandu")
private typealias AccountHolding = Pair<String, PortfolioCachedHoldingUiModel>

internal fun toPortfolioUiState(
    applicants: List<SavedApplicant>,
    snapshot: PortfolioSnapshot,
    local: PortfolioLocalState,
    isOnline: Boolean,
    isApplicantDataReady: Boolean,
    currentEpochMillis: Long,
): PortfolioUiState {
    if (!isApplicantDataReady) {
        return PortfolioUiState(
            isOnline = isOnline,
        )
    }
    val accountData = snapshot.accounts.associateBy { it.accountId.value }
    val accounts = applicants.map { applicant ->
        PortfolioAccountUiModel(
            id = applicant.id,
            displayName = applicant.name,
        )
    }
    if (accounts.isEmpty()) {
        return PortfolioUiState(
            isApplicantDataReady = true,
            isOnline = isOnline,
        )
    }

    val accountIds = accounts.map { it.id }.toSet()
    val selectedAccountId = local.selectedAccountId?.takeIf { it in accountIds }
    val applicationFilters = local.applicationFilters.validated(accountIds)
    val cachedAccounts = applicants.map { applicant ->
        accountData[applicant.id].toCachedAccount(applicant.id)
    }
    val selectedCache = cachedAccounts.filter { account ->
        selectedAccountId == null || account.accountId == selectedAccountId
    }
    val homeHoldings = selectedCache
        .flatMap { account -> account.holdings.map { account.accountId to it } }
        .aggregateHoldings()
    val holdingFilterAccountId = local.holdingFilters.accountId?.takeIf { it in accountIds }
    val holdingSelectedCache = cachedAccounts
        .filter { holdingFilterAccountId == null || it.accountId == holdingFilterAccountId }
    val filteredHoldingRecords = holdingSelectedCache
        .flatMap { account -> account.holdings.map { account.accountId to it } }
        .let { holdings ->
            if (holdingFilterAccountId == null) holdings.aggregateHoldings() else holdings
        }
        .let { holdings ->
            when (local.holdingFilters.sort) {
                PortfolioHoldingSort.ValueHighToLow ->
                    holdings.sortedWith(
                        compareByDescending<AccountHolding> {
                            it.second.lastTransactionValueMinor ?: Long.MIN_VALUE
                        }.thenBy { it.second.symbol },
                    )
                PortfolioHoldingSort.ValueLowToHigh ->
                    holdings.sortedWith(
                        compareBy<AccountHolding> {
                            it.second.lastTransactionValueMinor ?: Long.MAX_VALUE
                        }.thenBy { it.second.symbol },
                    )
            }
        }
    val holdingsCacheTimes = selectedCache.mapNotNull { account ->
        account.syncStatus.datasets
            .firstOrNull { it.dataset == PortfolioDatasetUiModel.Holdings }
            ?.lastSuccessfulSyncAtEpochMillis
    }
    val hasHoldingsCache = holdingsCacheTimes.isNotEmpty()
    val filteredHoldingsCacheTimes = holdingSelectedCache.mapNotNull { account ->
        account.syncStatus.datasets
            .firstOrNull { it.dataset == PortfolioDatasetUiModel.Holdings }
            ?.lastSuccessfulSyncAtEpochMillis
    }
    val hasFilteredHoldingsCache = filteredHoldingsCacheTimes.isNotEmpty()
    val isRefreshing = local.isRefreshRequested ||
        selectedCache.any { it.syncStatus.isRefreshing }
    val refreshError = local.refreshErrorOverride ?: selectedCache.toRefreshError()
    val cacheState = portfolioCacheState(
        hasCache = hasHoldingsCache,
        hasRecords = homeHoldings.isNotEmpty(),
        isRefreshing = isRefreshing,
        isOnline = isOnline,
        refreshError = refreshError,
    )
    val holdingRefreshError = local.refreshErrorOverride ?: holdingSelectedCache.toRefreshError()
    val holdingCacheState = portfolioCacheState(
        hasCache = hasFilteredHoldingsCache,
        hasRecords = filteredHoldingRecords.isNotEmpty(),
        isRefreshing = local.isRefreshRequested ||
            holdingSelectedCache.any { it.syncStatus.isRefreshing },
        isOnline = isOnline,
        refreshError = holdingRefreshError,
    )
    val previousCloseTotal = selectedCache.sumMoney { it.previousCloseValueMinor }
    val lastTransactionTotal = selectedCache.sumMoney { it.lastTransactionValueMinor }
    val homeUiHoldings = homeHoldings.map { it.toUiModel() }
    val filteredUiHoldings = filteredHoldingRecords.map { it.toUiModel() }
    val applicationPresentation = portfolioApplicationPresentation(
        cachedAccounts = cachedAccounts,
        accounts = accounts,
        selectedHomeAccountId = selectedAccountId,
        filters = applicationFilters,
        detailLoads = local.applicationDetailLoads,
        isRefreshRequested = local.isRefreshRequested,
        refreshErrorOverride = if (local.applicationDetailAuthenticationFailed) {
            PortfolioRefreshError.AuthenticationFailed
        } else {
            local.refreshErrorOverride
        },
        isOnline = isOnline,
    )
    val activityPresentation = portfolioActivityPresentation(
        cachedAccounts = cachedAccounts,
        accounts = accounts,
        selectedAccountId = selectedAccountId,
        currentEpochMillis = currentEpochMillis,
    )
    return PortfolioUiState(
        isApplicantDataReady = true,
        accounts = accounts,
        cachedAccounts = cachedAccounts,
        selectedAccountId = selectedAccountId,
        summary = if (hasHoldingsCache) {
            PortfolioSummaryUiModel(
                previousCloseValue = previousCloseTotal.formatMoney(),
                lastTransactionValue = lastTransactionTotal.formatMoney(),
                valueChange = moneyDifference(
                    previous = previousCloseTotal,
                    current = lastTransactionTotal,
                ).formatMoney(),
                valueDirection = moneyDifference(
                    previous = previousCloseTotal,
                    current = lastTransactionTotal,
                ).toValueDirection(),
                upCount = homeHoldings.countDirection(PortfolioValueDirection.Up),
                downCount = homeHoldings.countDirection(PortfolioValueDirection.Down),
                flatCount = homeHoldings.countDirection(PortfolioValueDirection.Flat),
                holdingCount = homeHoldings.size,
                applicationCount = selectedCache.sumOf { it.applications.size },
            )
        } else {
            null
        },
        concentration = homeHoldings.toConcentration(),
        topHoldingsConcentrationBasisPoints = homeHoldings.topFiveBasisPoints(),
        holdings = homeUiHoldings,
        applications = applicationPresentation.homeApplications,
        applicationDetailQueueItems = applicationPresentation.allApplications,
        filteredHoldings = filteredUiHoldings,
        filteredApplications = applicationPresentation.filteredApplications,
        applicationOutcomes = applicationPresentation.outcomes,
        activityDays = activityPresentation.days,
        activityEvents = activityPresentation.events,
        activityRangeLabel = activityPresentation.rangeLabel,
        holdingSummary = if (hasFilteredHoldingsCache) {
            val filteredPreviousTotal = filteredHoldingRecords
                .sumMoney { it.second.previousCloseValueMinor }
            val filteredLastTransactionTotal = filteredHoldingRecords
                .sumMoney { it.second.lastTransactionValueMinor }
            PortfolioSummaryUiModel(
                previousCloseValue = filteredPreviousTotal.formatMoney(),
                lastTransactionValue = filteredLastTransactionTotal.formatMoney(),
                valueChange = moneyDifference(
                    previous = filteredPreviousTotal,
                    current = filteredLastTransactionTotal,
                ).formatMoney(),
                valueDirection = moneyDifference(
                    previous = filteredPreviousTotal,
                    current = filteredLastTransactionTotal,
                ).toValueDirection(),
                upCount = filteredHoldingRecords.countDirection(PortfolioValueDirection.Up),
                downCount = filteredHoldingRecords.countDirection(PortfolioValueDirection.Down),
                flatCount = filteredHoldingRecords.countDirection(PortfolioValueDirection.Flat),
                holdingCount = filteredHoldingRecords.size,
                applicationCount = 0,
            )
        } else {
            null
        },
        applicationFilters = applicationFilters,
        holdingFilters = local.holdingFilters.validated(accountIds),
        applicationFilterDraft = local.applicationFilterDraft.validated(accountIds),
        holdingFilterDraft = local.holdingFilterDraft.validated(accountIds),
        activeSheet = local.activeSheet,
        isRefreshing = isRefreshing,
        refreshError = refreshError,
        holdingRefreshError = holdingRefreshError,
        applicationRefreshError = applicationPresentation.refreshError,
        cacheState = cacheState,
        holdingCacheState = holdingCacheState,
        applicationCacheState = applicationPresentation.cacheState,
        isOnline = isOnline,
        lastSyncLabel = holdingsCacheTimes.minOrNull()?.toLastSyncLabel(),
        holdingLastSyncLabel = filteredHoldingsCacheTimes.minOrNull()?.toLastSyncLabel(),
        applicationLastSyncLabel = applicationPresentation.lastSyncLabel,
    )
}

private fun List<PortfolioCachedAccountUiModel>.toRefreshError(): PortfolioRefreshError? {
    val failures = flatMap { account ->
        account.syncStatus.datasets.mapNotNull { it.failure }
    }
    return when {
        failures.any {
            it == PortfolioSyncFailureUiModel.CredentialsUnavailable ||
                it == PortfolioSyncFailureUiModel.AuthenticationExpired
        } -> PortfolioRefreshError.AuthenticationFailed
        failures.isNotEmpty() -> PortfolioRefreshError.SyncFailed
        else -> null
    }
}

private fun portfolioCacheState(
    hasCache: Boolean,
    hasRecords: Boolean,
    isRefreshing: Boolean,
    isOnline: Boolean,
    refreshError: PortfolioRefreshError?,
): PortfolioCacheState = when {
    hasCache && hasRecords -> PortfolioCacheState.Available
    hasCache -> PortfolioCacheState.Empty
    isRefreshing -> PortfolioCacheState.Loading
    !isOnline -> PortfolioCacheState.Offline
    refreshError != null -> PortfolioCacheState.Error
    else -> PortfolioCacheState.Loading
}

private fun List<AccountHolding>.aggregateHoldings(): List<AccountHolding> =
    groupBy { (_, holding) -> holding.symbol.trim().uppercase() }
        .values
        .mapNotNull { rows ->
            val first = rows.first().second
            val balanceUnits = rows.sumMoney { it.second.balanceUnits }
                ?: return@mapNotNull null
            "combined" to first.copy(
                balanceUnits = balanceUnits,
                previousCloseValueMinor = rows.sumMoney {
                    it.second.previousCloseValueMinor
                },
                lastTransactionValueMinor = rows.sumMoney {
                    it.second.lastTransactionValueMinor
                },
            )
        }

private fun AccountHolding.toUiModel(): PortfolioHoldingUiModel {
    val (accountId, holding) = this
    return PortfolioHoldingUiModel(
        accountId = accountId,
        symbol = holding.symbol,
        companyName = holding.companyName,
        balanceUnits = holding.balanceUnits,
        previousClosePrice = holding.previousClosePriceMinor.formatDecimal(),
        lastTransactionPrice = holding.lastTransactionPriceMinor.formatDecimal(),
        previousCloseValue = holding.previousCloseValueMinor.formatDecimal(),
        lastTransactionValue = holding.lastTransactionValueMinor.formatDecimal(),
        valueChange = moneyDifference(
            previous = holding.previousCloseValueMinor,
            current = holding.lastTransactionValueMinor,
        ).formatDecimal(),
        valueDirection = moneyDifference(
            previous = holding.previousCloseValueMinor,
            current = holding.lastTransactionValueMinor,
        ).toValueDirection(),
    )
}

private fun List<AccountHolding>.countDirection(direction: PortfolioValueDirection): Int =
    count { (_, holding) ->
        val difference = moneyDifference(
            previous = holding.previousCloseValueMinor,
            current = holding.lastTransactionValueMinor,
        )
        difference != null && difference.toValueDirection() == direction
    }

private fun moneyDifference(previous: Long?, current: Long?): Long? =
    if (previous == null || current == null) {
        null
    } else {
        try {
            Math.subtractExact(current, previous)
        } catch (_: ArithmeticException) {
            null
        }
    }

private fun Long?.toValueDirection(): PortfolioValueDirection = when {
    this == null || this == 0L -> PortfolioValueDirection.Flat
    this > 0L -> PortfolioValueDirection.Up
    else -> PortfolioValueDirection.Down
}

private fun List<AccountHolding>.toConcentration(): List<PortfolioConcentrationUiModel> {
    val total = sumMoney { it.second.lastTransactionValueMinor } ?: return emptyList()
    if (total <= 0L) return emptyList()
    val leaders = sortedByDescending { it.second.lastTransactionValueMinor }
        .take(3)
        .map { (_, holding) ->
            PortfolioConcentrationUiModel(
                symbol = holding.symbol,
                shareBasisPoints = basisPoints(
                    value = holding.lastTransactionValueMinor ?: 0L,
                    total = total,
                ),
            )
        }
    return leaders + PortfolioConcentrationUiModel(
        symbol = "Others",
        shareBasisPoints = (10_000 - leaders.sumOf { it.shareBasisPoints }).coerceAtLeast(0),
    )
}

private fun List<AccountHolding>.topFiveBasisPoints(): Int {
    val total = sumMoney { it.second.lastTransactionValueMinor } ?: return 0
    if (total <= 0L) return 0
    val topFive = sortedByDescending { it.second.lastTransactionValueMinor }
        .take(5)
        .sumMoney { it.second.lastTransactionValueMinor }
        ?: return 0
    return basisPoints(topFive, total)
}

private inline fun <T> List<T>.sumMoney(value: (T) -> Long?): Long? {
    var total = 0L
    for (item in this) {
        val amount = value(item) ?: return null
        total = try {
            Math.addExact(total, amount)
        } catch (_: ArithmeticException) {
            return null
        }
    }
    return total
}

private fun Long?.formatMoney(): String =
    this?.let { "Rs ${it.formatDecimal()}" } ?: "—"

private fun Long?.formatDecimal(): String {
    val minorUnits = this ?: return "—"
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return formatter.format(java.math.BigDecimal.valueOf(minorUnits, 2))
}

private fun basisPoints(value: Long, total: Long): Int =
    java.math.BigInteger.valueOf(value)
        .multiply(java.math.BigInteger.valueOf(10_000L))
        .divide(java.math.BigInteger.valueOf(total))
        .toInt()

private fun Long.toLastSyncLabel(): String {
    val dateTime = Instant.fromEpochMilliseconds(this).toLocalDateTime(NepalTimeZone)
    val month = dateTime.month.name.lowercase().replaceFirstChar { it.uppercase() }
        .take(3)
    val minute = dateTime.minute.toString().padStart(2, '0')
    return "Synced $month ${dateTime.dayOfMonth}, ${dateTime.hour}:$minute"
}

private fun PortfolioApplicationFilters.validated(
    accountIds: Set<String>,
): PortfolioApplicationFilters = copy(
    accountId = accountId?.takeIf { it in accountIds },
)

private fun PortfolioHoldingFilters.validated(
    accountIds: Set<String>,
): PortfolioHoldingFilters = copy(
    accountId = accountId?.takeIf { it in accountIds },
)
