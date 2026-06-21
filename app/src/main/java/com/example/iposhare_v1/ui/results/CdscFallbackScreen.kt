package com.example.iposhare_v1.ui.results

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
internal fun CdscFallbackScreen(
    state: CdscFlowUiState.Active,
    onResult: (CdscResultOutcome) -> Unit,
    onNextAccount: () -> Unit,
    onDone: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var captchaInput by remember { mutableStateOf("") }
    var captchaState by remember { mutableStateOf<CdscCaptchaUiState>(CdscCaptchaUiState.Loading) }
    var reloadRequest by remember { mutableStateOf(0) }
    var submission by remember { mutableStateOf<CdscSubmission?>(null) }
    var submitState by remember { mutableStateOf<CdscSubmitUiState>(CdscSubmitUiState.Idle) }

    BackHandler(onBack = onClose)
    Box(modifier = modifier.fillMaxSize()) {
        if (state.outcome == null) {
            CdscCaptchaSession(
                request = state.request,
                reloadRequest = reloadRequest,
                submission = submission,
                onStateChange = { captchaState = it },
                onSubmitStateChange = { submitState = it },
                onCaptchaMismatch = {
                    captchaInput = ""
                    submitState = CdscSubmitUiState.Error(
                        CdscTransportIssue.CaptchaMismatch,
                    )
                    submission = null
                    reloadRequest += 1
                },
                onResult = onResult,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x571F1C18))
                .clickable(onClick = onClose),
        )
        CdscFallbackSheet(
            account = state.currentAccount,
            accountIndex = state.currentIndex,
            accountCount = state.queue.size,
            captcha = captchaInput,
            captchaState = captchaState,
            submitState = submitState,
            outcome = state.outcome,
            onCaptchaChange = { input ->
                captchaInput = input.filter(Char::isDigit).take(MAX_CAPTCHA_LENGTH)
            },
            onReloadCaptcha = {
                captchaInput = ""
                submitState = CdscSubmitUiState.Idle
                reloadRequest += 1
            },
            onContinue = {
                submission = CdscSubmission(
                    boid = state.currentAccount.boid,
                    captcha = captchaInput,
                    nonce = (submission?.nonce ?: 0) + 1,
                )
            },
            onNextAccount = onNextAccount,
            onDone = onDone,
            onClose = onClose,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        )
    }
}

private const val MAX_CAPTCHA_LENGTH = 12
