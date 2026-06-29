package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

internal val PortfolioRejectedColor = Color(0xFF9B3A32)

@Composable
internal fun PortfolioOutcomeCard(
    totalReports: Int,
    outcomes: PortfolioApplicationOutcomeSummary,
    onApplicationsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        OutcomeItem("Pending", outcomes.pendingCount, IpoWarning),
        OutcomeItem("Allotted", outcomes.allottedCount, IpoSuccess),
        OutcomeItem("Rejected", outcomes.rejectedCount, PortfolioRejectedColor),
        OutcomeItem("Unknown", outcomes.unknownCount, MaterialTheme.colorScheme.outline),
    ).filter { item -> item.count > 0 }
    val total = items.sumOf(OutcomeItem::count).coerceAtLeast(1)
    PortfolioPanel(modifier = modifier) {
        PortfolioPanelHeader(
            title = "Application outcomes",
            action = "Apps",
            onActionClick = onApplicationsClick,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Outcome summary", style = PortfolioHeadlineStyle)
                Text(
                    text = "$totalReports reports across active and migrated sources",
                    style = PortfolioBodyStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            OutcomeBadge()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(18.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            items.forEach { item ->
                Box(
                    modifier = Modifier
                        .weight(item.count.toFloat() / total)
                        .fillMaxHeight()
                        .background(item.color),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { item ->
                OutcomeCount(
                    count = item.count,
                    label = item.label,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun OutcomeBadge(
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(
            text = "All",
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = PortfolioPillStyle,
        )
    }
}

@Composable
private fun OutcomeCount(
    count: Int,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = 54.dp)
            .background(
                MaterialTheme.colorScheme.surfaceVariant,
                RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        Text(count.toString(), style = PortfolioHeadlineStyle)
        Text(
            text = label,
            style = PortfolioSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private data class OutcomeItem(
    val label: String,
    val count: Int,
    val color: Color,
)
