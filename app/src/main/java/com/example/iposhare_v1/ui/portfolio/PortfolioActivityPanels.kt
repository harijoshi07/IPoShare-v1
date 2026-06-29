package com.example.iposhare_v1.ui.portfolio

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

@Composable
internal fun PortfolioTimelineCard(
    applications: List<PortfolioApplicationUiModel>,
    modifier: Modifier = Modifier,
) {
    val railColor = MaterialTheme.colorScheme.outline
    PortfolioPanel(modifier = modifier) {
        PortfolioPanelHeader(title = "Application timeline", action = "Apps")
        Column(
            modifier = Modifier
                .padding(top = 10.dp)
                .drawBehind {
                    val railX = 6.dp.toPx()
                    drawLine(
                        color = railColor,
                        start = Offset(railX, 8.dp.toPx()),
                        end = Offset(
                            railX,
                            size.height - 8.dp.toPx(),
                        ),
                        strokeWidth = 2.dp.toPx(),
                    )
                },
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            applications.forEach { application ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(modifier = Modifier.width(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .background(application.outcome.color, CircleShape)
                                .border(3.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(application.companyName, style = PortfolioHeadlineStyle)
                        Text(
                            text = application.timelineDetail,
                            style = PortfolioBodyStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TimelineOutcomeBadge(outcome = application.outcome)
                }
            }
        }
    }
}

@Composable
private fun TimelineOutcomeBadge(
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
            text = outcome.label,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            style = PortfolioPillStyle,
        )
    }
}

@Composable
internal fun PortfolioActivityCard(
    days: List<PortfolioActivityDayUiModel>,
    events: List<PortfolioActivityEventUiModel>,
    applications: List<PortfolioApplicationUiModel>,
    rangeLabel: String,
    modifier: Modifier = Modifier,
) {
    PortfolioPanel(modifier = modifier) {
        PortfolioPanelHeader(title = "Recent activity", action = rangeLabel)
        Column(
            modifier = Modifier.padding(top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            days.chunked(11).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    week.forEach { day ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1f)
                                .background(day.intensity.color, RoundedCornerShape(3.dp)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PortfolioRecentApplicationRow(
    application: PortfolioApplicationUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(application.outcome.color, CircleShape),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(application.companyName, style = PortfolioHeadlineStyle)
            Text(
                text = application.statusDetail,
                style = PortfolioBodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        TimelineOutcomeBadge(outcome = application.outcome)
    }
}

@Composable
private fun PortfolioActivityEventRow(
    event: PortfolioActivityEventUiModel,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(event.kind.color, CircleShape),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(event.title, style = PortfolioHeadlineStyle)
            Text(
                text = "${event.detail} • ${event.accountLabel}",
                style = PortfolioBodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = event.occurredLabel,
            style = PortfolioSmallStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private val PortfolioApplicationUiModel.timelineDetail: String
    get() = when (outcome) {
        PortfolioApplicationOutcome.Pending -> "${appliedUnits ?: "—"} units • $statusDetail"
        PortfolioApplicationOutcome.Allotted ->
            "${appliedUnits ?: "—"} applied • ${allottedUnits ?: "—"} received"
        PortfolioApplicationOutcome.Rejected -> "Report detail has reason"
        PortfolioApplicationOutcome.Unknown -> statusDetail
    }

private val PortfolioApplicationOutcome.label: String
    get() = name

private val PortfolioApplicationOutcome.color: Color
    get() = when (this) {
        PortfolioApplicationOutcome.Pending -> IpoWarning
        PortfolioApplicationOutcome.Allotted -> IpoSuccess
        PortfolioApplicationOutcome.Rejected -> PortfolioRejectedColor
        PortfolioApplicationOutcome.Unknown -> Color(0xFF6E685F)
    }

private val PortfolioActivityIntensity.color: Color
    get() = when (this) {
        PortfolioActivityIntensity.None -> Color(0xFFE9E2D8)
        PortfolioActivityIntensity.Low -> Color(0xFFBFD9D4)
        PortfolioActivityIntensity.Medium -> Color(0xFF70AAA1)
        PortfolioActivityIntensity.High -> Color(0xFF006B5E)
    }

private val PortfolioActivityKind.color: Color
    get() = when (this) {
        PortfolioActivityKind.Transaction -> Color(0xFF2454A6)
        PortfolioActivityKind.Application -> Color(0xFF8A5F00)
    }
