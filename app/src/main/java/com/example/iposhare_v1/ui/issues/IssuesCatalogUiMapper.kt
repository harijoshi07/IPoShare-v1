package com.example.iposhare_v1.ui.issues

import com.example.iposhare_v1.domain.model.IssueStatus
import com.example.iposhare_v1.domain.model.IssueType
import com.example.iposhare_v1.domain.model.PublicIssue
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

internal fun PublicIssue.toIssueCard(today: LocalDate): IssueCardModel {
    val upcoming = status == IssueStatus.ComingSoon
    val date = if (upcoming) openingDate else closingDate
    return IssueCardModel(
        providerId = providerId,
        company = companyName,
        meta = "${symbol} • ${type.toLabel()}",
        status = if (upcoming) "Upcoming" else "Open",
        tone = if (upcoming) IssueTone.Upcoming else IssueTone.Open,
        facts = listOf(
            IssueFact("Price", pricePerUnit.toPriceLabel()),
            IssueFact(if (upcoming) "Opens" else "Closes", date.toDateLabel()),
            IssueFact("Units", units.toUnitsLabel()),
            IssueFact("Manager", issueManager ?: "Not available"),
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
    if (this == null) return "Not available"
    return "${month.shortLabel()} $day"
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
    if (this == null) return "Not available"
    val whole = toLong()
    val value = if (this == whole.toDouble()) whole.toString() else {
        toString().trimEnd('0').trimEnd('.')
    }
    return "Rs. $value"
}

private fun Long?.toUnitsLabel(): String {
    if (this == null) return "Not available"
    return toString()
        .reversed()
        .chunked(3)
        .joinToString(",")
        .reversed()
}

private fun IssueType.toLabel(): String = when (this) {
    IssueType.Ipo -> "IPO"
    IssueType.Fpo -> "FPO"
    IssueType.RightShare -> "Right share"
    IssueType.MutualFund -> "Mutual fund"
    IssueType.Debenture -> "Debenture"
    IssueType.Unknown -> "Other"
}
