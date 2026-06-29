package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iposhare_v1.R
import com.example.iposhare_v1.ui.components.AppPullToRefresh
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PortfolioScreen(
    onApplicationsClick: () -> Unit,
    onHoldingsClick: () -> Unit,
    onOpenAccounts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel = koinViewModel<PortfolioViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PortfolioEffect.ShowSnackbar ->
                    snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        PortfolioContent(
            uiState = uiState,
            onAccountSelected = viewModel::selectHomeAccount,
            onRefresh = viewModel::refresh,
            onOpenAccounts = onOpenAccounts,
            onApplicationsClick = onApplicationsClick,
            onHoldingsClick = onHoldingsClick,
            modifier = Modifier.fillMaxSize(),
        )
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp),
        )
    }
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
        if (!uiState.isApplicantDataReady) {
            PortfolioCacheStateContent(
                state = PortfolioCacheState.Loading,
                onRefresh = onRefresh,
            )
        } else if (uiState.isPreLogin) {
            PortfolioPreLoginContent(
                onOpenAccounts = onOpenAccounts,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                PortfolioTopBar(
                    subtitle = uiState.dataSubtitle(uiState.selectedAccountLabel),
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
                AppPullToRefresh(
                    isRefreshing = uiState.isRefreshing,
                    enabled = true,
                    onRefresh = onRefresh,
                    modifier = Modifier.weight(1f),
                ) {
                    if (uiState.cacheState == PortfolioCacheState.Available) {
                        PortfolioOverview(
                            uiState = uiState,
                            onApplicationsClick = onApplicationsClick,
                            onHoldingsClick = onHoldingsClick,
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        Column(modifier = Modifier.fillMaxSize()) {
                            PortfolioSectionTabs(
                                selected = PortfolioHomeSection.Overview,
                                onApplicationsClick = onApplicationsClick,
                                onHoldingsClick = onHoldingsClick,
                                modifier = Modifier.padding(
                                    horizontal = 16.dp,
                                    vertical = 8.dp,
                                ),
                            )
                            PortfolioCacheStateContent(
                                state = uiState.cacheState,
                                onRefresh = onRefresh,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
}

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
            uiState = PortfolioUiState(isApplicantDataReady = true),
            onAccountSelected = {},
            onRefresh = {},
            onOpenAccounts = {},
            onApplicationsClick = {},
            onHoldingsClick = {},
        )
    }
}
