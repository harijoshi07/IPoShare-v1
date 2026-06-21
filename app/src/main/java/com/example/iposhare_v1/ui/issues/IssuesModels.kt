package com.example.iposhare_v1.ui.issues

internal enum class IssueTone {
    Open,
    Upcoming,
}

internal data class IssueFact(
    val label: String,
    val value: String,
)

internal data class IssueCardModel(
    val providerId: String,
    val company: String,
    val meta: String,
    val status: String,
    val tone: IssueTone,
    val facts: List<IssueFact>,
    val action: String,
)

internal val PreviewIssues = listOf(
    IssueCardModel(
        providerId = "preview-open",
        company = "Mabilung Energy Limited",
        meta = "MEL • IPO",
        status = "Open",
        tone = IssueTone.Open,
        facts = listOf(
            IssueFact("Price", "Rs. 100"),
            IssueFact("Closes", "Jun 2"),
            IssueFact("Units", "1.2M"),
            IssueFact("Manager", "Issue manager"),
        ),
        action = "Apply now",
    ),
    IssueCardModel(
        providerId = "preview-upcoming",
        company = "Upper Syange Hydropower Limited",
        meta = "USHL • IPO",
        status = "Upcoming",
        tone = IssueTone.Upcoming,
        facts = listOf(
            IssueFact("Price", "Rs. 100"),
            IssueFact("Opens", "Jun 12"),
            IssueFact("Units", "1.8M"),
            IssueFact("Manager", "Issue manager"),
        ),
        action = "Apply in 14 days",
    ),
)
