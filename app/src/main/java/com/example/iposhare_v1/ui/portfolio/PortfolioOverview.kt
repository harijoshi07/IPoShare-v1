package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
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
                PortfolioMetricStrip(
                    summary = summary,
                    onApplicationsClick = onApplicationsClick,
                    onHoldingsClick = onHoldingsClick,
                )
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
                )
            }
        }
        uiState.applicationOutcomes?.let { outcomes ->
            item {
                PortfolioOutcomeCard(
                    totalReports = uiState.summary?.applicationCount ?: 0,
                    outcomes = outcomes,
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
                    rangeLabel = uiState.activityRangeLabel,
                )
            }
        }
    }
}

@Composable
private fun PortfolioMetricStrip(
    summary: PortfolioSummaryUiModel,
    onApplicationsClick: () -> Unit,
    onHoldingsClick: () -> Unit,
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
            modifier = Modifier.weight(1.16f),
        )
        PortfolioMetric(
            label = "Holdings",
            value = summary.holdingCount.toString(),
            supporting = "scripts",
            onClick = onHoldingsClick,
            modifier = Modifier.weight(1f),
        )
        PortfolioMetric(
            label = "Apps",
            value = summary.applicationCount.toString(),
            supporting = "reports",
            onClick = onApplicationsClick,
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
    onClick: (() -> Unit)? = null,
) {
    Surface(
        modifier = modifier
            .heightIn(min = 76.dp)
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                },
            ),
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
                } else if (onClick != null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Text(
                text = value,
                style = PortfolioMetricStyle,
            )
            Text(
                text = supporting,
                style = PortfolioSmallStyle,
                color = if (primary) {
                    MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}
