package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.theme.IpoSharev1Theme
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

@Composable
fun PortfolioApplicationsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onHoldingsClick: (() -> Unit)? = null,
) {
    val uiState = portfolioSampleState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        PortfolioNestedTopBar(
            title = "Applications",
            subtitle = "All accounts",
            onBack = onBack,
            onFilterClick = null,
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                PortfolioSectionTabs(
                    selected = PortfolioHomeSection.Applications,
                    includeOverview = false,
                    onHoldingsClick = onHoldingsClick,
                )
            }
            items(
                items = uiState.applications,
                key = { application ->
                    "${application.accountId}:${application.symbol}:${application.audience}"
                },
            ) { application ->
                PortfolioApplicationCard(application = application)
            }
        }
    }
}

@Composable
private fun PortfolioApplicationCard(
    application: PortfolioApplicationUiModel,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(application.companyName, style = PortfolioHeadlineStyle)
                    Text(
                        text = "${application.symbol} • ${application.audience}",
                        modifier = Modifier.padding(top = 2.dp),
                        style = PortfolioBodyStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PortfolioApplicationBadge(outcome = application.outcome)
            }
            Column(modifier = Modifier.padding(top = 10.dp)) {
                PortfolioApplicationDetail("Applied units", application.appliedUnits.toString())
                PortfolioApplicationDetail(
                    label = "Allotted units",
                    value = application.allottedUnits?.toString() ?: "—",
                )
                PortfolioApplicationDetail("Status", application.statusDetail)
            }
        }
    }
}

@Composable
private fun PortfolioApplicationDetail(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = PortfolioBodyStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(value, style = PortfolioPillStyle)
    }
}

@Composable
private fun PortfolioApplicationBadge(
    outcome: PortfolioApplicationOutcome,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = outcome.color.copy(alpha = 0.12f),
        contentColor = outcome.color,
    ) {
        Text(
            text = outcome.name,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = PortfolioPillStyle,
        )
    }
}

private val PortfolioApplicationOutcome.color: Color
    get() = when (this) {
        PortfolioApplicationOutcome.Pending -> IpoWarning
        PortfolioApplicationOutcome.Allotted -> IpoSuccess
        PortfolioApplicationOutcome.Rejected -> PortfolioRejectedColor
    }

@Preview(showBackground = true)
@Composable
private fun PortfolioApplicationsPreview() {
    IpoSharev1Theme {
        PortfolioApplicationsScreen(onBack = {})
    }
}
