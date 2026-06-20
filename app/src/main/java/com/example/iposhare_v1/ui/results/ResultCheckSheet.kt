package com.example.iposhare_v1.ui.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.iposhare_v1.R

internal enum class ResultCheckSheetState {
    BoidInput,
    Checking,
    Allotted,
    NotAllotted,
    NotFound,
    ConfirmCdscFallback,
    SavedAccounts,
    BatchChecking,
    BatchSummary,
    BatchCaptcha,
}

@Composable
internal fun ResultCheckSheet(
    state: ResultCheckSheetState,
    result: ResultIssue,
    boid: String,
    captcha: String,
    saveLocally: Boolean,
    savedAccounts: List<SavedBoidAccount>,
    selectedAccountIds: Set<String>,
    batchRetryResolved: Boolean,
    allottedQuantity: Long?,
    fallbackReason: CdscFallbackReason?,
    onBoidChange: (String) -> Unit,
    onCaptchaChange: (String) -> Unit,
    onSaveLocallyChange: (Boolean) -> Unit,
    onSavedAccountToggle: (String) -> Unit,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    onCloseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 18.dp,
    ) {
        Column(modifier = Modifier.padding(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 22.dp)) {
            ResultSheetHandle()
            when (state) {
                ResultCheckSheetState.BoidInput -> BoidInputContent(
                    result = result,
                    boid = boid,
                    saveLocally = saveLocally,
                    onBoidChange = onBoidChange,
                    onSaveLocallyChange = onSaveLocallyChange,
                    onPrimaryClick = onPrimaryClick,
                    onSecondaryClick = onSecondaryClick,
                    onCloseClick = onCloseClick,
                )
                ResultCheckSheetState.Checking -> CheckingContent(
                    result = result,
                    boid = boid,
                    onCancelClick = onSecondaryClick,
                )
                ResultCheckSheetState.Allotted -> OutcomeContent(
                    outcome = ResultOutcome.Allotted,
                    result = result,
                    boid = boid,
                    allottedQuantity = allottedQuantity,
                    onPrimaryClick = onPrimaryClick,
                    onSecondaryClick = onSecondaryClick,
                )
                ResultCheckSheetState.NotAllotted -> OutcomeContent(
                    outcome = ResultOutcome.NotAllotted,
                    result = result,
                    boid = boid,
                    onPrimaryClick = onPrimaryClick,
                    onSecondaryClick = onSecondaryClick,
                )
                ResultCheckSheetState.NotFound -> OutcomeContent(
                    outcome = ResultOutcome.NotFound,
                    result = result,
                    boid = boid,
                    allottedQuantity = null,
                    onPrimaryClick = onPrimaryClick,
                    onSecondaryClick = onSecondaryClick,
                )
                ResultCheckSheetState.ConfirmCdscFallback -> CdscFallbackConfirmationContent(
                    result = result,
                    boid = boid,
                    reason = fallbackReason ?: CdscFallbackReason.TechnicalFailure,
                    onPrimaryClick = onPrimaryClick,
                    onSecondaryClick = onSecondaryClick,
                    onCloseClick = onCloseClick,
                )
                ResultCheckSheetState.SavedAccounts -> SavedAccountsContent(
                    result = result,
                    accounts = savedAccounts,
                    selectedAccountIds = selectedAccountIds,
                    onAccountToggle = onSavedAccountToggle,
                    onPrimaryClick = onPrimaryClick,
                    onSecondaryClick = onSecondaryClick,
                    onCloseClick = onCloseClick,
                )
                ResultCheckSheetState.BatchChecking -> BatchCheckingContent(
                    result = result,
                    accounts = savedAccounts.filter { it.id in selectedAccountIds },
                    onCancelClick = onSecondaryClick,
                )
                ResultCheckSheetState.BatchSummary -> BatchSummaryContent(
                    result = result,
                    accounts = savedAccounts.filter { it.id in selectedAccountIds },
                    retryResolved = batchRetryResolved,
                    onPrimaryClick = onPrimaryClick,
                    onSecondaryClick = onSecondaryClick,
                )
                ResultCheckSheetState.BatchCaptcha -> BatchCaptchaContent(
                    account = savedAccounts.lastOrNull { it.id in selectedAccountIds },
                    captcha = captcha,
                    onCaptchaChange = onCaptchaChange,
                    onPrimaryClick = onPrimaryClick,
                    onSecondaryClick = onSecondaryClick,
                    onCloseClick = onCloseClick,
                )
            }
        }
    }
}

@Composable
private fun BoidInputContent(
    result: ResultIssue,
    boid: String,
    saveLocally: Boolean,
    onBoidChange: (String) -> Unit,
    onSaveLocallyChange: (Boolean) -> Unit,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    onCloseClick: () -> Unit,
) {
    SheetHeader(title = "Check result", subtitle = result.company, onCloseClick = onCloseClick)
    ResultTextField(
        label = "BOID or demat number",
        value = boid,
        onValueChange = onBoidChange,
        modifier = Modifier.padding(top = 14.dp),
    )
    Text(
        text = "Use the BOID from the application you submitted for this issue.",
        modifier = Modifier.padding(start = 2.dp, top = 7.dp, end = 2.dp),
        style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    SaveLocallyRow(
        selected = saveLocally,
        onClick = { onSaveLocallyChange(!saveLocally) },
    )
    SheetActions(
        primaryText = "Check result",
        secondaryText = "Cancel",
        onPrimaryClick = onPrimaryClick,
        onSecondaryClick = onSecondaryClick,
        primaryEnabled = boid.length == 16,
    )
}

@Composable
private fun CheckingContent(
    result: ResultIssue,
    boid: String,
    onCancelClick: () -> Unit,
) {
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
        text = "Checking result",
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 13.dp),
        style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
    )
    Text(
        text = "Looking up ${result.company} for BOID ending ${boid.takeLast(4)}.",
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 18.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
    )
    TextButton(
        onClick = onCancelClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .defaultMinSize(minHeight = 46.dp),
        shape = CircleShape,
        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
    ) {
        Text("Cancel", style = ResultsPillStyle.copy(fontSize = 13.sp, lineHeight = 17.sp))
    }
}

