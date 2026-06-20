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
    request: CdscFallbackRequest,
    onResult: (CdscResultOutcome, String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var boidInput by remember(request.boid) { mutableStateOf(request.boid) }
    var captchaInput by remember { mutableStateOf("") }
    var captchaState by remember { mutableStateOf<CdscCaptchaUiState>(CdscCaptchaUiState.Loading) }
    var reloadRequest by remember { mutableStateOf(0) }
    var submission by remember { mutableStateOf<CdscSubmission?>(null) }
    var submitState by remember { mutableStateOf<CdscSubmitUiState>(CdscSubmitUiState.Idle) }

    BackHandler(onBack = onClose)
    Box(modifier = modifier.fillMaxSize()) {
        CdscCaptchaSession(
            request = request,
            reloadRequest = reloadRequest,
            submission = submission,
            onStateChange = { captchaState = it },
            onSubmitStateChange = { submitState = it },
            onResult = { outcome -> onResult(outcome, submission?.boid ?: boidInput) },
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x571F1C18))
                .clickable(onClick = onClose),
        )
        CdscFallbackSheet(
            boid = boidInput,
            captcha = captchaInput,
            captchaState = captchaState,
            submitState = submitState,
            onBoidChange = { value ->
                boidInput = value.filter(Char::isDigit).take(16)
            },
            onCaptchaChange = { captchaInput = it.take(MAX_CAPTCHA_LENGTH) },
            onReloadCaptcha = {
                captchaInput = ""
                submitState = CdscSubmitUiState.Idle
                reloadRequest += 1
            },
            onContinue = {
                submission = CdscSubmission(
                    boid = boidInput,
                    captcha = captchaInput,
                    nonce = (submission?.nonce ?: 0) + 1,
                )
            },
            onClose = onClose,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        )
    }
}

private const val MAX_CAPTCHA_LENGTH = 12
