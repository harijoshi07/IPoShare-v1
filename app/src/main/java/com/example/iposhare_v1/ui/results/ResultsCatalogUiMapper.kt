package com.example.iposhare_v1.ui.results

import com.example.iposhare_v1.R
import com.example.iposhare_v1.domain.model.IssueType
import com.example.iposhare_v1.domain.model.PublicIssue
import com.example.iposhare_v1.domain.model.ResultAvailability

internal fun PublicIssue.toResultIssue(): ResultIssue {
    val tone = when (resultAvailability) {
        ResultAvailability.Published -> ResultTone.Published
        ResultAvailability.ExpectedSoon -> ResultTone.Soon
        ResultAvailability.Pending -> ResultTone.Pending
        ResultAvailability.NotApplicable,
        ResultAvailability.Unknown -> ResultTone.Unknown
    }
    return ResultIssue(
        providerId = providerId,
        company = companyName,
        symbol = symbol,
        meta = listOfNotNull(
            type.toLabel(),
            issueManager,
            "Closed ${closingDate ?: "date unavailable"}",
        ).joinToString(" • "),
        status = resultAvailability.toLabel(),
        issueType = type.toLabel(),
        issueManager = issueManager,
        tone = tone,
        actionIconRes = if (tone == ResultTone.Published) {
            R.drawable.ic_arrow_right
        } else {
            R.drawable.ic_bell
        },
        actionDescription = if (tone == ResultTone.Published) "Check" else "Notify",
    )
}

internal fun ResultsStatusFilter.toLabel(): String = when (this) {
    ResultsStatusFilter.All -> "All"
    ResultsStatusFilter.Published -> "Published"
    ResultsStatusFilter.ExpectedSoon -> "Expected soon"
    ResultsStatusFilter.Pending -> "Pending"
}

internal fun String.toStatusFilter(): ResultsStatusFilter = when (this) {
    "Published" -> ResultsStatusFilter.Published
    "Expected soon" -> ResultsStatusFilter.ExpectedSoon
    "Pending" -> ResultsStatusFilter.Pending
    else -> ResultsStatusFilter.All
}

internal fun ResultsIssueTypeFilter.toLabel(): String = when (this) {
    ResultsIssueTypeFilter.All -> "All types"
    ResultsIssueTypeFilter.Ipo -> "IPO"
    ResultsIssueTypeFilter.Fpo -> "FPO"
    ResultsIssueTypeFilter.RightShare -> "Right share"
    ResultsIssueTypeFilter.MutualFund -> "Mutual fund"
    ResultsIssueTypeFilter.Debenture -> "Debenture"
}

internal fun String.toIssueTypeFilter(): ResultsIssueTypeFilter = when (this) {
    "IPO" -> ResultsIssueTypeFilter.Ipo
    "FPO" -> ResultsIssueTypeFilter.Fpo
    "Right share" -> ResultsIssueTypeFilter.RightShare
    "Mutual fund" -> ResultsIssueTypeFilter.MutualFund
    "Debenture" -> ResultsIssueTypeFilter.Debenture
    else -> ResultsIssueTypeFilter.All
}

private fun ResultAvailability.toLabel(): String = when (this) {
    ResultAvailability.Published -> "Published"
    ResultAvailability.ExpectedSoon -> "Soon"
    ResultAvailability.Pending -> "Pending"
    ResultAvailability.NotApplicable -> "Open"
    ResultAvailability.Unknown -> "Unknown"
}

private fun IssueType.toLabel(): String = when (this) {
    IssueType.Ipo -> "IPO"
    IssueType.Fpo -> "FPO"
    IssueType.RightShare -> "Right share"
    IssueType.MutualFund -> "Mutual fund"
    IssueType.Debenture -> "Debenture"
    IssueType.Unknown -> "Other"
}
