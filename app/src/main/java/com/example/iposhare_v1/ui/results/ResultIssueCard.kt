package com.example.iposhare_v1.ui.results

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoWarning

private val Neutral = Color(0xFF5F5B53)

@Composable
internal fun ResultIssueCard(
    result: ResultIssue,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 78.dp),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.82f)),
        shadowElevation = 7.dp,
    ) {
        Row(
            modifier = Modifier.height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(result.accentColor()),
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 10.dp, top = 12.dp, end = 10.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = result.company,
                            modifier = Modifier.weight(1f),
                            style = ResultsCompanyStyle,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        StatusPill(result)
                    }
                    Text(
                        text = result.meta,
                        modifier = Modifier.padding(top = 3.dp),
                        style = ResultsBodyStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                ResultAction(result = result, onClick = onActionClick)
            }
        }
    }
}

@Composable
private fun StatusPill(result: ResultIssue) {
    Surface(
        modifier = Modifier.defaultMinSize(minHeight = 24.dp),
        shape = CircleShape,
        color = Color.Transparent,
        contentColor = result.statusColor(),
        border = BorderStroke(1.dp, result.statusColor()),
    ) {
        Text(
            text = result.status,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            style = ResultsPillStyle,
        )
    }
}

@Composable
private fun ResultAction(
    result: ResultIssue,
    onClick: () -> Unit,
) {
    val canCheckResult = result.tone == ResultTone.Published
    Surface(
        modifier = Modifier
            .size(40.dp)
            .clickable(enabled = canCheckResult, onClick = onClick),
        shape = CircleShape,
        color = if (canCheckResult) MaterialTheme.colorScheme.primary else Color(0xFFFFFDF8),
        contentColor = if (canCheckResult) Color.White else MaterialTheme.colorScheme.primary,
        border = if (canCheckResult) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(result.actionIconRes),
                contentDescription = result.actionDescription,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private fun ResultIssue.accentColor(): Color = when (tone) {
    ResultTone.Published -> IpoSuccess
    ResultTone.Soon -> IpoWarning
    ResultTone.Pending,
    ResultTone.Unknown -> Color(0xFF8D867D)
}

private fun ResultIssue.statusColor(): Color = when (tone) {
    ResultTone.Published -> IpoSuccess
    ResultTone.Soon -> IpoWarning
    ResultTone.Pending,
    ResultTone.Unknown -> Neutral
}
