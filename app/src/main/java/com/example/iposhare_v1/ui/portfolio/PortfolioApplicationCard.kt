package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

@Composable
internal fun PortfolioApplicationCard(
    application: PortfolioApplicationUiModel,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = application.companyName,
                        style = PortfolioHeadlineStyle.copy(fontWeight = FontWeight.ExtraBold),
                    )
                    Text(
                        text = "${application.symbol} • ${application.audience}",
                        modifier = Modifier.padding(top = 3.dp),
                        style = PortfolioBodyStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                PortfolioApplicationBadge(outcome = application.outcome)
            }
            Column(
                modifier = Modifier.padding(top = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                when (application.detailState) {
                    PortfolioApplicationDetailState.Loaded -> {
                        PortfolioApplicationDetail(
                            "Applied units",
                            application.appliedUnits?.toString() ?: "-",
                        )
                        PortfolioApplicationDetail(
                            label = "Allotted units",
                            value = application.allottedUnits?.toString() ?: "-",
                        )
                    }
                    PortfolioApplicationDetailState.Queued -> {
                        PortfolioApplicationDetail("Applied units", "Queued…")
                        PortfolioApplicationDetail("Allotted units", "Queued…")
                    }
                    PortfolioApplicationDetailState.Loading -> {
                        PortfolioApplicationDetail("Applied units", "Loading…")
                        PortfolioApplicationDetail("Allotted units", "Loading…")
                    }
                    PortfolioApplicationDetailState.Retrying -> {
                        PortfolioApplicationDetail("Applied units", "Retrying…")
                        PortfolioApplicationDetail("Allotted units", "Retrying…")
                    }
                    PortfolioApplicationDetailState.Unavailable -> {
                        Text(
                            text = "Application details are unavailable.",
                            style = PortfolioBodyStyle,
                            color = MaterialTheme.colorScheme.error,
                        )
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
            .heightIn(min = 44.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(12.dp),
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = PortfolioPillStyle.copy(fontWeight = FontWeight.ExtraBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = PortfolioHeadlineStyle.copy(
                fontSize = 13.sp,
                lineHeight = 17.sp,
                fontWeight = FontWeight.Black,
            ),
        )
    }
}

@Composable
private fun PortfolioApplicationBadge(
    outcome: PortfolioApplicationOutcome,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = outcome.color,
        border = BorderStroke(1.dp, outcome.color),
    ) {
        Text(
            text = outcome.name,
            modifier = Modifier
                .heightIn(min = 24.dp)
                .padding(horizontal = 9.dp, vertical = 4.dp),
            style = PortfolioPillStyle.copy(fontWeight = FontWeight.Black),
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
