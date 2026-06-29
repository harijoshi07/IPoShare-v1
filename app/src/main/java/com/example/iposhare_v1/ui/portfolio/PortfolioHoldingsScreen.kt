package com.example.iposhare_v1.ui.portfolio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.components.AppModalScrim
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
fun PortfolioHoldingsScreen(
    onBack: () -> Unit,
    onApplicationsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
) {
    var appliedAccountId by rememberSaveable { mutableStateOf<String?>(null) }
    var appliedSortName by rememberSaveable {
        mutableStateOf(PortfolioHoldingSort.ValueHighToLow.name)
    }
    var draftAccountId by rememberSaveable { mutableStateOf<String?>(null) }
    var draftSortName by rememberSaveable {
        mutableStateOf(PortfolioHoldingSort.ValueHighToLow.name)
    }
    var filterSheetVisible by rememberSaveable { mutableStateOf(false) }
    val appliedSort = PortfolioHoldingSort.valueOf(appliedSortName)
    val uiState = portfolioSampleState(appliedAccountId)
    val holdings = uiState.holdings.sortedForPortfolio(appliedSort)

    PortfolioFilterSheetEffect(
        visible = filterSheetVisible,
        onVisibilityChange = onFilterSheetActiveChange,
    )
    BackHandler(enabled = filterSheetVisible) {
        filterSheetVisible = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PortfolioHoldingsContent(
            subtitle = uiState.selectedAccountLabel,
            summary = uiState.summary,
            holdings = holdings,
            onBack = onBack,
            onApplicationsClick = onApplicationsClick,
            onFilterClick = {
                draftAccountId = appliedAccountId
                draftSortName = appliedSortName
                filterSheetVisible = true
            },
            modifier = Modifier.fillMaxSize(),
        )
        if (filterSheetVisible) {
            AppModalScrim(onDismiss = { filterSheetVisible = false })
            PortfolioHoldingsFilterSheet(
                accounts = uiState.accounts,
                selectedAccountId = draftAccountId,
                selectedSort = PortfolioHoldingSort.valueOf(draftSortName),
                onAccountSelected = { draftAccountId = it },
                onSortSelected = { draftSortName = it.name },
                onReset = {
                    draftAccountId = null
                    draftSortName = PortfolioHoldingSort.ValueHighToLow.name
                },
                onCancel = { filterSheetVisible = false },
                onApply = {
                    appliedAccountId = draftAccountId
                    appliedSortName = draftSortName
                    filterSheetVisible = false
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun PortfolioHoldingsContent(
    subtitle: String,
    summary: PortfolioSummaryUiModel?,
    holdings: List<PortfolioHoldingUiModel>,
    onBack: () -> Unit,
    onApplicationsClick: () -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        PortfolioNestedTopBar(
            title = "Holdings",
            subtitle = subtitle,
            onBack = onBack,
            onFilterClick = onFilterClick,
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
                    selected = PortfolioHomeSection.Holdings,
                    includeOverview = false,
                    onApplicationsClick = onApplicationsClick,
                )
            }
            summary?.let { value ->
                item {
                    PortfolioHoldingsSummary(summary = value)
                }
            }
            item {
                PortfolioHoldingsTable(holdings = holdings)
            }
        }
    }
}

private fun List<PortfolioHoldingUiModel>.sortedForPortfolio(
    sort: PortfolioHoldingSort,
): List<PortfolioHoldingUiModel> = when (sort) {
    PortfolioHoldingSort.ValueHighToLow ->
        sortedByDescending { it.lastTransactionValue.numericPortfolioValue() }
    PortfolioHoldingSort.ValueLowToHigh ->
        sortedBy { it.lastTransactionValue.numericPortfolioValue() }
}

private fun String.numericPortfolioValue(): Long =
    filter(Char::isDigit).toLongOrNull() ?: 0L

@Preview(showBackground = true)
@Composable
private fun PortfolioHoldingsPreview() {
    IpoSharev1Theme {
        PortfolioHoldingsScreen(
            onBack = {},
            onApplicationsClick = {},
        )
    }
}
