package com.example.iposhare_v1.ui.portfolio

import java.text.NumberFormat
import java.util.Locale
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private val NepalTimeZone = TimeZone.of("Asia/Kathmandu")

internal data class PortfolioApplicationPresentation(
    val allApplications: List<PortfolioApplicationUiModel>,
    val homeApplications: List<PortfolioApplicationUiModel>,
    val filteredApplications: List<PortfolioApplicationUiModel>,
    val outcomes: PortfolioApplicationOutcomeSummary?,
    val cacheState: PortfolioCacheState,
    val refreshError: PortfolioRefreshError?,
    val lastSyncLabel: String?,
)

internal fun portfolioApplicationPresentation(
    cachedAccounts: List<PortfolioCachedAccountUiModel>,
    accounts: List<PortfolioAccountUiModel>,
    selectedHomeAccountId: String?,
    filters: PortfolioApplicationFilters,
    detailLoads: Map<PortfolioApplicationUiId, PortfolioApplicationDetailState>,
    isRefreshRequested: Boolean,
    refreshErrorOverride: PortfolioRefreshError?,
    isOnline: Boolean,
): PortfolioApplicationPresentation {
    val labels = accounts.associate { it.id to it.displayName }
    val allApplications = cachedAccounts.flatMap { account ->
        account.applications.map { application ->
            application.toUiModel(
                accountId = account.accountId,
                accountLabel = labels[account.accountId] ?: "Saved account",
                detailLoads = detailLoads,
            )
        }
    }
    val homeApplications = allApplications.filter {
        selectedHomeAccountId == null || it.accountId == selectedHomeAccountId
    }
    val selectedCache = cachedAccounts.filter {
        filters.accountId == null || it.accountId == filters.accountId
    }
    val filteredApplications = allApplications.filter { application ->
        (filters.accountId == null || application.accountId == filters.accountId) &&
            (filters.outcome == null || application.outcome == filters.outcome)
    }
    val syncTimes = selectedCache.flatMap { account ->
        account.syncStatus.datasets.filter {
            it.dataset == PortfolioDatasetUiModel.CurrentApplications ||
                it.dataset == PortfolioDatasetUiModel.MigratedApplications
        }.mapNotNull { it.lastSuccessfulSyncAtEpochMillis }
    }
    val hasCompleteCache = selectedCache.isNotEmpty() && selectedCache.all { account ->
        val synced = account.syncStatus.datasets
            .filter { it.lastSuccessfulSyncAtEpochMillis != null }
            .map { it.dataset }
            .toSet()
        PortfolioDatasetUiModel.CurrentApplications in synced &&
            PortfolioDatasetUiModel.MigratedApplications in synced
    }
    val refreshError = refreshErrorOverride ?: selectedCache.toApplicationRefreshError()
    val cacheState = when {
        filteredApplications.isNotEmpty() -> PortfolioCacheState.Available
        hasCompleteCache -> PortfolioCacheState.Empty
        isRefreshRequested || selectedCache.any { it.syncStatus.isRefreshing } ->
            PortfolioCacheState.Loading
        !isOnline -> PortfolioCacheState.Offline
        refreshError != null -> PortfolioCacheState.Error
        else -> PortfolioCacheState.Loading
    }
    return PortfolioApplicationPresentation(
        allApplications = allApplications,
        homeApplications = homeApplications,
        filteredApplications = filteredApplications,
        outcomes = homeApplications.toCachedOutcomeSummary(),
        cacheState = cacheState,
        refreshError = refreshError,
        lastSyncLabel = syncTimes.minOrNull()?.toApplicationSyncLabel(),
    )
}

private fun PortfolioCachedApplicationUiModel.toUiModel(
    accountId: String,
    accountLabel: String,
    detailLoads: Map<PortfolioApplicationUiId, PortfolioApplicationDetailState>,
): PortfolioApplicationUiModel {
    val uiId = PortfolioApplicationUiId(accountId, source, remoteId)
    val cachedDetail = detail
    val detailState = if (cachedDetail != null) {
        PortfolioApplicationDetailState.Loaded
    } else {
        detailLoads[uiId] ?: PortfolioApplicationDetailState.Queued
    }
    return PortfolioApplicationUiModel(
        id = uiId,
        accountId = accountId,
        accountLabel = accountLabel,
        companyName = companyName,
        symbol = symbol,
        audience = sequenceOf(subGroupName, shareGroupName, shareTypeName)
            .mapNotNull { it?.trim()?.takeIf(String::isNotEmpty) }
            .firstOrNull()
            ?: "Audience unavailable",
        appliedUnits = cachedDetail?.appliedUnits,
        allottedUnits = cachedDetail?.receivedUnits,
        amount = cachedDetail?.amountMinor?.formatApplicationMoney(),
        statusDetail = cachedDetail?.reason
            ?: cachedDetail?.statusDescription
            ?: statusName,
        outcome = (cachedDetail?.outcome ?: outcome).toApplicationOutcome(),
        detailState = detailState,
    )
}

private fun List<PortfolioApplicationUiModel>.toCachedOutcomeSummary():
    PortfolioApplicationOutcomeSummary? {
    if (isEmpty()) return null
    return PortfolioApplicationOutcomeSummary(
        pendingCount = count { it.outcome == PortfolioApplicationOutcome.Pending },
        allottedCount = count { it.outcome == PortfolioApplicationOutcome.Allotted },
        rejectedCount = count { it.outcome == PortfolioApplicationOutcome.Rejected },
        unknownCount = count { it.outcome == PortfolioApplicationOutcome.Unknown },
    )
}

private fun PortfolioCachedApplicationOutcomeUiModel.toApplicationOutcome():
    PortfolioApplicationOutcome = PortfolioApplicationOutcome.valueOf(name)

private fun List<PortfolioCachedAccountUiModel>.toApplicationRefreshError():
    PortfolioRefreshError? {
    val failures = flatMap { account ->
        account.syncStatus.datasets
            .filter {
                it.dataset == PortfolioDatasetUiModel.CurrentApplications ||
                    it.dataset == PortfolioDatasetUiModel.MigratedApplications
            }
            .mapNotNull { it.failure }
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

private fun Long.formatApplicationMoney(): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN")).apply {
        minimumFractionDigits = 2
        maximumFractionDigits = 2
    }
    return "Rs ${formatter.format(java.math.BigDecimal.valueOf(this, 2))}"
}

private fun Long.toApplicationSyncLabel(): String {
    val dateTime = Instant.fromEpochMilliseconds(this).toLocalDateTime(NepalTimeZone)
    val month = dateTime.month.name.lowercase().replaceFirstChar { it.uppercase() }
        .take(3)
    val minute = dateTime.minute.toString().padStart(2, '0')
    return "Synced $month ${dateTime.dayOfMonth}, ${dateTime.hour}:$minute"
}
