package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.iposhare_v1.R
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
fun PortfolioScreen(
    onApplicationsClick: () -> Unit,
    onHoldingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedAccountId by rememberSaveable { mutableStateOf<String?>(null) }
    PortfolioContent(
        uiState = portfolioSampleState(selectedAccountId),
        onAccountSelected = { selectedAccountId = it },
        onRefresh = {},
        onOpenAccounts = {},
        onApplicationsClick = onApplicationsClick,
        onHoldingsClick = onHoldingsClick,
        modifier = modifier,
    )
}

@Composable
internal fun PortfolioContent(
    uiState: PortfolioUiState,
    onAccountSelected: (String?) -> Unit,
    onRefresh: () -> Unit,
    onOpenAccounts: () -> Unit,
    onApplicationsClick: () -> Unit,
    onHoldingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (uiState.isPreLogin) {
            PortfolioPreLoginContent(
                onOpenAccounts = onOpenAccounts,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                PortfolioTopBar(
                    subtitle = selectedAccountLabel(uiState),
                    iconRes = R.drawable.ic_refresh,
                    iconDescription = "Refresh portfolio",
                    isRefreshing = uiState.isRefreshing,
                    onIconClick = onRefresh,
                )
                PortfolioAccountSwitcher(
                    accounts = uiState.accounts,
                    selectedAccountId = uiState.selectedAccountId,
                    onAccountSelected = onAccountSelected,
                )
                PortfolioOverview(
                    uiState = uiState,
                    onApplicationsClick = onApplicationsClick,
                    onHoldingsClick = onHoldingsClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

private fun selectedAccountLabel(uiState: PortfolioUiState): String =
    uiState.selectedAccountId
        ?.let { selectedId -> uiState.accounts.firstOrNull { it.id == selectedId }?.displayName }
        ?: "All accounts"

@Preview(showBackground = true)
@Composable
private fun PortfolioHomePreview() {
    IpoSharev1Theme {
        PortfolioContent(
            uiState = portfolioSampleState(),
            onAccountSelected = {},
            onRefresh = {},
            onOpenAccounts = {},
            onApplicationsClick = {},
            onHoldingsClick = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PortfolioPreLoginPreview() {
    IpoSharev1Theme {
        PortfolioContent(
            uiState = PortfolioUiState(),
            onAccountSelected = {},
            onRefresh = {},
            onOpenAccounts = {},
            onApplicationsClick = {},
            onHoldingsClick = {},
        )
    }
}
