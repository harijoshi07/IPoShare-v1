package com.example.iposhare_v1.ui.navigation

import androidx.annotation.DrawableRes
import com.example.iposhare_v1.R

data class TopLevelDestination(
    val route: IpoShareRoute,
    val label: String,
    @DrawableRes val iconRes: Int,
)

val TopLevelDestinations = listOf(
    TopLevelDestination(DashboardRoute, "Dash", R.drawable.ic_nav_dash),
    TopLevelDestination(IssuesRoute, "Issues", R.drawable.ic_nav_issues),
    TopLevelDestination(ResultsRoute, "Results", R.drawable.ic_nav_results),
    TopLevelDestination(PortfolioRoute, "Portfolio", R.drawable.ic_nav_portfolio),
    TopLevelDestination(AccountsRoute, "Accounts", R.drawable.ic_nav_accounts),
)
