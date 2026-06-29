package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme

@Composable
fun PortfolioHoldingsScreen(
    onBack: () -> Unit,
    onApplicationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiState = portfolioSampleState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PortfolioNestedTopBar(
            title = "Holdings",
            subtitle = "All accounts",
            onBack = onBack,
            onFilterClick = null,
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
            uiState.summary?.let { summary ->
                item {
                    PortfolioHoldingsSummary(summary = summary)
                }
            }
            item {
                PortfolioHoldingsTable(holdings = uiState.holdings)
            }
        }
    }
}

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
