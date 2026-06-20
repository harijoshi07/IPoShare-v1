package com.example.iposhare_v1.ui.results

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun CdscFallbackSheet(
    boid: String,
    captcha: String,
    captchaState: CdscCaptchaUiState,
    submitState: CdscSubmitUiState,
    onBoidChange: (String) -> Unit,
    onCaptchaChange: (String) -> Unit,
    onReloadCaptcha: () -> Unit,
    onContinue: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 18.dp,
    ) {
        Column(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(start = 18.dp, top = 12.dp, end = 18.dp, bottom = 14.dp),
        ) {
            ResultSheetHandle()
            CdscSheetHeader(boidEnding = boid.takeLast(4), onClose = onClose)
            ResultSourceRow(
                title = "CDSC fallback",
                body = "Captcha is required for this result check.",
                warning = true,
            )
            CdscTextField(
                label = "BOID or demat number",
                value = boid,
                onValueChange = onBoidChange,
                keyboardType = KeyboardType.Number,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 14.dp),
            )
            Text(
                text = "Security check for current account",
                modifier = Modifier.padding(top = 14.dp),
                style = ResultsBodyStyle.copy(fontSize = 13.sp, lineHeight = 17.sp),
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CdscTextField(
                    label = "Captcha",
                    value = captcha,
                    onValueChange = onCaptchaChange,
                    keyboardType = KeyboardType.Text,
                    modifier = Modifier.weight(1f),
                )
                CaptchaImageBox(
                    state = captchaState,
                    modifier = Modifier.size(width = 132.dp, height = 58.dp),
                )
            }
            TextButton(
                onClick = onReloadCaptcha,
                enabled = captchaState !is CdscCaptchaUiState.Loading,
                modifier = Modifier.align(Alignment.End),
            ) {
                Text(
                    text = if (captchaState is CdscCaptchaUiState.Error) {
                        "Retry captcha"
                    } else {
                        "Reload captcha"
                    },
                    style = ResultsPillStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                )
            }
            SheetActions(
                primaryText = if (submitState is CdscSubmitUiState.Submitting) {
                    "Checking…"
                } else {
                    "Continue"
                },
                secondaryText = "Cancel",
                onPrimaryClick = onContinue,
                onSecondaryClick = onClose,
                primaryEnabled = boid.length == 16 &&
                    captcha.isNotBlank() &&
                    captchaState is CdscCaptchaUiState.Ready &&
                    submitState !is CdscSubmitUiState.Submitting,
            )
            if (submitState is CdscSubmitUiState.Error) {
                Text(
                    text = submitState.message,
                    modifier = Modifier.padding(top = 8.dp),
                    style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
private fun CdscSheetHeader(
    boidEnding: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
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
                text = "Captcha required for BOID ending $boidEnding",
                modifier = Modifier.padding(top = 3.dp),
                style = ResultsBodyStyle.copy(fontSize = 12.sp, lineHeight = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        ResultSheetCloseButton(onClick = onClose)
    }
}

@Composable
private fun CdscTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.defaultMinSize(minHeight = 58.dp),
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFFFDF8),
        border = BorderStroke(1.4.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)) {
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
                keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
                singleLine = true,
                textStyle = ResultsBodyStyle.copy(
                    fontSize = 15.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
        }
    }
}

@Composable
private fun CaptchaImageBox(
    state: CdscCaptchaUiState,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFFF9ED),
        border = BorderStroke(1.dp, Color(0xFFCABFAE)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            when (state) {
                CdscCaptchaUiState.Loading -> CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                )
                is CdscCaptchaUiState.Ready -> Image(
                    bitmap = state.image,
                    contentDescription = "Captcha",
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3.75f),
                    contentScale = ContentScale.Fit,
                )
                CdscCaptchaUiState.Error -> Text(
                    text = "Could not load",
                    style = ResultsPillStyle.copy(fontSize = 10.sp, lineHeight = 14.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
