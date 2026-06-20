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
    val issueManager: String?,
    val tone: ResultTone,
    @DrawableRes val actionIconRes: Int,
    val actionDescription: String,
)

internal val ResultIssue.issueManagerSource: String
    get() = issueManager?.let { "Issue manager • $it" } ?: "Issue manager"

internal data class SavedBoidAccount(
    val id: String,
    val label: String?,
    val ending: String,
) {
    val displayLabel: String = label ?: "Account •$ending"
    val maskedBoid: String = "•••• •••• •••• $ending"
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

internal data class CdscQueueAccount(
    val selectionId: String,
    val savedAccount: SavedBoidAccount?,
    val boid: String,
    val batchAccountId: String?,
) {
    val displayLabel: String = savedAccount?.displayLabel ?: "Entered BOID"
    val maskedBoid: String = savedAccount?.maskedBoid ?: "•••• •••• •••• ${boid.takeLast(4)}"
}

internal const val MANUAL_CDSC_SELECTION_ID = "manual"

internal fun savedCdscSelectionId(accountId: String): String = "saved:$accountId"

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
