package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
internal fun PortfolioHoldingsSummary(
    summary: PortfolioSummaryUiModel,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = "LAST TRANSACTION VALUE",
                style = PortfolioSmallStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = summary.lastTransactionValue,
                modifier = Modifier.padding(top = 3.dp),
                style = PortfolioMetricStyle,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                PortfolioValueFact(
                    label = "Previous close value",
                    value = summary.previousCloseValue,
                    modifier = Modifier.weight(1f),
                )
                PortfolioValueFact(
                    label = "Last transaction value",
                    value = summary.lastTransactionValue,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PortfolioValueFact(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = PortfolioSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = 2.dp),
            style = PortfolioPillStyle,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}
