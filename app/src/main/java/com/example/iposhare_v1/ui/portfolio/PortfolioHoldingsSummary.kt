package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.ui.theme.IpoSuccess

private val PortfolioValueDown = Color(0xFFB3261E)

@Composable
internal fun PortfolioHoldingsSummary(
    summary: PortfolioSummaryUiModel,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.82f),
        ),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "CURRENT VALUE",
                style = PortfolioSmallStyle.copy(fontWeight = FontWeight.Black),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = summary.lastTransactionValue,
                modifier = Modifier.padding(top = 5.dp),
                style = PortfolioMetricStyle.copy(
                    fontSize = 26.sp,
                    lineHeight = 32.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PortfolioValueFact(
                    label = "Previous value",
                    value = summary.previousCloseValue,
                    modifier = Modifier.weight(1f),
                )
                PortfolioValueFact(
                    label = "Value change",
                    value = summary.valueChange,
                    valueColor = summary.valueDirection.color,
                    modifier = Modifier.weight(1f),
                )
            }
            PortfolioMovementBar(
                summary = summary,
                modifier = Modifier.padding(top = 12.dp),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PortfolioMovementCount("Up", summary.upCount, Modifier.weight(1f))
                PortfolioMovementCount("Down", summary.downCount, Modifier.weight(1f))
                PortfolioMovementCount("Flat", summary.flatCount, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun PortfolioValueFact(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onBackground,
) {
    Column(
        modifier = modifier
            .heightIn(min = 48.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = PortfolioSmallStyle.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = 2.dp),
            style = PortfolioHeadlineStyle.copy(
                fontSize = 13.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = valueColor,
        )
    }
}

@Composable
private fun PortfolioMovementBar(
    summary: PortfolioSummaryUiModel,
    modifier: Modifier = Modifier,
) {
    val total = summary.upCount + summary.downCount + summary.flatCount
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(14.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        if (total > 0) {
            if (summary.upCount > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(summary.upCount.toFloat()),
                    color = IpoSuccess,
                ) {}
            }
            if (summary.downCount > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(summary.downCount.toFloat()),
                    color = PortfolioValueDown,
                ) {}
            }
            if (summary.flatCount > 0) {
                Surface(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(summary.flatCount.toFloat()),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ) {}
            }
        }
    }
}

@Composable
private fun PortfolioMovementCount(
    label: String,
    value: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .heightIn(min = 44.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(8.dp),
    ) {
        Text(
            text = label.uppercase(),
            style = PortfolioSmallStyle.copy(fontWeight = FontWeight.Black),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value.toString(),
            modifier = Modifier.padding(top = 2.dp),
            style = PortfolioHeadlineStyle.copy(
                fontSize = 13.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Black,
            ),
        )
    }
}

internal val PortfolioValueDirection.color: Color
    get() = when (this) {
        PortfolioValueDirection.Up -> IpoSuccess
        PortfolioValueDirection.Down -> PortfolioValueDown
        PortfolioValueDirection.Flat -> Color(0xFF6E685F)
    }
