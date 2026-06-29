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
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

@Composable
internal fun PortfolioApplicationCard(
    application: PortfolioApplicationUiModel,
    onRetryDetail: () -> Unit,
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
                    Text(
                        text = "${application.accountLabel} • ${application.id.source.label}",
                        modifier = Modifier.padding(top = 2.dp),
                        style = PortfolioSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PortfolioApplicationBadge(outcome = application.outcome)
            }
            Column(modifier = Modifier.padding(top = 10.dp)) {
                when (application.detailState) {
                    PortfolioApplicationDetailState.Loaded -> {
                        PortfolioApplicationDetail(
                            "Applied units",
                            application.appliedUnits?.toString() ?: "—",
                        )
                        PortfolioApplicationDetail(
                            label = "Allotted units",
                            value = application.allottedUnits?.toString() ?: "—",
                        )
                        PortfolioApplicationDetail(
                            label = "Amount",
                            value = application.amount ?: "—",
                        )
                    }
                    PortfolioApplicationDetailState.NotRequested,
                    PortfolioApplicationDetailState.Loading -> {
                        PortfolioApplicationDetail("Applied units", "Loading…")
                        PortfolioApplicationDetail("Allotted units", "Loading…")
                        PortfolioApplicationDetail("Amount", "Loading…")
                    }
                    PortfolioApplicationDetailState.Failed -> {
                        Text(
                            text = "Application details are unavailable.",
                            style = PortfolioBodyStyle,
                            color = MaterialTheme.colorScheme.error,
                        )
                        TextButton(
                            onClick = onRetryDetail,
                            modifier = Modifier.align(Alignment.End),
                        ) {
                            Text("Retry")
                        }
                    }
                }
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
        PortfolioApplicationOutcome.Unknown -> Color(0xFF6E685F)
    }

private val PortfolioApplicationSourceUiModel.label: String
    get() = when (this) {
        PortfolioApplicationSourceUiModel.Current -> "Current report"
        PortfolioApplicationSourceUiModel.Migrated -> "Migrated report"
    }
