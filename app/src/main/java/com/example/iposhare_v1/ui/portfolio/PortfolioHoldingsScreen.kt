package com.example.iposhare_v1.ui.portfolio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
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
import com.example.iposhare_v1.ui.components.AppModalScrim
import com.example.iposhare_v1.ui.components.AppPullToRefresh
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun PortfolioHoldingsScreen(
    onBack: () -> Unit,
    onApplicationsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
) {
    val viewModel = koinViewModel<PortfolioViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filterSheetVisible = uiState.activeSheet == PortfolioSheet.HoldingFilters
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, snackbarHostState) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is PortfolioEffect.ShowSnackbar ->
                    snackbarHostState.showSnackbar(effect.message)
            }
        }
    }
    PortfolioFilterSheetEffect(
        visible = filterSheetVisible,
        onVisibilityChange = onFilterSheetActiveChange,
    )
    BackHandler(enabled = filterSheetVisible, onBack = viewModel::dismissFilterSheet)

    Box(modifier = modifier.fillMaxSize()) {
        PortfolioHoldingsContent(
            uiState = uiState,
            onBack = onBack,
            onApplicationsClick = onApplicationsClick,
            onOpenFilters = viewModel::openHoldingFilters,
            onDismissFilters = viewModel::dismissFilterSheet,
            onFilterAccountSelected = viewModel::selectHoldingFilterAccount,
            onSortSelected = viewModel::selectHoldingSort,
            onResetFilters = viewModel::resetHoldingFilterDraft,
            onApplyFilters = viewModel::applyHoldingFilters,
            onRefresh = viewModel::refresh,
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
private fun PortfolioHoldingsContent(
    uiState: PortfolioUiState,
    onBack: () -> Unit,
    onApplicationsClick: () -> Unit,
    onOpenFilters: () -> Unit,
    onDismissFilters: () -> Unit,
    onFilterAccountSelected: (String?) -> Unit,
    onSortSelected: (PortfolioHoldingSort) -> Unit,
    onResetFilters: () -> Unit,
    onApplyFilters: () -> Unit,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PortfolioNestedTopBar(
                title = "Holdings",
                subtitle = uiState.holdingFilters.accountLabel(uiState.accounts),
                onBack = onBack,
                onFilterClick = onOpenFilters,
            )
            AppPullToRefresh(
                isRefreshing = uiState.isRefreshing,
                enabled = true,
                onRefresh = onRefresh,
                modifier = Modifier.weight(1f),
            ) {
                if (uiState.holdingCacheState == PortfolioCacheState.Available) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 12.dp,
                            end = 16.dp,
                            bottom = 16.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            PortfolioSectionTabs(
                                selected = PortfolioHomeSection.Holdings,
                                includeOverview = false,
                                onApplicationsClick = onApplicationsClick,
                            )
                        }
                        if (!uiState.isOnline || uiState.holdingRefreshError != null) {
                            item {
                                PortfolioCacheWarning(
                                    isOnline = uiState.isOnline,
                                    refreshError = uiState.holdingRefreshError,
                                )
                            }
                        }
                        uiState.holdingSummary?.let { summary ->
                            item {
                                PortfolioHoldingsSummary(summary = summary)
                            }
                        }
                        item {
                            PortfolioHoldingsTable(holdings = uiState.filteredHoldings)
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        PortfolioSectionTabs(
                            selected = PortfolioHomeSection.Holdings,
                            includeOverview = false,
                            onApplicationsClick = onApplicationsClick,
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 12.dp,
                            ),
                        )
                        PortfolioCacheStateContent(
                            state = uiState.holdingCacheState,
                            onRefresh = onRefresh,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
        if (uiState.activeSheet == PortfolioSheet.HoldingFilters) {
            AppModalScrim(onDismiss = onDismissFilters)
            PortfolioHoldingsFilterSheet(
                accounts = uiState.accounts,
                selectedAccountId = uiState.holdingFilterDraft.accountId,
                selectedSort = uiState.holdingFilterDraft.sort,
                onAccountSelected = onFilterAccountSelected,
                onSortSelected = onSortSelected,
                onReset = onResetFilters,
                onCancel = onDismissFilters,
                onApply = onApplyFilters,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

private fun PortfolioHoldingFilters.accountLabel(
    accounts: List<PortfolioAccountUiModel>,
): String = accountId
    ?.let { selectedId -> accounts.firstOrNull { it.id == selectedId }?.displayName }
    ?: "All accounts"

@Preview(showBackground = true)
@Composable
private fun PortfolioHoldingsPreview() {
    IpoSharev1Theme {
        PortfolioHoldingsContent(
            uiState = portfolioSampleState(),
            onBack = {},
            onApplicationsClick = {},
            onOpenFilters = {},
            onDismissFilters = {},
            onFilterAccountSelected = {},
            onSortSelected = {},
            onResetFilters = {},
            onApplyFilters = {},
            onRefresh = {},
        )
    }
}
