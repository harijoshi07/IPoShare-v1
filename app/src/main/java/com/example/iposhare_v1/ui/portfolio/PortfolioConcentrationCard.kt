package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

private val ChartColors = listOf(
    Color(0xFF006B5E),
    Color(0xFF8A5F00),
    Color(0xFF2454A6),
    Color(0xFFE7DED2),
)

@Composable
internal fun PortfolioConcentrationCard(
    items: List<PortfolioConcentrationUiModel>,
    topHoldingsBasisPoints: Int,
    onHoldingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    PortfolioPanel(modifier = modifier) {
        PortfolioPanelHeader(
            title = "Value concentration",
            action = "Holdings",
            onActionClick = onHoldingsClick,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ConcentrationChart(
                items = items,
                topHoldingsBasisPoints = topHoldingsBasisPoints,
                modifier = Modifier
                    .weight(0.8f)
                    .aspectRatio(1f),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items.forEachIndexed { index, item ->
                    LegendRow(
                        color = ChartColors[index % ChartColors.size],
                        label = item.symbol,
                        value = formatBasisPoints(item.shareBasisPoints),
                    )
                }
            }
        }
    }
}

@Composable
private fun ConcentrationChart(
    items: List<PortfolioConcentrationUiModel>,
    topHoldingsBasisPoints: Int,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokeWidth = 18.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(
                (size.width - diameter) / 2f,
                (size.height - diameter) / 2f,
            )
            var startAngle = -90f
            items.forEachIndexed { index, item ->
                val sweep = item.shareBasisPoints / 10_000f * 360f
                drawArc(
                    color = ChartColors[index % ChartColors.size],
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = Size(diameter, diameter),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                )
                startAngle += sweep
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(formatBasisPoints(topHoldingsBasisPoints), style = PortfolioHeadlineStyle)
            Text(
                text = "top 5",
                style = PortfolioSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun LegendRow(
    color: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape),
        )
        Text(label, modifier = Modifier.weight(1f), style = PortfolioBodyStyle)
        Text(value, style = PortfolioPillStyle)
    }
}

private fun formatBasisPoints(value: Int): String =
    "${value / 100}.${(value % 100).toString().padStart(2, '0')}%"
