package com.example.iposhare_v1.ui.dashboard

import com.example.iposhare_v1.domain.model.IssueStatus
import com.example.iposhare_v1.domain.model.PublicIssue
import com.example.iposhare_v1.domain.model.ResultAvailability
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil

internal data class DashboardCatalogPresentation(
    val hero: DashboardHero,
    val openCount: Int,
    val recentResultCount: Int,
)

internal fun List<PublicIssue>.toDashboardPresentation(
    today: LocalDate,
): DashboardCatalogPresentation {
    val openIssues = filter { issue -> issue.status == IssueStatus.Open }
    val recentResults = filter { issue -> issue.isRecentPublishedResult(today) }
    val upcomingSoon = filter { issue -> issue.isOpeningWithinThreeDays(today) }
    val publishedResults = filter { issue ->
        issue.resultAvailability == ResultAvailability.Published &&
            issue.finalDate != null &&
            issue.finalDate <= today
    }

    val hero = openIssues.nearestByDate(PublicIssue::closingDate)
        ?.toOpenHero()
        ?: upcomingSoon.nearestByDate(PublicIssue::openingDate)
            ?.toUpcomingHero()
        ?: publishedResults
            .sortedWith(
                compareByDescending<PublicIssue> { issue -> issue.finalDate }
                    .thenBy(PublicIssue::companyName),
            )
            .firstOrNull()
            ?.toResultHero(openIssues.size)
        ?: DashboardHero.Discovery

    return DashboardCatalogPresentation(
        hero = hero,
        openCount = openIssues.size,
        recentResultCount = recentResults.size,
    )
}

private fun PublicIssue.isRecentPublishedResult(today: LocalDate): Boolean {
    val publishedDate = finalDate ?: return false
    return resultAvailability == ResultAvailability.Published &&
        publishedDate <= today &&
        publishedDate.daysUntil(today) in 0..6
}

private fun PublicIssue.isOpeningWithinThreeDays(today: LocalDate): Boolean {
    val opening = openingDate ?: return false
    return status == IssueStatus.ComingSoon &&
        opening >= today &&
        today.daysUntil(opening) in 0..3
}

private fun List<PublicIssue>.nearestByDate(
    date: (PublicIssue) -> LocalDate?,
): PublicIssue? = minWithOrNull(
    compareBy<PublicIssue>(
        { issue -> date(issue) == null },
        { issue -> date(issue) },
        PublicIssue::companyName,
    ),
)

private fun PublicIssue.toResultHero(openCount: Int): DashboardHero = DashboardHero(
    eyebrow = "Latest result",
    title = "$companyName result published",
    description = if (openCount == 0) {
        "Check the published result with a BOID, or browse upcoming public issues."
    } else {
        "Check the published result or browse ${openCount.toIssueCountLabel()} still open."
    },
    primaryAction = DashboardHeroAction.Results,
    secondaryAction = DashboardHeroAction.Issues,
)

private fun PublicIssue.toOpenHero(): DashboardHero = DashboardHero(
    eyebrow = "Open issue",
    title = "$companyName is open",
    description = closingDate?.let { date ->
        "Review the issue before it closes on $date, or check published results."
    } ?: "Review this open issue, or check published results.",
    primaryAction = DashboardHeroAction.Issues,
    secondaryAction = DashboardHeroAction.Results,
)

private fun PublicIssue.toUpcomingHero(): DashboardHero = DashboardHero(
    eyebrow = "Upcoming issue",
    title = "$companyName is coming soon",
    description = openingDate?.let { date ->
        "Browse issue details before applications open on $date."
    } ?: "Browse the upcoming issue and prepare before applications open.",
    primaryAction = DashboardHeroAction.Issues,
    secondaryAction = DashboardHeroAction.Results,
)

private fun Int.toIssueCountLabel(): String =
    "$this ${if (this == 1) "issue" else "issues"}"
