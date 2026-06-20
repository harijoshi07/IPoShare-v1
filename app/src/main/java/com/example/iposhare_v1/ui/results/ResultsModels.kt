package com.example.iposhare_v1.ui.results

import androidx.annotation.DrawableRes

internal enum class ResultTone {
    Published,
    Soon,
    Pending,
    Unknown,
}

internal data class ResultIssue(
    val providerId: String,
    val company: String,
    val symbol: String,
    val meta: String,
    val status: String,
    val issueType: String,
    val tone: ResultTone,
    @DrawableRes val actionIconRes: Int,
    val actionDescription: String,
)

internal data class SavedBoidAccount(
    val id: String,
    val ending: String,
) {
    val avatar: String = ending.takeLast(2)
}

internal enum class BatchResultTone {
    Allotted,
    NotAllotted,
    NotFound,
    Unresolved,
}

internal data class BatchResult(
    val account: SavedBoidAccount,
    val detail: String,
    val label: String,
    val tone: BatchResultTone,
)

internal data class CdscFallbackRequest(
    val companyName: String,
    val symbol: String,
    val announcementUrl: String?,
    val boid: String,
    val accountId: String?,
)

internal enum class CdscResultOutcome {
    Allotted,
    NotAllotted,
    NotFound,
}

internal val ResultFilters = listOf("All", "Published", "Expected soon", "Pending")
internal val ResultIssueTypeFilters = listOf(
    "All types",
    "IPO",
    "FPO",
    "Right share",
    "Mutual fund",
    "Debenture",
)
