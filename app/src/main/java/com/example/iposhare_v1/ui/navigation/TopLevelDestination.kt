package com.example.iposhare_v1.ui.navigation

data class TopLevelDestination(
    val route: IpoShareRoute,
    val label: String,
    val iconText: String,
)

val TopLevelDestinations = listOf(
    TopLevelDestination(DashboardRoute, "Dashboard", "D"),
    TopLevelDestination(IssuesRoute, "Issues", "I"),
    TopLevelDestination(ResultsRoute, "Results", "R"),
    TopLevelDestination(PortfolioRoute, "Portfolio", "P"),
    TopLevelDestination(AccountsRoute, "Accounts", "A"),
)
