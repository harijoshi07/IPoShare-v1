package com.example.iposhare_v1.ui.issues

import com.example.iposhare_v1.domain.model.IssueStatus
import com.example.iposhare_v1.domain.model.IssueType
import com.example.iposhare_v1.domain.model.PublicIssue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import java.math.BigDecimal
import java.math.RoundingMode

internal fun PublicIssue.toIssueCard(today: LocalDate): IssueCardModel {
    val upcoming = status == IssueStatus.ComingSoon
    return IssueCardModel(
        providerId = providerId,
        company = companyName,
        meta = "${symbol} • ${type.toLabel()}",
        status = if (upcoming) "Upcoming" else "Open",
        tone = if (upcoming) IssueTone.Upcoming else IssueTone.Open,
        facts = listOf(
            IssueFact("Price", pricePerUnit.toPriceLabel()),
            IssueFact(
                if (upcoming) "Opens" else "Closes",
                if (upcoming) openingDate.toDateLabel() else closingDate.toClosingDateLabel(today),
            ),
            IssueFact("Units", units.toUnitsLabel()),
            IssueFact("Manager", issueManager ?: MissingValue),
        ),
        action = if (upcoming) openingDate.toUpcomingAction(today) else "Apply now",
    )
}

internal fun List<PublicIssue>.toIssuesCatalog(today: LocalDate): List<IssueCardModel> =
    asSequence()
        .filter { issue ->
            issue.status == IssueStatus.Open || issue.status == IssueStatus.ComingSoon
        }
        .sortedWith(
            compareBy<PublicIssue>(
                { issue -> if (issue.status == IssueStatus.Open) 0 else 1 },
                { issue ->
                    val date = if (issue.status == IssueStatus.Open) {
                        issue.closingDate
                    } else {
                        issue.openingDate
                    }
                    date == null
                },
                { issue ->
                    if (issue.status == IssueStatus.Open) issue.closingDate else issue.openingDate
                },
                PublicIssue::companyName,
            ),
        )
        .map { issue -> issue.toIssueCard(today) }
        .toList()

private fun LocalDate?.toUpcomingAction(today: LocalDate): String {
    if (this == null || this <= today) return "Apply soon"
    val days = today.daysUntil(this)
    return "Apply in $days ${if (days == 1) "day" else "days"}"
}

private fun LocalDate?.toDateLabel(): String {
    if (this == null) return MissingValue
    return "${month.shortLabel()} $day"
}

private fun LocalDate?.toClosingDateLabel(today: LocalDate): String {
    if (this == null) return MissingValue
    val date = toDateLabel()
    val days = today.daysUntil(this)
    return when {
        days == 0 -> "$date (today)"
        days == 1 -> "$date (in 1 day)"
        days > 1 -> "$date (in $days days)"
        else -> date
    }
}

private fun kotlinx.datetime.Month.shortLabel(): String = when (this) {
    kotlinx.datetime.Month.JANUARY -> "Jan"
    kotlinx.datetime.Month.FEBRUARY -> "Feb"
    kotlinx.datetime.Month.MARCH -> "Mar"
    kotlinx.datetime.Month.APRIL -> "Apr"
    kotlinx.datetime.Month.MAY -> "May"
    kotlinx.datetime.Month.JUNE -> "Jun"
    kotlinx.datetime.Month.JULY -> "Jul"
    kotlinx.datetime.Month.AUGUST -> "Aug"
    kotlinx.datetime.Month.SEPTEMBER -> "Sep"
    kotlinx.datetime.Month.OCTOBER -> "Oct"
    kotlinx.datetime.Month.NOVEMBER -> "Nov"
    kotlinx.datetime.Month.DECEMBER -> "Dec"
}

private fun Double?.toPriceLabel(): String {
    if (this == null) return MissingValue
    val whole = toLong()
    val value = if (this == whole.toDouble()) whole.toString() else {
        toString().trimEnd('0').trimEnd('.')
    }
    return "Rs. $value"
}

private fun Long?.toUnitsLabel(): String {
    if (this == null) return MissingValue
    return when {
        this < ONE_LAKH -> compactUnits(ONE_THOUSAND, "K")
        this < ONE_CRORE -> compactUnits(ONE_LAKH, "L")
        else -> compactUnits(ONE_CRORE, "Cr")
    }
}

private fun Long.compactUnits(
    divisor: Long,
    suffix: String,
): String = BigDecimal.valueOf(this)
    .divide(BigDecimal.valueOf(divisor), 2, RoundingMode.DOWN)
    .stripTrailingZeros()
    .toPlainString() + suffix

private const val ONE_THOUSAND = 1_000L
private const val ONE_LAKH = 100_000L
private const val ONE_CRORE = 10_000_000L
private const val MissingValue = "—"

private fun IssueType.toLabel(): String = when (this) {
    IssueType.Ipo -> "IPO"
    IssueType.Fpo -> "FPO"
    IssueType.RightShare -> "Right share"
    IssueType.MutualFund -> "Mutual fund"
    IssueType.Debenture -> "Debenture"
    IssueType.Unknown -> "Other"
}
