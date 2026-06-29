package com.example.iposhare_v1.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.iposhare_v1.ui.accounts.AccountsScreen
import com.example.iposhare_v1.ui.accounts.AccountsModalScrimColor
import com.example.iposhare_v1.ui.components.AppModalSystemBarScrim
import com.example.iposhare_v1.ui.components.AppModalScrimColor
import com.example.iposhare_v1.ui.dashboard.DashboardScreen
import com.example.iposhare_v1.ui.issues.IssuesScreen
import com.example.iposhare_v1.ui.portfolio.PortfolioApplicationsScreen
import com.example.iposhare_v1.ui.portfolio.PortfolioHoldingsScreen
import com.example.iposhare_v1.ui.portfolio.PortfolioScreen
import com.example.iposhare_v1.ui.results.ResultsScreen
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
fun IpoShareApp() {
    val topLevelBackStack = remember { TopLevelBackStack<IpoShareRoute>(DashboardRoute) }
    var issuesSearchActive by remember { mutableStateOf(false) }
    var resultsSearchActive by remember { mutableStateOf(false) }
    var resultsFilterSheetActive by remember { mutableStateOf(false) }
    var resultsCheckSheetActive by remember { mutableStateOf(false) }
    var resultsCdscModalActive by remember { mutableStateOf(false) }
    var applicantSetupActive by remember { mutableStateOf(false) }
    var applicantModalActive by remember { mutableStateOf(false) }
    var portfolioFilterSheetActive by remember { mutableStateOf(false) }
    val portfolioNestedActive = when (topLevelBackStack.backStack.lastOrNull()) {
        PortfolioApplicationsRoute, PortfolioHoldingsRoute -> true
        else -> false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (
                    !issuesSearchActive &&
                    !resultsSearchActive &&
                    !resultsFilterSheetActive &&
                    !resultsCheckSheetActive &&
                    !resultsCdscModalActive &&
                    !applicantSetupActive &&
                    !applicantModalActive &&
                    !portfolioNestedActive
                ) {
                    IpoShareBottomBar(
                        selectedRoute = topLevelBackStack.topLevelKey,
                        onDestinationClick = topLevelBackStack::addTopLevel,
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                NavDisplay(
                    backStack = topLevelBackStack.backStack,
                    onBack = { topLevelBackStack.removeLast() },
                    entryProvider = entryProvider {
                        entry<DashboardRoute> {
                            DashboardScreen(
                                onIssuesClick = {
                                    topLevelBackStack.addTopLevel(IssuesRoute)
                                },
                                onResultsClick = {
                                    topLevelBackStack.addTopLevel(ResultsRoute)
                                },
                            )
                        }
                        entry<IssuesRoute> {
                            IssuesScreen(
                                onSearchActiveChange = { active ->
                                    issuesSearchActive = active
                                },
                            )
                        }
                        entry<ResultsRoute> {
                            ResultsScreen(
                                onSearchActiveChange = { active ->
                                    resultsSearchActive = active
                                },
                                onFilterSheetActiveChange = { active ->
                                    resultsFilterSheetActive = active
                                },
                                onResultCheckSheetActiveChange = { active ->
                                    resultsCheckSheetActive = active
                                },
                                onCdscModalActiveChange = { active ->
                                    resultsCdscModalActive = active
                                },
                            )
                        }
                        entry<PortfolioRoute> {
                            PortfolioScreen(
                                onApplicationsClick = {
                                    topLevelBackStack.add(PortfolioApplicationsRoute)
                                },
                                onHoldingsClick = {
                                    topLevelBackStack.add(PortfolioHoldingsRoute)
                                },
                                onOpenAccounts = {
                                    topLevelBackStack.addTopLevel(AccountsRoute)
                                },
                            )
                        }
                        entry<PortfolioApplicationsRoute> {
                            PortfolioApplicationsScreen(
                                onBack = topLevelBackStack::removeLast,
                                onHoldingsClick = {
                                    topLevelBackStack.replaceLast(PortfolioHoldingsRoute)
                                },
                                onFilterSheetActiveChange = { active ->
                                    portfolioFilterSheetActive = active
                                },
                            )
                        }
                        entry<PortfolioHoldingsRoute> {
                            PortfolioHoldingsScreen(
                                onBack = topLevelBackStack::removeLast,
                                onApplicationsClick = {
                                    topLevelBackStack.replaceLast(PortfolioApplicationsRoute)
                                },
                                onFilterSheetActiveChange = { active ->
                                    portfolioFilterSheetActive = active
                                },
                            )
                        }
                        entry<AccountsRoute> {
                            AccountsScreen(
                                onApplicantSetupActiveChange = { active ->
                                    applicantSetupActive = active
                                },
                                onApplicantModalActiveChange = { active ->
                                    applicantModalActive = active
                                },
                            )
                        }
                    },
                )
            }
        }
        AppModalSystemBarScrim(
            visible = resultsFilterSheetActive ||
                resultsCheckSheetActive ||
                resultsCdscModalActive ||
                applicantModalActive ||
                portfolioFilterSheetActive,
            color = if (applicantModalActive) {
                AccountsModalScrimColor
            } else {
                AppModalScrimColor
            },
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun IpoShareAppPreview() {
    IpoSharev1Theme {
        IpoShareApp()
    }
}
