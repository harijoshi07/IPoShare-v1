package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.82f),
        ),
        shadowElevation = 2.dp,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            PortfolioHoldingsHeader()
            holdings.forEach { holding ->
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.78f),
                )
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
            .padding(bottom = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        PortfolioHeaderCell("SCRIPT", 1.25f, TextAlign.Start)
        PortfolioHeaderCell("UNITS", 0.58f)
        PortfolioHeaderCell("LAST PRICE", 0.9f)
        PortfolioHeaderCell("LAST VALUE", 1f)
        PortfolioHeaderCell("CHANGE", 0.82f)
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
            .heightIn(min = 48.dp)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Column(modifier = Modifier.weight(1.25f)) {
            Text(
                text = holding.symbol,
                style = PortfolioPillStyle.copy(
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Black,
                ),
                maxLines = 1,
            )
            Text(
                text = holding.companyName,
                style = PortfolioSmallStyle.copy(fontSize = 9.sp, lineHeight = 12.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        PortfolioValueCell(holding.balanceUnits.toString(), 0.58f)
        PortfolioValueCell(holding.lastTransactionPrice, 0.9f)
        PortfolioValueCell(holding.lastTransactionValue, 1f)
        PortfolioValueCell(
            text = holding.valueChange,
            weight = 0.82f,
            color = holding.valueDirection.color,
        )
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
        style = PortfolioSmallStyle.copy(
            fontSize = 9.sp,
            lineHeight = 12.sp,
            fontWeight = FontWeight.Black,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
    )
}

@Composable
private fun RowScope.PortfolioValueCell(
    text: String,
    weight: Float,
    color: Color = MaterialTheme.colorScheme.onBackground,
) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        style = PortfolioBodyStyle.copy(
            fontSize = 11.sp,
            lineHeight = 15.sp,
            fontWeight = FontWeight.ExtraBold,
        ),
        color = color,
        textAlign = TextAlign.End,
        maxLines = 1,
    )
}
