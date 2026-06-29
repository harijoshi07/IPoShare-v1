package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
internal fun PortfolioSectionTabs(
    selected: PortfolioHomeSection,
    modifier: Modifier = Modifier,
    includeOverview: Boolean = true,
    onOverviewClick: (() -> Unit)? = null,
    onHoldingsClick: (() -> Unit)? = null,
    onApplicationsClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        PortfolioHomeSection.entries
            .filter { includeOverview || it != PortfolioHomeSection.Overview }
            .forEach { section ->
            val selectedSection = section == selected
            val onClick = when (section) {
                PortfolioHomeSection.Overview -> onOverviewClick
                PortfolioHomeSection.Holdings -> onHoldingsClick
                PortfolioHomeSection.Applications -> onApplicationsClick
            }
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .clickable(enabled = onClick != null) { onClick?.invoke() },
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
