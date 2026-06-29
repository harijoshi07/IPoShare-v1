package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
internal fun PortfolioOverview(
    uiState: PortfolioUiState,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        uiState.summary?.let { summary ->
            item { PortfolioMetricStrip(summary = summary) }
        }
        item {
            PortfolioSectionTabs(
                selected = uiState.selectedHomeSection,
            )
        }
        item {
            PortfolioConcentrationCard(
                items = uiState.concentration,
                topHoldingsBasisPoints = uiState.topHoldingsConcentrationBasisPoints,
            )
        }
        uiState.applicationOutcomes?.let { outcomes ->
            item {
                PortfolioOutcomeCard(
                    totalReports = uiState.summary?.applicationCount ?: 0,
                    outcomes = outcomes,
                )
            }
        }
        item {
            PortfolioTimelineCard(applications = uiState.applications.take(3))
        }
        item {
            PortfolioActivityCard(days = uiState.activityDays)
        }
    }
}

@Composable
private fun PortfolioMetricStrip(
    summary: PortfolioSummaryUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PortfolioMetric(
            label = "Prev close value",
            value = summary.previousCloseValue,
            supporting = "Last trans ${summary.lastTransactionValue}",
            primary = true,
            modifier = Modifier.weight(1.35f),
        )
        PortfolioMetric(
            label = "Holdings",
            value = summary.holdingCount.toString(),
            supporting = "scripts",
            modifier = Modifier.weight(1f),
        )
        PortfolioMetric(
            label = "Apps",
            value = summary.applicationCount.toString(),
            supporting = "reports",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PortfolioMetric(
    label: String,
    value: String,
    supporting: String,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
) {
    Surface(
        modifier = modifier.heightIn(min = 94.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (primary) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.62f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label.uppercase(),
                style = PortfolioSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = PortfolioMetricStyle,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = supporting,
                style = PortfolioSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PortfolioSectionTabs(
    selected: PortfolioHomeSection,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PortfolioHomeSection.entries.forEach { section ->
            val selectedSection = section == selected
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                color = if (selectedSection) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                },
                contentColor = if (selectedSection) {
                    Color.White
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            ) {
                Box(
                    modifier = Modifier.padding(vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(section.label, style = PortfolioPillStyle)
                }
            }
        }
    }
}

private val PortfolioHomeSection.label: String
    get() = when (this) {
        PortfolioHomeSection.Overview -> "Overview"
        PortfolioHomeSection.Holdings -> "Holdings"
        PortfolioHomeSection.Applications -> "Apps"
    }
