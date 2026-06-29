package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun PortfolioHoldingsTable(
    holdings: List<PortfolioHoldingUiModel>,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column {
            PortfolioHoldingsHeader()
            holdings.forEachIndexed { index, holding ->
                if (index > 0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                }
                PortfolioHoldingRow(holding = holding)
            }
        }
    }
}

@Composable
private fun PortfolioHoldingsHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PortfolioHeaderCell("Script", 1.2f, TextAlign.Start)
        PortfolioHeaderCell("Balance", 0.65f)
        PortfolioHeaderCell("Prev close", 0.85f)
        PortfolioHeaderCell("Last trans", 0.85f)
        PortfolioHeaderCell("Last value", 1f)
    }
}

@Composable
private fun PortfolioHoldingRow(
    holding: PortfolioHoldingUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Column(modifier = Modifier.weight(1.2f)) {
            Text(
                text = holding.symbol,
                style = PortfolioPillStyle,
                maxLines = 1,
            )
            Text(
                text = holding.companyName,
                style = PortfolioSmallStyle.copy(fontSize = 9.sp, lineHeight = 11.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        PortfolioValueCell(holding.balanceUnits.toString(), 0.65f)
        PortfolioValueCell(holding.previousClosePrice, 0.85f)
        PortfolioValueCell(holding.lastTransactionPrice, 0.85f)
        PortfolioValueCell(holding.lastTransactionValue, 1f)
    }
}

@Composable
private fun RowScope.PortfolioHeaderCell(
    text: String,
    weight: Float,
    textAlign: TextAlign = TextAlign.End,
) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        style = PortfolioSmallStyle.copy(fontSize = 9.sp, lineHeight = 11.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
    )
}

@Composable
private fun RowScope.PortfolioValueCell(
    text: String,
    weight: Float,
) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        style = PortfolioSmallStyle.copy(fontSize = 9.sp, lineHeight = 11.sp),
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.End,
        maxLines = 1,
    )
}
