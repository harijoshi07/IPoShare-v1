package com.example.iposhare_v1.ui.results

import androidx.annotation.DrawableRes
import com.example.iposhare_v1.R

internal enum class ResultTone {
    Published,
    Soon,
    Pending,
}

internal data class ResultIssue(
    val company: String,
    val symbol: String,
    val meta: String,
    val status: String,
    val issueType: String,
    val tone: ResultTone,
    @DrawableRes val actionIconRes: Int,
    val actionDescription: String,
)

internal data class SavedBoid(
    val ending: String,
) {
    val avatar: String = ending.takeLast(2)
}

internal enum class BatchResultTone {
    Allotted,
    NotAllotted,
    CouldNotCheck,
}

internal data class BatchResult(
    val account: SavedBoid,
    val detail: String,
    val label: String,
    val tone: BatchResultTone,
)

internal val ResultFilters = listOf("All", "Published", "Expected soon", "Pending")
internal val ResultIssueTypeFilters = listOf("All types", "IPO", "Mutual fund", "Debenture")

internal val ResultsHomeIssues = listOf(
    ResultIssue(
        company = "Mabilung Energy Limited",
        symbol = "MEL",
        meta = "IPO • Hydropower • Closed May 22",
        status = "Published",
        issueType = "IPO",
        tone = ResultTone.Published,
        actionIconRes = R.drawable.ic_arrow_right,
        actionDescription = "Check",
    ),
    ResultIssue(
        company = "Him Star Urja Company Limited",
        symbol = "HSUCL",
        meta = "IPO • Manufacturing • Closed May 20",
        status = "Soon",
        issueType = "IPO",
        tone = ResultTone.Soon,
        actionIconRes = R.drawable.ic_bell,
        actionDescription = "Notify",
    ),
    ResultIssue(
        company = "Siddhartha Systematic Investment Scheme",
        symbol = "SSIS",
        meta = "Mutual fund • Closed May 19",
        status = "Pending",
        issueType = "Mutual fund",
        tone = ResultTone.Pending,
        actionIconRes = R.drawable.ic_bell,
        actionDescription = "Notify",
    ),
    ResultIssue(
        company = "Butwal Power Company Limited",
        symbol = "BPCL",
        meta = "IPO • Hydropower • Closed May 18",
        status = "Soon",
        issueType = "IPO",
        tone = ResultTone.Soon,
        actionIconRes = R.drawable.ic_bell,
        actionDescription = "Notify",
    ),
)

internal fun ResultIssue.matchesFilters(statusFilter: String, issueTypeFilter: String): Boolean {
    val statusMatches = when (statusFilter) {
        "All" -> true
        "Expected soon" -> tone == ResultTone.Soon
        else -> status == statusFilter
    }
    val issueTypeMatches = issueTypeFilter == "All types" || issueType == issueTypeFilter

    return statusMatches && issueTypeMatches
}

internal fun ResultIssue.matchesQuery(query: String): Boolean {
    val normalized = query.trim().lowercase()
    if (normalized.isEmpty()) return true

    val words = company.split(" ")
    val initials = words
        .mapNotNull { word -> word.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .lowercase()

    return company.lowercase().startsWith(normalized) ||
        words.any { word -> word.lowercase().startsWith(normalized) } ||
        symbol.lowercase().startsWith(normalized) ||
        initials.startsWith(normalized) ||
        meta.lowercase().contains(normalized)
}
