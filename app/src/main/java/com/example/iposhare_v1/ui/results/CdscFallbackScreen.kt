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
import androidx.compose.ui.graphics.ImageBitmap

@Composable
internal fun CdscFallbackScreen(
    boid: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    onContinue: (boid: String, captcha: String) -> Unit = { _, _ -> },
) {
    var boidInput by remember(boid) { mutableStateOf(boid) }
    var captchaInput by remember { mutableStateOf("") }
    var captchaState by remember { mutableStateOf<CdscCaptchaUiState>(CdscCaptchaUiState.Loading) }
    var reloadRequest by remember { mutableStateOf(0) }

    BackHandler(onBack = onClose)
    Box(modifier = modifier.fillMaxSize()) {
        CdscCaptchaSession(
            reloadRequest = reloadRequest,
            onStateChange = { captchaState = it },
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
            onBoidChange = { value ->
                boidInput = value.filter(Char::isDigit).take(16)
            },
            onCaptchaChange = { captchaInput = it.take(MAX_CAPTCHA_LENGTH) },
            onReloadCaptcha = {
                captchaInput = ""
                reloadRequest += 1
            },
            onContinue = {
                onContinue(boidInput, captchaInput)
                onClose()
            },
            onClose = onClose,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
        )
    }
}

private const val MAX_CAPTCHA_LENGTH = 12
