package com.example.iposhare_v1.ui.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.R
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoSuccessContainer
import com.example.iposhare_v1.ui.theme.IpoWarning
import com.example.iposhare_v1.ui.theme.IpoWarningContainer

internal enum class ResultOutcome {
    Allotted,
    NotAllotted,
    SourceUnavailable,
}

@Composable
internal fun OutcomeContent(
    outcome: ResultOutcome,
    result: ResultIssue,
    boid: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
) {
    OutcomeIcon(outcome = outcome)
    Text(
        text = outcome.title,
        modifier = Modifier.padding(top = 10.dp),
        style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
        color = MaterialTheme.colorScheme.onBackground,
    )
    Text(
        text = outcome.subtitle(result),
        modifier = Modifier.padding(top = 4.dp),
        style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 18.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (outcome == ResultOutcome.Allotted) {
        MetricGrid()
    }
    ResultInfoRow(
        title = outcome.infoTitle(result = result, boid = boid),
        body = outcome.infoBody,
    )
    FullSheetActions(
        primaryText = outcome.primaryText,
        secondaryText = outcome.secondaryText,
        onPrimaryClick = onPrimaryClick,
        onSecondaryClick = onSecondaryClick,
    )
}

@Composable
private fun OutcomeIcon(outcome: ResultOutcome) {
    Surface(
        modifier = Modifier.size(48.dp),
        shape = RoundedCornerShape(15.dp),
        color = outcome.iconBackground,
        contentColor = outcome.iconTint,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(outcome.iconRes),
                contentDescription = null,
                modifier = Modifier.size(26.dp),
            )
        }
    }
}

@Composable
private fun MetricGrid() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
    ) {
        ResultMetric(label = "Quantity", value = "10 units", modifier = Modifier.weight(1f))
        ResultMetric(label = "Price", value = "Rs. 100", modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ResultMetric(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 60.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.78f)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = ResultsPillStyle.copy(fontSize = 10.sp, lineHeight = 13.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                modifier = Modifier.padding(top = 4.dp),
                style = ResultsBodyStyle.copy(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}

@Composable
private fun ResultInfoRow(
    title: String,
    body: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.78f)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = body,
                modifier = Modifier.padding(top = 2.dp),
                style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
internal fun FullSheetActions(
    primaryText: String,
    secondaryText: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        TextButton(
            onClick = onPrimaryClick,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 46.dp),
            shape = CircleShape,
            colors = ButtonDefaults.textButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            Text(primaryText, style = ResultsPillStyle.copy(fontSize = 13.sp, lineHeight = 17.sp))
        }
        TextButton(
            onClick = onSecondaryClick,
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 46.dp),
            shape = CircleShape,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        ) {
            Text(secondaryText, style = ResultsPillStyle.copy(fontSize = 13.sp, lineHeight = 17.sp))
        }
    }
}

private val ResultOutcome.title: String
    get() = when (this) {
        ResultOutcome.Allotted -> "Allotted"
        ResultOutcome.NotAllotted -> "Not allotted"
        ResultOutcome.SourceUnavailable -> "Result source unavailable"
    }

private val ResultOutcome.primaryText: String
    get() = when (this) {
        ResultOutcome.Allotted,
        ResultOutcome.NotAllotted -> "Done"
        ResultOutcome.SourceUnavailable -> "Retry"
    }

private val ResultOutcome.secondaryText: String
    get() = when (this) {
        ResultOutcome.Allotted,
        ResultOutcome.NotAllotted -> "Check another BOID"
        ResultOutcome.SourceUnavailable -> "Notify me"
    }

private val ResultOutcome.infoBody: String
    get() = when (this) {
        ResultOutcome.Allotted -> "Checked from issue manager result source."
        ResultOutcome.NotAllotted -> "Application record was found, but no units were allotted."
        ResultOutcome.SourceUnavailable -> "Try again, or get notified when checking works."
    }

private val ResultOutcome.iconRes: Int
    get() = when (this) {
        ResultOutcome.Allotted -> R.drawable.ic_check
        ResultOutcome.NotAllotted -> R.drawable.ic_minus
        ResultOutcome.SourceUnavailable -> R.drawable.ic_warning
    }

private val ResultOutcome.iconBackground: Color
    @Composable get() = when (this) {
        ResultOutcome.Allotted -> IpoSuccessContainer
        ResultOutcome.NotAllotted -> MaterialTheme.colorScheme.surfaceVariant
        ResultOutcome.SourceUnavailable -> IpoWarningContainer
    }

private val ResultOutcome.iconTint: Color
    @Composable get() = when (this) {
        ResultOutcome.Allotted -> IpoSuccess
        ResultOutcome.NotAllotted -> Color(0xFF5F5B53)
        ResultOutcome.SourceUnavailable -> IpoWarning
    }

private fun ResultOutcome.subtitle(result: ResultIssue): String = when (this) {
    ResultOutcome.Allotted -> "Your application was selected for ${result.company}."
    ResultOutcome.NotAllotted -> "No allotment was found for this BOID in ${result.company}."
    ResultOutcome.SourceUnavailable ->
        "The issue manager result service is not responding right now. Your BOID was not changed."
}

private fun ResultOutcome.infoTitle(result: ResultIssue, boid: String): String = when (this) {
    ResultOutcome.Allotted,
    ResultOutcome.NotAllotted -> "BOID ending ${boid.takeLast(4)}"
    ResultOutcome.SourceUnavailable -> result.company
}
