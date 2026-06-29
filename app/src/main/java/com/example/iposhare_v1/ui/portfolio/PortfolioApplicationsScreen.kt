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
fun PortfolioApplicationsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onHoldingsClick: (() -> Unit)? = null,
    onFilterSheetActiveChange: (Boolean) -> Unit = {},
) {
    var appliedAccountId by rememberSaveable { mutableStateOf<String?>(null) }
    var appliedOutcomeName by rememberSaveable { mutableStateOf<String?>(null) }
    var draftAccountId by rememberSaveable { mutableStateOf<String?>(null) }
    var draftOutcomeName by rememberSaveable { mutableStateOf<String?>(null) }
    var filterSheetVisible by rememberSaveable { mutableStateOf(false) }
    val appliedOutcome = appliedOutcomeName?.let { name ->
        PortfolioApplicationOutcome.valueOf(name)
    }
    val uiState = portfolioSampleState(appliedAccountId)
    val applications = uiState.applications.filter { application ->
        appliedOutcome == null || application.outcome == appliedOutcome
    }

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
        PortfolioApplicationsContent(
            subtitle = uiState.selectedAccountLabel,
            applications = applications,
            onBack = onBack,
            onHoldingsClick = onHoldingsClick,
            onFilterClick = {
                draftAccountId = appliedAccountId
                draftOutcomeName = appliedOutcomeName
                filterSheetVisible = true
            },
            modifier = Modifier.fillMaxSize(),
        )
        if (filterSheetVisible) {
            AppModalScrim(onDismiss = { filterSheetVisible = false })
            PortfolioApplicationsFilterSheet(
                accounts = uiState.accounts,
                selectedAccountId = draftAccountId,
                selectedOutcome = draftOutcomeName?.let { name ->
                    PortfolioApplicationOutcome.valueOf(name)
                },
                onAccountSelected = { draftAccountId = it },
                onOutcomeSelected = { draftOutcomeName = it?.name },
                onReset = {
                    draftAccountId = null
                    draftOutcomeName = null
                },
                onCancel = { filterSheetVisible = false },
                onApply = {
                    appliedAccountId = draftAccountId
                    appliedOutcomeName = draftOutcomeName
                    filterSheetVisible = false
                },
                modifier = Modifier.align(Alignment.BottomCenter),
            )
        }
    }
}

@Composable
private fun PortfolioApplicationsContent(
    subtitle: String,
    applications: List<PortfolioApplicationUiModel>,
    onBack: () -> Unit,
    onHoldingsClick: (() -> Unit)?,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        PortfolioNestedTopBar(
            title = "Applications",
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
                    selected = PortfolioHomeSection.Applications,
                    includeOverview = false,
                    onHoldingsClick = onHoldingsClick,
                )
            }
            if (applications.isEmpty()) {
                item {
                    Text(
                        text = "No applications match these filters.",
                        style = PortfolioBodyStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(
                    items = applications,
                    key = { application ->
                        "${application.accountId}:${application.symbol}:${application.audience}"
                    },
                ) { application ->
                    PortfolioApplicationCard(application = application)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PortfolioApplicationsPreview() {
    IpoSharev1Theme {
        PortfolioApplicationsScreen(onBack = {})
    }
}
