package com.example.iposhare_v1.ui.dashboard

import androidx.annotation.DrawableRes
import com.example.iposhare_v1.R

internal data class DashboardUiState(
    val hero: DashboardHero = DashboardHero.Discovery,
    val openCount: Int = 0,
    val recentResultCount: Int = 0,
    val applicantCount: Int = 0,
    val features: List<DashboardFeature> = dashboardFeatures(
        openCount = 0,
        recentResultCount = 0,
        applicantCount = 0,
    ),
    val isCatalogReady: Boolean = false,
    val isInitialLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val isOnline: Boolean = false,
    val refreshError: DashboardRefreshError? = null,
)

internal data class DashboardHero(
    val eyebrow: String,
    val title: String,
    val description: String,
    val primaryAction: DashboardHeroAction,
    val secondaryAction: DashboardHeroAction,
) {
    companion object {
        val Loading = DashboardHero(
            eyebrow = "Public issues",
            title = "Loading the latest catalog",
            description = "Cached issues will appear as soon as they are available.",
            primaryAction = DashboardHeroAction.Issues,
            secondaryAction = DashboardHeroAction.Results,
        )

        val Unavailable = DashboardHero(
            eyebrow = "Public issues",
            title = "Catalog unavailable",
            description = "Check your connection and refresh to load public issues.",
            primaryAction = DashboardHeroAction.Issues,
            secondaryAction = DashboardHeroAction.Results,
        )

        val Discovery = DashboardHero(
            eyebrow = "Discover",
            title = "Browse public issues and published results",
            description = "Start with open and upcoming issues, or check a recent result.",
            primaryAction = DashboardHeroAction.Issues,
            secondaryAction = DashboardHeroAction.Results,
        )
    }
}

internal enum class DashboardHeroAction(val label: String) {
    Issues("Open issues"),
    Results("Check results"),
}

internal data class DashboardFeature(
    val title: String,
    val description: String,
    val status: String,
    @DrawableRes val iconRes: Int,
    val iconTone: IconTone,
    val tone: PillTone,
)

internal enum class IconTone {
    Info,
    Success,
    Warning,
}

internal enum class PillTone {
    Warning,
    Success,
    Info,
}

internal enum class DashboardRefreshError {
    CacheUnavailable,
    RefreshFailed,
}

internal sealed interface DashboardEffect {
    data class ShowSnackbar(val message: String) : DashboardEffect
}

internal fun dashboardFeatures(
    openCount: Int,
    recentResultCount: Int,
    applicantCount: Int,
): List<DashboardFeature> = listOf(
    DashboardFeature(
        title = "Issues",
        description = "Browse open IPOs and review upcoming issues.",
        status = "$openCount open",
        iconRes = R.drawable.ic_issue,
        iconTone = IconTone.Info,
        tone = PillTone.Warning,
    ),
    DashboardFeature(
        title = "Results",
        description = "Check published results by BOID.",
        status = "$recentResultCount new",
        iconRes = R.drawable.ic_result_check,
        iconTone = IconTone.Success,
        tone = PillTone.Success,
    ),
    DashboardFeature(
        title = "Add MeroShare",
        description = "Manage verified MeroShare applicants.",
        status = "$applicantCount saved",
        iconRes = R.drawable.ic_account_card,
        iconTone = IconTone.Warning,
        tone = PillTone.Info,
    ),
)
