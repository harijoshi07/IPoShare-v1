package com.example.iposhare_v1.ui.portfolio

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

private const val ALL_FILTER_ID = "all"

@Composable
internal fun PortfolioApplicationsFilterSheet(
    accounts: List<PortfolioAccountUiModel>,
    selectedAccountId: String?,
    selectedOutcome: PortfolioApplicationOutcome?,
    onAccountSelected: (String?) -> Unit,
    onOutcomeSelected: (PortfolioApplicationOutcome?) -> Unit,
    onReset: () -> Unit,
    onCancel: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PortfolioFilterSheetLayout(
        title = "Filter apps",
        onReset = onReset,
        onCancel = onCancel,
        onApply = onApply,
        modifier = modifier,
    ) {
        PortfolioFilterChoiceGroup(
            label = "Account",
            options = accountChoices(accounts),
            selectedId = selectedAccountId ?: ALL_FILTER_ID,
            onSelected = { id ->
                onAccountSelected(id.takeUnless { it == ALL_FILTER_ID })
            },
        )
        PortfolioFilterChoiceGroup(
            label = "Status",
            options = listOf(PortfolioFilterChoice(ALL_FILTER_ID, "All")) +
                PortfolioApplicationOutcome.entries.map { outcome ->
                    PortfolioFilterChoice(outcome.name, outcome.name)
                },
            selectedId = selectedOutcome?.name ?: ALL_FILTER_ID,
            onSelected = { id ->
                onOutcomeSelected(
                    id.takeUnless { it == ALL_FILTER_ID }
                        ?.let { name -> PortfolioApplicationOutcome.valueOf(name) },
                )
            },
        )
    }
}

@Composable
internal fun PortfolioHoldingsFilterSheet(
    accounts: List<PortfolioAccountUiModel>,
    selectedAccountId: String?,
    selectedSort: PortfolioHoldingSort,
    onAccountSelected: (String?) -> Unit,
    onSortSelected: (PortfolioHoldingSort) -> Unit,
    onReset: () -> Unit,
    onCancel: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PortfolioFilterSheetLayout(
        title = "Filter holdings",
        onReset = onReset,
        onCancel = onCancel,
        onApply = onApply,
        modifier = modifier,
    ) {
        PortfolioFilterChoiceGroup(
            label = "Account",
            options = accountChoices(accounts),
            selectedId = selectedAccountId ?: ALL_FILTER_ID,
            onSelected = { id ->
                onAccountSelected(id.takeUnless { it == ALL_FILTER_ID })
            },
        )
        PortfolioFilterChoiceGroup(
            label = "Sort",
            options = listOf(
                PortfolioFilterChoice(
                    PortfolioHoldingSort.ValueHighToLow.name,
                    "Value high to low",
                ),
                PortfolioFilterChoice(
                    PortfolioHoldingSort.ValueLowToHigh.name,
                    "Value low to high",
                ),
            ),
            selectedId = selectedSort.name,
            onSelected = { id -> onSortSelected(PortfolioHoldingSort.valueOf(id)) },
        )
    }
}

private fun accountChoices(
    accounts: List<PortfolioAccountUiModel>,
): List<PortfolioFilterChoice> =
    listOf(PortfolioFilterChoice(ALL_FILTER_ID, "All accounts")) +
        accounts.map { account ->
            PortfolioFilterChoice(account.id, account.displayName)
        }
