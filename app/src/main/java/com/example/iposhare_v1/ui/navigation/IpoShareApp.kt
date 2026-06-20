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
import com.example.iposhare_v1.ui.dashboard.DashboardScreen
import com.example.iposhare_v1.ui.issues.IssuesScreen
import com.example.iposhare_v1.ui.portfolio.PortfolioScreen
import com.example.iposhare_v1.ui.results.CdscFallbackScreen
import com.example.iposhare_v1.ui.results.ResultsScreen
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
fun IpoShareApp() {
    val topLevelBackStack = remember { TopLevelBackStack<IpoShareRoute>(DashboardRoute) }
    var resultsSearchActive by remember { mutableStateOf(false) }
    var resultsFilterSheetActive by remember { mutableStateOf(false) }
    var resultsCheckSheetActive by remember { mutableStateOf(false) }
    var cdscFallbackBoid by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (
                    !resultsSearchActive &&
                    !resultsFilterSheetActive &&
                    !resultsCheckSheetActive &&
                    cdscFallbackBoid == null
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
                            DashboardScreen()
                        }
                        entry<IssuesRoute> {
                            IssuesScreen()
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
                                onCdscFallbackRequested = { boid ->
                                    cdscFallbackBoid = boid
                                },
                            )
                        }
                        entry<PortfolioRoute> {
                            PortfolioScreen()
                        }
                        entry<AccountsRoute> {
                            AccountsScreen()
                        }
                    },
                )
            }
        }
        cdscFallbackBoid?.let { boid ->
            CdscFallbackScreen(
                boid = boid,
                onClose = { cdscFallbackBoid = null },
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun IpoShareAppPreview() {
    IpoSharev1Theme {
        IpoShareApp()
    }
}
