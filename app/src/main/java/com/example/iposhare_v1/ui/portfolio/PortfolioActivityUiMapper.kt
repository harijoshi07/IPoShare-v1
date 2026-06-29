package com.example.iposhare_v1.ui.portfolio

import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

private const val ACTIVITY_DAY_COUNT = 33
private const val RECENT_EVENT_COUNT = 4
private val NepalTimeZone = TimeZone.of("Asia/Kathmandu")

internal data class PortfolioActivityPresentation(
    val days: List<PortfolioActivityDayUiModel>,
    val events: List<PortfolioActivityEventUiModel>,
    val rangeLabel: String,
)

internal fun portfolioActivityPresentation(
    cachedAccounts: List<PortfolioCachedAccountUiModel>,
    accounts: List<PortfolioAccountUiModel>,
    selectedAccountId: String?,
    currentEpochMillis: Long,
): PortfolioActivityPresentation {
    val labels = accounts.associate { it.id to it.displayName }
    val selected = cachedAccounts.filter {
        selectedAccountId == null || it.accountId == selectedAccountId
    }
    val transactionEvents = selected.flatMap { account ->
        account.transactions.map { transaction ->
            PortfolioActivityEventUiModel(
                id = "transaction:${account.accountId}:${transaction.occurredAtEpochMillis}:" +
                    "${transaction.symbol}:${transaction.code}",
                occurredAtEpochMillis = transaction.occurredAtEpochMillis,
                title = "${transaction.symbol} transaction",
                detail = transaction.description,
                accountLabel = labels[account.accountId] ?: "Saved account",
                occurredLabel = transaction.occurredAtEpochMillis.toActivityDateLabel(),
                kind = PortfolioActivityKind.Transaction,
            )
        }
    }
    val applicationEvents = selected.flatMap { account ->
        account.applications.mapNotNull { application ->
            val detail = application.detail ?: return@mapNotNull null
            PortfolioActivityEventUiModel(
                id = "application:${account.accountId}:${application.source}:" +
                    application.remoteId,
                occurredAtEpochMillis = detail.appliedAtEpochMillis,
                title = "${application.symbol} application",
                detail = application.statusName,
                accountLabel = labels[account.accountId] ?: "Saved account",
                occurredLabel = detail.appliedAtEpochMillis.toActivityDateLabel(),
                kind = PortfolioActivityKind.Application,
            )
        }
    }
    val hasTransactionCache = selected.any { account ->
        account.syncStatus.datasets.any {
            it.dataset == PortfolioDatasetUiModel.Transactions &&
                it.lastSuccessfulSyncAtEpochMillis != null
        }
    }
    if (!hasTransactionCache && applicationEvents.isEmpty()) {
        return PortfolioActivityPresentation(
            days = emptyList(),
            events = emptyList(),
            rangeLabel = "",
        )
    }
    val today = Instant.fromEpochMilliseconds(currentEpochMillis)
        .toLocalDateTime(NepalTimeZone)
        .date
    val startEpochDay = today.toEpochDays() - (ACTIVITY_DAY_COUNT - 1)
    val dates = List(ACTIVITY_DAY_COUNT) { offset ->
        LocalDate.fromEpochDays(startEpochDay + offset)
    }
    val transactionsByDate = transactionEvents.groupingBy {
        it.occurredAtEpochMillis.toNepalDate()
    }.eachCount()
    val applicationsByDate = applicationEvents.groupingBy {
        it.occurredAtEpochMillis.toNepalDate()
    }.eachCount()
    val days = dates.map { date ->
        val transactionCount = transactionsByDate[date] ?: 0
        val applicationCount = applicationsByDate[date] ?: 0
        PortfolioActivityDayUiModel(
            id = date.toString(),
            label = "${date.month.shortName()} ${date.dayOfMonth}",
            intensity = activityIntensity(transactionCount + applicationCount),
            transactionCount = transactionCount,
            applicationCount = applicationCount,
        )
    }
    val dateRange = dates.first()..dates.last()
    val recentEvents = (transactionEvents + applicationEvents)
        .filter { it.occurredAtEpochMillis.toNepalDate() in dateRange }
        .sortedByDescending { it.occurredAtEpochMillis }
        .take(RECENT_EVENT_COUNT)
    return PortfolioActivityPresentation(
        days = days,
        events = recentEvents,
        rangeLabel = dates.toRangeLabel(),
    )
}

private fun activityIntensity(eventCount: Int): PortfolioActivityIntensity = when {
    eventCount <= 0 -> PortfolioActivityIntensity.None
    eventCount == 1 -> PortfolioActivityIntensity.Low
    eventCount <= 3 -> PortfolioActivityIntensity.Medium
    else -> PortfolioActivityIntensity.High
}

private fun Long.toNepalDate(): LocalDate =
    Instant.fromEpochMilliseconds(this).toLocalDateTime(NepalTimeZone).date

private fun Long.toActivityDateLabel(): String {
    val date = toNepalDate()
    return "${date.month.shortName()} ${date.dayOfMonth}"
}

private fun List<LocalDate>.toRangeLabel(): String {
    val first = first()
    val last = last()
    return if (first.month == last.month) {
        "${last.month.shortName()} ${last.year}"
    } else {
        "${first.month.shortName()}–${last.month.shortName()}"
    }
}

private fun kotlinx.datetime.Month.shortName(): String =
    name.lowercase().replaceFirstChar { it.uppercase() }.take(3)
