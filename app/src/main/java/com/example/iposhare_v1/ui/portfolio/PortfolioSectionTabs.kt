package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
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
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Row(
            modifier = Modifier.padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
                        .heightIn(min = 32.dp)
                        .clickable(enabled = onClick != null) { onClick?.invoke() },
                    shape = CircleShape,
                    color = if (selectedSection) {
                        MaterialTheme.colorScheme.surface
                    } else {
                        Color.Transparent
                    },
                    contentColor = if (selectedSection) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    shadowElevation = if (selectedSection) 2.dp else 0.dp,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = section.label,
                            style = PortfolioPillStyle.copy(fontWeight = FontWeight.Black),
                        )
                    }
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
