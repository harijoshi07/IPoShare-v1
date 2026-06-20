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
    accounts: List<SavedBoidAccount>,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentIndex = if (accounts.size > 1) 1 else 0
    val currentAccount = accounts.getOrNull(currentIndex)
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
            text = "Checking ${currentIndex + 1} of ${accounts.size}",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 13.dp),
            style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = "Looking up ${result.company} for ${accounts.size} selected accounts.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        BatchProgress(progress = (currentIndex + 1f) / accounts.size.coerceAtLeast(1))
        ResultSourceRow(
            title = "Issue manager • No captcha",
            body = "Current account: BOID ending ${currentAccount?.ending.orEmpty()}",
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
    accounts: List<SavedBoidAccount>,
    retryResolved: Boolean,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val results = batchResults(accounts = accounts, retryResolved = retryResolved)
    Column(modifier = modifier) {
        Surface(
            modifier = Modifier.size(48.dp),
            shape = RoundedCornerShape(15.dp),
            color = IpoSuccessContainer,
            contentColor = IpoSuccess,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        Text(
            text = "${accounts.size} accounts checked",
            modifier = Modifier.padding(top = 10.dp),
            style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = "${result.company} results from issue manager.",
            modifier = Modifier.padding(top = 4.dp),
            style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 18.sp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Column(
            modifier = Modifier.padding(top = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            results.forEach { batchResult ->
                BatchSummaryRow(result = batchResult)
            }
        }
        FullSheetActions(
            primaryText = "Done",
            secondaryText = if (results.any { it.tone == BatchResultTone.CouldNotCheck }) {
                "Retry failed"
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
                    text = "BOID ending ${result.account.ending}",
                    style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = result.detail,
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

@Composable
internal fun BatchCaptchaContent(
    account: SavedBoidAccount?,
    captcha: String,
    onCaptchaChange: (String) -> Unit,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CDSC needs captcha",
                    style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Captcha required for BOID ending ${account?.ending.orEmpty()}",
                    modifier = Modifier.padding(top = 3.dp),
                    style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            ResultSheetCloseButton(onClick = onCloseClick)
        }
        ResultSourceRow(
            title = "CDSC fallback",
            body = "Saved-account batch checks are smooth only through issue manager.",
            warning = true,
        )
        CaptchaRow(captcha = captcha, onCaptchaChange = onCaptchaChange)
        SheetActions(
            primaryText = "Continue",
            secondaryText = "Cancel",
            onPrimaryClick = onPrimaryClick,
            onSecondaryClick = onSecondaryClick,
        )
    }
}

private fun batchResults(
    accounts: List<SavedBoidAccount>,
    retryResolved: Boolean,
): List<BatchResult> = accounts.mapIndexed { index, account ->
    when {
        index == 0 -> BatchResult(
            account = account,
            detail = "10 units allotted",
            label = "Allotted",
            tone = BatchResultTone.Allotted,
        )
        index == accounts.lastIndex && !retryResolved -> BatchResult(
            account = account,
            detail = "Result source timed out",
            label = "Could not check",
            tone = BatchResultTone.CouldNotCheck,
        )
        else -> BatchResult(
            account = account,
            detail = "Application found, no units allotted",
            label = "Not allotted",
            tone = BatchResultTone.NotAllotted,
        )
    }
}

private val BatchResultTone.containerColor: Color
    @Composable get() = when (this) {
        BatchResultTone.Allotted -> IpoSuccessContainer
        BatchResultTone.NotAllotted -> MaterialTheme.colorScheme.surface
        BatchResultTone.CouldNotCheck -> IpoWarningContainer
    }

private val BatchResultTone.contentColor: Color
    @Composable get() = when (this) {
        BatchResultTone.Allotted -> IpoSuccess
        BatchResultTone.NotAllotted -> Color(0xFF5F5B53)
        BatchResultTone.CouldNotCheck -> IpoWarning
    }
