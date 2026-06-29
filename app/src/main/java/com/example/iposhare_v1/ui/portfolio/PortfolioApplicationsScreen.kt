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
import androidx.compose.foundation.lazy.items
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
fun PortfolioApplicationsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onHoldingsClick: (() -> Unit)? = null,
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
) {
    val viewModel = koinViewModel<PortfolioViewModel>()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filterSheetVisible = uiState.activeSheet == PortfolioSheet.ApplicationFilters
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
        PortfolioApplicationsContent(
            uiState = uiState,
            onBack = onBack,
            onHoldingsClick = onHoldingsClick,
            onOpenFilters = viewModel::openApplicationFilters,
            onDismissFilters = viewModel::dismissFilterSheet,
            onFilterAccountSelected = viewModel::selectApplicationFilterAccount,
            onFilterOutcomeSelected = viewModel::selectApplicationOutcome,
            onResetFilters = viewModel::resetApplicationFilterDraft,
            onApplyFilters = viewModel::applyApplicationFilters,
            onApplicationVisible = viewModel::onApplicationVisible,
            onRetryDetail = viewModel::retryApplicationDetail,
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
private fun PortfolioApplicationsContent(
    uiState: PortfolioUiState,
    onBack: () -> Unit,
    onHoldingsClick: (() -> Unit)?,
    onOpenFilters: () -> Unit,
    onDismissFilters: () -> Unit,
    onFilterAccountSelected: (String?) -> Unit,
    onFilterOutcomeSelected: (PortfolioApplicationOutcome?) -> Unit,
    onResetFilters: () -> Unit,
    onApplyFilters: () -> Unit,
    onApplicationVisible: (PortfolioApplicationUiId) -> Unit,
    onRetryDetail: (PortfolioApplicationUiId) -> Unit,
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
                title = "Applications",
                subtitle = uiState.applicationDataSubtitle(
                    uiState.applicationFilters.accountLabel(uiState.accounts),
                ),
                onBack = onBack,
                onFilterClick = onOpenFilters,
            )
            AppPullToRefresh(
                isRefreshing = uiState.isRefreshing,
                enabled = true,
                onRefresh = onRefresh,
                modifier = Modifier.weight(1f),
            ) {
                if (uiState.applicationCacheState == PortfolioCacheState.Available) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 8.dp,
                            end = 16.dp,
                            bottom = 16.dp,
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        item {
                            PortfolioSectionTabs(
                                selected = PortfolioHomeSection.Applications,
                                includeOverview = false,
                                onHoldingsClick = onHoldingsClick,
                            )
                        }
                        if (!uiState.isOnline || uiState.applicationRefreshError != null) {
                            item {
                                PortfolioCacheWarning(
                                    isOnline = uiState.isOnline,
                                    refreshError = uiState.applicationRefreshError,
                                )
                            }
                        }
                        items(
                            items = uiState.filteredApplications,
                            key = { application ->
                                "${application.id.accountId}:" +
                                    "${application.id.source}:${application.id.remoteId}"
                            },
                        ) { application ->
                            LaunchedEffect(application.id, application.detailState) {
                                if (
                                    application.detailState ==
                                    PortfolioApplicationDetailState.NotRequested
                                ) {
                                    onApplicationVisible(application.id)
                                }
                            }
                            PortfolioApplicationCard(
                                application = application,
                                onRetryDetail = { onRetryDetail(application.id) },
                            )
                        }
                    }
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        PortfolioSectionTabs(
                            selected = PortfolioHomeSection.Applications,
                            includeOverview = false,
                            onHoldingsClick = onHoldingsClick,
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 8.dp,
                            ),
                        )
                        PortfolioCacheStateContent(
                            state = uiState.applicationCacheState,
                            onRefresh = onRefresh,
                            modifier = Modifier.weight(1f),
                            loadingMessage = "Loading application reports…",
                            emptyMessage = "No applications match these filters.",
                            offlineMessage =
                                "You’re offline and no saved applications are available yet.",
                            errorMessage = "Couldn’t sync application reports.",
                        )
                    }
                }
            }
        }
        if (uiState.activeSheet == PortfolioSheet.ApplicationFilters) {
            AppModalScrim(onDismiss = onDismissFilters)
            PortfolioApplicationsFilterSheet(
                accounts = uiState.accounts,
                selectedAccountId = uiState.applicationFilterDraft.accountId,
                selectedOutcome = uiState.applicationFilterDraft.outcome,
                onAccountSelected = onFilterAccountSelected,
                onOutcomeSelected = onFilterOutcomeSelected,
                onReset = onResetFilters,
                onCancel = onDismissFilters,
                onApply = onApplyFilters,
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

private fun PortfolioApplicationFilters.accountLabel(
    accounts: List<PortfolioAccountUiModel>,
): String = accountId
    ?.let { selectedId -> accounts.firstOrNull { it.id == selectedId }?.displayName }
    ?: "All accounts"

@Preview(showBackground = true)
@Composable
private fun PortfolioApplicationsPreview() {
    IpoSharev1Theme {
        PortfolioApplicationsContent(
            uiState = portfolioSampleState(),
            onBack = {},
            onHoldingsClick = {},
            onOpenFilters = {},
            onDismissFilters = {},
            onFilterAccountSelected = {},
            onFilterOutcomeSelected = {},
            onResetFilters = {},
            onApplyFilters = {},
            onApplicationVisible = {},
            onRetryDetail = {},
            onRefresh = {},
        )
    }
}
