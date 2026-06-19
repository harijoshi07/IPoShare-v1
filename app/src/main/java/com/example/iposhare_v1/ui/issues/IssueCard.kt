package com.example.iposhare_v1.ui.issues

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

private val Neutral = Color(0xFF5F5B53)

@Composable
internal fun IssueCard(
    issue: IssueCardModel,
    modifier: Modifier = Modifier,
) {
    val accent = issue.accentColor()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.82f)),
        shadowElevation = 8.dp,
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accent),
            )
            Column(
                modifier = Modifier.padding(start = 10.dp, top = 14.dp, end = 14.dp, bottom = 14.dp),
            ) {
                IssueStatusRow(issue)
                IssueFacts(issue.facts)
                IssueAction(issue)
            }
        }
    }
}

@Composable
private fun IssueStatusRow(issue: IssueCardModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = issue.company,
                style = IssuesCompanyStyle,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = issue.meta,
                modifier = Modifier.padding(top = 4.dp),
                style = IssuesBodyStyle,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StatusPill(issue)
    }
}

@Composable
private fun StatusPill(issue: IssueCardModel) {
    Surface(
        modifier = Modifier.defaultMinSize(minHeight = 24.dp),
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = issue.statusColor(),
        border = BorderStroke(1.dp, issue.statusColor()),
    ) {
        Text(
            text = issue.status,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = IssuesPillStyle,
        )
    }
}

@Composable
private fun IssueFacts(facts: List<IssueFact>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        facts.chunked(2).forEach { rowFacts ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowFacts.forEach { fact ->
                    FactBox(fact = fact, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun FactBox(
    fact: IssueFact,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(fact.label.uppercase(), style = IssuesSmallStyle, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = fact.value,
                modifier = Modifier.padding(top = 1.dp),
                style = IssuesBodyStyle.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun IssueAction(issue: IssueCardModel) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 176.dp)
                .fillMaxWidth()
                .defaultMinSize(minHeight = 44.dp)
                .clickable(onClick = {}),
            shape = CircleShape,
            color = if (issue.tone == IssueTone.Upcoming) Color(0xFFFFFDF8) else MaterialTheme.colorScheme.primary,
            contentColor = if (issue.tone == IssueTone.Upcoming) MaterialTheme.colorScheme.primary else Color.White,
            border = if (issue.tone == IssueTone.Upcoming) {
                BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            } else {
                null
            },
            shadowElevation = if (issue.tone == IssueTone.Upcoming) 0.dp else 8.dp,
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = issue.action,
                    style = IssuesBodyStyle.copy(fontWeight = FontWeight.ExtraBold, lineHeight = 18.sp),
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

private fun IssueCardModel.accentColor(): Color = when (tone) {
    IssueTone.Open -> IpoSuccess
    IssueTone.Closing -> IpoWarning
    IssueTone.Upcoming -> IpoWarning
}

private fun IssueCardModel.statusColor(): Color = when (tone) {
    IssueTone.Open -> IpoSuccess
    IssueTone.Closing -> IpoWarning
    IssueTone.Upcoming -> Neutral
}
