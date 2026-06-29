package com.example.iposhare_v1.ui.portfolio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.iposhare_v1.ui.components.AppModalScrim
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

    PortfolioFilterSheetEffect(
        visible = filterSheetVisible,
        onVisibilityChange = onFilterSheetActiveChange,
    )
    BackHandler(enabled = filterSheetVisible, onBack = viewModel::dismissFilterSheet)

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
        modifier = modifier,
    )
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
                subtitle = uiState.dataSubtitle(
                    uiState.applicationFilters.accountLabel(uiState.accounts),
                ),
                onBack = onBack,
                onFilterClick = onOpenFilters,
            )
            LazyColumn(
                modifier = Modifier.weight(1f),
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
                if (uiState.filteredApplications.isEmpty()) {
                    item {
                        Text(
                            text = "No applications match these filters.",
                            style = PortfolioBodyStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                } else {
                    items(
                        items = uiState.filteredApplications,
                        key = { application ->
                            "${application.accountId}:${application.symbol}:${application.audience}"
                        },
                    ) { application ->
                        PortfolioApplicationCard(application = application)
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
        )
    }
}
