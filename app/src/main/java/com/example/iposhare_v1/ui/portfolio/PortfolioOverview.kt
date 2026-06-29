package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

@Composable
internal fun PortfolioOverview(
    uiState: PortfolioUiState,
    onApplicationsClick: () -> Unit,
    onHoldingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        uiState.summary?.let { summary ->
            item {
                PortfolioMetricStrip(summary = summary)
            }
        }
        if (!uiState.isOnline || uiState.refreshError != null) {
            item {
                PortfolioCacheWarning(
                    isOnline = uiState.isOnline,
                    refreshError = uiState.refreshError,
                )
            }
        }
        if (uiState.concentration.isNotEmpty()) {
            item {
                PortfolioConcentrationCard(
                    items = uiState.concentration,
                    topHoldingsBasisPoints = uiState.topHoldingsConcentrationBasisPoints,
                    onHoldingsClick = onHoldingsClick,
                )
            }
        }
        uiState.applicationOutcomes?.let { outcomes ->
            item {
                PortfolioOutcomeCard(
                    totalReports = uiState.summary?.applicationCount ?: 0,
                    outcomes = outcomes,
                    onApplicationsClick = onApplicationsClick,
                )
            }
        }
        if (uiState.applications.isNotEmpty()) {
            item {
                PortfolioTimelineCard(applications = uiState.applications.take(3))
            }
        }
        if (uiState.activityDays.isNotEmpty()) {
            item {
                PortfolioActivityCard(
                    days = uiState.activityDays,
                    events = uiState.activityEvents,
                    applications = uiState.applications.take(3),
                    rangeLabel = uiState.activityRangeLabel,
                )
            }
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
            modifier = Modifier
                .weight(1.16f)
                .height(94.dp),
        )
        PortfolioMetric(
            label = "Holdings",
            value = summary.holdingCount.toString(),
            supporting = "scripts",
            modifier = Modifier
                .weight(1f)
                .height(94.dp),
        )
        PortfolioMetric(
            label = "Apps",
            value = summary.applicationCount.toString(),
            supporting = "reports",
            modifier = Modifier
                .weight(1f)
                .height(94.dp),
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
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (primary) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
        contentColor = if (primary) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurface
        },
        border = if (primary) {
            null
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        },
    ) {
        Column(
            modifier = Modifier.padding(11.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = label.uppercase(),
                style = PortfolioSmallStyle,
                color = if (primary) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.76f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = PortfolioMetricStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = supporting,
                style = PortfolioSmallStyle,
                color = if (primary) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
