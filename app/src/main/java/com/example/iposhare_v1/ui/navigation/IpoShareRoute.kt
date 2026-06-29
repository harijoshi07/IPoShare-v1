package com.example.iposhare_v1.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

sealed interface IpoShareRoute : NavKey

@Serializable
data object DashboardRoute : IpoShareRoute

@Serializable
data object IssuesRoute : IpoShareRoute

@Serializable
data object ResultsRoute : IpoShareRoute

@Serializable
data object PortfolioRoute : IpoShareRoute

@Serializable
data object PortfolioApplicationsRoute : IpoShareRoute

@Serializable
data object PortfolioHoldingsRoute : IpoShareRoute

@Serializable
data object AccountsRoute : IpoShareRoute
