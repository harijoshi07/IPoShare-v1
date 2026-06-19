package com.example.iposhare_v1.ui.issues

internal enum class IssueTone {
    Open,
    Closing,
    Upcoming,
}

internal data class IssueFact(
    val label: String,
    val value: String,
)

internal data class IssueCardModel(
    val company: String,
    val meta: String,
    val status: String,
    val tone: IssueTone,
    val facts: List<IssueFact>,
    val action: String,
)

internal val IssueFilters = listOf("All", "Open", "Upcoming")

internal val StateOneIssues = listOf(
    IssueCardModel(
        company = "Mabilung Energy Limited",
        meta = "MEL • General public",
        status = "Closing soon",
        tone = IssueTone.Closing,
        facts = listOf(
            IssueFact("Price", "Rs. 100"),
            IssueFact("Closes", "Jun 2"),
            IssueFact("Units", "1.2M"),
            IssueFact("Type", "IPO"),
        ),
        action = "Apply now",
    ),
    IssueCardModel(
        company = "Himalayan Reinsurance Limited",
        meta = "HRL • General public",
        status = "Open",
        tone = IssueTone.Open,
        facts = listOf(
            IssueFact("Price", "Rs. 206"),
            IssueFact("Closes", "Jun 9"),
            IssueFact("Units", "3.0M"),
            IssueFact("Type", "FPO"),
        ),
        action = "Apply",
    ),
    IssueCardModel(
        company = "Upper Syange Hydropower Limited",
        meta = "USHL • General public",
        status = "Upcoming",
        tone = IssueTone.Upcoming,
        facts = listOf(
            IssueFact("Price", "Rs. 100"),
            IssueFact("Opens", "Jun 12"),
            IssueFact("Units", "1.8M"),
            IssueFact("Type", "IPO"),
        ),
        action = "Apply in 14 days",
    ),
    IssueCardModel(
        company = "Nabil Bank FPO",
        meta = "NABIL • General public",
        status = "Upcoming",
        tone = IssueTone.Upcoming,
        facts = listOf(
            IssueFact("Price", "Rs. 142"),
            IssueFact("Opens", "Jun 21"),
            IssueFact("Units", "600K"),
            IssueFact("Type", "FPO"),
        ),
        action = "Apply in 23 days",
    ),
)
