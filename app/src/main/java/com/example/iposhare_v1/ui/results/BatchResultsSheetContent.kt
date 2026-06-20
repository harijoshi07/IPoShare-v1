package com.example.iposhare_v1.ui.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.R
import com.example.iposhare_v1.ui.theme.IpoSuccess
import com.example.iposhare_v1.ui.theme.IpoSuccessContainer
import com.example.iposhare_v1.ui.theme.IpoWarning
import com.example.iposhare_v1.ui.theme.IpoWarningContainer

@Composable
internal fun BatchCheckingContent(
    result: ResultIssue,
    state: BatchResultCheckUiState.Checking,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(42.dp),
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 4.dp,
            )
        }
        Text(
            text = "Checking ${state.currentIndex + 1} of ${state.totalCount}",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 13.dp),
            style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Looking up ${result.company} for ${state.totalCount} selected accounts.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        BatchProgress(
            progress = (state.currentIndex + 1f) / state.totalCount.coerceAtLeast(1),
        )
        ResultSourceRow(
            title = state.currentAccount.displayLabel,
            body = "${state.currentAccount.maskedBoid} • ${result.issueManagerSource}",
        )
        TextButton(
            onClick = onCancelClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 18.dp)
                .defaultMinSize(minHeight = 46.dp),
            shape = CircleShape,
        ) {
            Text("Cancel", style = ResultsPillStyle.copy(fontSize = 13.sp, lineHeight = 17.sp))
        }
    }
}

@Composable
private fun BatchProgress(
    progress: Float,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .background(MaterialTheme.colorScheme.outline, CircleShape),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress)
                .height(6.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
    }
}

@Composable
internal fun BatchSummaryContent(
    result: ResultIssue,
    state: BatchResultCheckUiState.Summary,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val unresolvedCount = state.results.count { result ->
        result.tone == BatchResultTone.Unresolved
    }
    val hasWarning = state.cancelled || unresolvedCount > 0
    Column(modifier = modifier) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(15.dp),
            color = if (hasWarning) IpoWarningContainer else IpoSuccessContainer,
            contentColor = if (hasWarning) IpoWarning else IpoSuccess,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(
                        if (hasWarning) R.drawable.ic_warning else R.drawable.ic_check,
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Text(
            text = if (state.cancelled) {
                "Batch check cancelled"
            } else {
                "${state.results.size} accounts checked"
            },
            modifier = Modifier.padding(top = 10.dp),
            style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = if (state.cancelled) {
                "${state.results.size} completed results were preserved."
            } else {
                "${result.company} results from ${result.issueManagerSource}."
            },
            modifier = Modifier.padding(top = 4.dp),
            style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            modifier = Modifier.padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.results.forEach { batchResult ->
                BatchSummaryRow(result = batchResult)
            }
        }
        FullSheetActions(
            primaryText = "Done",
            secondaryText = if (unresolvedCount > 0) {
                "Check unresolved on CDSC"
            } else {
                "Check saved accounts"
            },
            onPrimaryClick = onPrimaryClick,
            onSecondaryClick = onSecondaryClick,
        )
    }
}

@Composable
private fun BatchSummaryRow(
    result: BatchResult,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.78f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.account.displayLabel,
                    style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${result.account.maskedBoid} • ${result.detail}",
                    modifier = Modifier.padding(top = 2.dp),
                    style = ResultsBodyStyle.copy(fontSize = 11.sp, lineHeight = 15.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                shape = CircleShape,
                color = result.tone.containerColor,
                contentColor = result.tone.contentColor,
            ) {
                Text(
                    text = result.label,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                    style = ResultsPillStyle.copy(fontSize = 10.sp, lineHeight = 13.sp),
                )
            }
        }
    }
}

private val BatchResultTone.containerColor: Color
    @Composable get() = when (this) {
        BatchResultTone.Allotted -> IpoSuccessContainer
        BatchResultTone.NotAllotted -> MaterialTheme.colorScheme.surface
        BatchResultTone.NotFound,
        BatchResultTone.Unresolved -> IpoWarningContainer
    }

private val BatchResultTone.contentColor: Color
    @Composable get() = when (this) {
        BatchResultTone.Allotted -> IpoSuccess
        BatchResultTone.NotAllotted -> Color(0xFF5F5B53)
        BatchResultTone.NotFound,
        BatchResultTone.Unresolved -> IpoWarning
    }