@Composable
private fun CdscFallbackConfirmationContent(
    result: ResultIssue,
    boid: String,
    reason: CdscFallbackReason,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    onCloseClick: () -> Unit,
) {
    SheetHeader(
        title = "Use CDSC manual check?",
        subtitle = result.company,
        onCloseClick = onCloseClick,
    )
    ResultSourceRow(
        title = "Official CDSC fallback",
        body = when (reason) {
            CdscFallbackReason.UnsupportedProvider ->
                "Direct checking is not supported for this issue manager."
            CdscFallbackReason.TechnicalFailure ->
                "The issue manager result source could not complete this check."
        },
        warning = true,
    )
    Text(
        text = "CDSC requires a manual captcha. BOID ending ${boid.takeLast(4)} will be shown for copying.",
        modifier = Modifier.padding(top = 12.dp),
        style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 17.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    SheetActions(
        primaryText = "Continue to CDSC",
        secondaryText = "Cancel",
        onPrimaryClick = onPrimaryClick,
        onSecondaryClick = onSecondaryClick,
    )
}

@Composable
private fun SheetHeader(
    title: String,
    subtitle: String,
    onCloseClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ResultsCompanyStyle.copy(fontSize = 20.sp, lineHeight = 26.sp),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 3.dp),
                style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ResultSheetCloseButton(onClick = onCloseClick)
    }
}

@Composable
private fun ResultTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 58.dp),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFFDF8),
        border = BorderStroke(1.4.dp, MaterialTheme.colorScheme.primary),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(
                text = label,
                style = ResultsPillStyle.copy(fontSize = 10.sp, lineHeight = 13.sp),
                color = MaterialTheme.colorScheme.primary,
            )
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                singleLine = true,
                textStyle = ResultsBodyStyle.copy(
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
        }
    }
}

@Composable
private fun SaveLocallyRow(
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 14.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.78f)),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ResultToggle(selected = selected)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Save locally for next time",
                    style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Stored on this device for faster checks.",
                    modifier = Modifier.padding(top = 2.dp),
                    style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ResultToggle(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(width = 42.dp, height = 24.dp)
            .background(
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
            ),
        contentAlignment = if (selected) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 3.dp)
                .size(18.dp),
            shape = CircleShape,
            color = Color.White,
            content = {},
        )
    }
}

@Composable
internal fun CaptchaRow(
    captcha: String,
    onCaptchaChange: (String) -> Unit,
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
                text = "Security check",
                style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
                text = "Enter the characters shown by the result source.",
                modifier = Modifier.padding(top = 2.dp),
                style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(
                modifier = Modifier.padding(top = 9.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CaptchaCode(modifier = Modifier.weight(1f))
                CaptchaInput(
                    value = captcha,
                    onValueChange = onCaptchaChange,
                    modifier = Modifier.size(width = 88.dp, height = 40.dp),
                )
            }
        }
    }
}

@Composable
private fun CaptchaCode(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 40.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFFCABFAE)),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFFFF9ED), Color(0xFFEFE4D0)),
                    ),
                )
                .padding(vertical = 9.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "7KQ4",
                style = ResultsPillStyle.copy(fontSize = 15.sp, lineHeight = 19.sp),
                color = Color(0xFF4B4135),
            )
        }
    }
}

@Composable
private fun CaptchaInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFFFDF8),
        border = BorderStroke(1.4.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (value.isBlank()) {
                Text(
                    text = "Captcha",
                    style = ResultsPillStyle.copy(fontSize = 11.sp, lineHeight = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                textStyle = ResultsBodyStyle.copy(
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                ),
            )
        }
    }
}

@Composable
internal fun SheetActions(
    primaryText: String,
    secondaryText: String,
    onPrimaryClick: () -> Unit,
    onSecondaryClick: () -> Unit,
    primaryEnabled: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextButton(
            onClick = onPrimaryClick,
            enabled = primaryEnabled,
            modifier = Modifier
                .weight(1f)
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
            modifier = Modifier.defaultMinSize(minHeight = 46.dp),
            shape = CircleShape,
            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        ) {
            Text(secondaryText, style = ResultsPillStyle.copy(fontSize = 13.sp, lineHeight = 17.sp))
        }
    }
}

@Composable
internal fun ResultSheetHandle(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier.size(width = 34.dp, height = 4.dp),
            shape = CircleShape,
            color = Color(0xFFC9C2B7),
            content = {},
        )
    }
}

@Composable
internal fun ResultSheetCloseButton(onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .size(40.dp)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = Color(0xFFFFFDF8),
        contentColor = MaterialTheme.colorScheme.primary,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = "Close",
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
