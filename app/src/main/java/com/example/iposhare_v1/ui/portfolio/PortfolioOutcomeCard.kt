package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

internal val PortfolioRejectedColor = Color(0xFF9B3A32)

@Composable
internal fun PortfolioOutcomeCard(
    totalReports: Int,
    outcomes: PortfolioApplicationOutcomeSummary,
    modifier: Modifier = Modifier,
) {
    val total = (
        outcomes.pendingCount +
            outcomes.allottedCount +
            outcomes.rejectedCount +
            outcomes.unknownCount
        )
        .coerceAtLeast(1)
    PortfolioPanel(modifier = modifier) {
        PortfolioPanelHeader(title = "Application outcomes", action = "Apps")
        Text(
            text = "$totalReports reports across active and migrated sources",
            modifier = Modifier.padding(top = 8.dp),
            style = PortfolioBodyStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
        ) {
            OutcomeSegment(outcomes.pendingCount, total, IpoWarning)
            OutcomeSegment(outcomes.allottedCount, total, IpoSuccess)
            OutcomeSegment(outcomes.rejectedCount, total, PortfolioRejectedColor)
            OutcomeSegment(
                outcomes.unknownCount,
                total,
                MaterialTheme.colorScheme.outline,
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = androidx.compose.foundation.layout.Arrangement.SpaceAround,
        ) {
            OutcomeCount(outcomes.pendingCount, "Pending")
            OutcomeCount(outcomes.allottedCount, "Allotted")
            OutcomeCount(outcomes.rejectedCount, "Rejected")
            OutcomeCount(outcomes.unknownCount, "Unknown")
        }
    }
}

@Composable
private fun RowScope.OutcomeSegment(
    count: Int,
    total: Int,
    color: Color,
) {
    Box(
        modifier = Modifier
            .weight(count.toFloat().coerceAtLeast(0.01f) / total)
            .background(color)
            .size(width = 1.dp, height = 8.dp),
    )
}

@Composable
private fun OutcomeCount(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), style = PortfolioHeadlineStyle)
        Text(
            text = label,
            style = PortfolioSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
