package com.example.iposhare_v1.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.example.iposhare_v1.ui.accounts.AccountsScreen
import com.example.iposhare_v1.ui.dashboard.DashboardScreen
import com.example.iposhare_v1.ui.issues.IssuesScreen
import com.example.iposhare_v1.ui.portfolio.PortfolioScreen
import com.example.iposhare_v1.ui.results.ResultsScreen
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
fun IpoShareApp() {
    val topLevelBackStack = remember { TopLevelBackStack<IpoShareRoute>(DashboardRoute) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0.dp),
        bottomBar = {
            IpoShareBottomBar(
                selectedRoute = topLevelBackStack.topLevelKey,
                onDestinationClick = topLevelBackStack::addTopLevel,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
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
                        ResultsScreen()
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
}

@Composable
private fun IpoShareBottomBar(
    selectedRoute: IpoShareRoute,
    onDestinationClick: (IpoShareRoute) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
    ) {
        TopLevelDestinations.forEach { destination ->
            val isSelected = destination.route == selectedRoute
            NavigationBarItem(
                selected = isSelected,
                onClick = { onDestinationClick(destination.route) },
                icon = {
                    NavIcon(
                        text = destination.iconText,
                        selected = isSelected,
                    )
                },
                label = {
                    Text(destination.label)
                },
                alwaysShowLabel = true,
            )
        }
    }
}

@Composable
private fun NavIcon(
    text: String,
    selected: Boolean,
) {
    val containerColor = if (selected) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape),
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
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
