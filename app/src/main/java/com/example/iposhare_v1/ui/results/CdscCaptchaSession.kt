package com.example.iposhare_v1.ui.results

import android.annotation.SuppressLint
import android.os.Handler
import android.os.Looper
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import java.util.UUID

internal sealed interface CdscCaptchaUiState {
    data object Loading : CdscCaptchaUiState
    data class Ready(val image: ImageBitmap) : CdscCaptchaUiState
    data object Error : CdscCaptchaUiState
}

internal sealed interface CdscSubmitUiState {
    data object Idle : CdscSubmitUiState
    data object Submitting : CdscSubmitUiState
    data class Error(val message: String) : CdscSubmitUiState
}

internal data class CdscSubmission(
    val boid: String,
    val captcha: String,
    val nonce: Int,
)

@SuppressLint("SetJavaScriptEnabled")
@Composable
internal fun CdscCaptchaSession(
    request: CdscFallbackRequest,
    reloadRequest: Int,
    submission: CdscSubmission?,
    onStateChange: (CdscCaptchaUiState) -> Unit,
    onSubmitStateChange: (CdscSubmitUiState) -> Unit,
    onCaptchaMismatch: () -> Unit,
    onResult: (CdscResultOutcome) -> Unit,
    modifier: Modifier = Modifier,
) {
    val latestOnStateChange by rememberUpdatedState(onStateChange)
    val latestOnSubmitStateChange by rememberUpdatedState(onSubmitStateChange)
    val latestOnCaptchaMismatch by rememberUpdatedState(onCaptchaMismatch)
    val latestOnResult by rememberUpdatedState(onResult)
    var webView by remember { mutableStateOf<WebView?>(null) }
    var isReady by remember { mutableStateOf(false) }
    var captchaIdentifier by remember(request) {
        mutableStateOf(UUID.randomUUID().toString())
    }
    var companyShareId by remember(request) { mutableStateOf<Long?>(null) }
    val bridge = remember {
        CdscResultBridge(
            onCaptchaResponse = { payload ->
                payload.toCaptchaResponse()?.let { response ->
                    captchaIdentifier = response.identifier
                    companyShareId = response.companyShareId
                    latestOnStateChange(CdscCaptchaUiState.Ready(response.image))
                } ?: latestOnStateChange(CdscCaptchaUiState.Error)
            },
            onResultResponse = { payload ->
                when (val result = payload.toSubmitResult()) {
                    is CdscSubmitResult.Success -> latestOnResult(result.outcome)
                    CdscSubmitResult.CaptchaMismatch -> latestOnCaptchaMismatch()
                    is CdscSubmitResult.Failure ->
                        latestOnSubmitStateChange(CdscSubmitUiState.Error(result.message))
                }
            },
            onError = { message ->
                if (companyShareId == null) {
                    latestOnStateChange(CdscCaptchaUiState.Error)
                }
                latestOnSubmitStateChange(
                    CdscSubmitUiState.Error(
                        message.ifBlank { "CDSC result check failed." },
                    ),
                )
            },
        )
    }

    AndroidView(
        modifier = modifier
            .size(1.dp)
            .alpha(0f),
        factory = { context ->
            WebView(context).apply {
                layoutParams = ViewGroup.LayoutParams(1, 1)
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.userAgentString = CDSC_USER_AGENT
                addJavascriptInterface(bridge, BRIDGE_NAME)
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String) {
                        isReady = true
                    }
                }
                loadUrl(CDSC_ORIGIN)
                webView = this
            }
        },
    )

    LaunchedEffect(webView, isReady, reloadRequest) {
        val view = webView
        if (view != null && isReady) {
            latestOnStateChange(CdscCaptchaUiState.Loading)
            view.evaluateJavascript(
                captchaScript(
                    captchaIdentifier = captchaIdentifier,
                    symbol = request.symbol,
                    companyName = request.companyName,
                    category = request.announcementUrl.orEmpty(),
                ),
                null,
            )
        }
    }

    LaunchedEffect(webView, isReady, submission?.nonce) {
        val currentSubmission = submission
        val shareId = companyShareId
        val view = webView
        if (currentSubmission != null && view != null && isReady && shareId != null) {
            latestOnSubmitStateChange(CdscSubmitUiState.Submitting)
            view.evaluateJavascript(
                resultScript(
                    companyShareId = shareId,
                    boid = currentSubmission.boid,
                    captcha = currentSubmission.captcha,
                    captchaIdentifier = captchaIdentifier,
                ),
                null,
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webView?.removeJavascriptInterface(BRIDGE_NAME)
            webView?.stopLoading()
            webView?.destroy()
            webView = null
        }
    }
}

private class CdscResultBridge(
    private val onCaptchaResponse: (String) -> Unit,
    private val onResultResponse: (String) -> Unit,
    private val onError: (String) -> Unit,
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onCaptcha(payload: String) {
        mainHandler.post { onCaptchaResponse(payload) }
    }

    @JavascriptInterface
    fun onResult(payload: String) {
        mainHandler.post { onResultResponse(payload) }
    }

    @JavascriptInterface
    fun onError(message: String) {
        mainHandler.post { onError(message) }
    }
}

private const val BRIDGE_NAME = "IpoResultBridge"
private const val CDSC_ORIGIN = "https://iporesult.cdsc.com.np/"
private const val CDSC_USER_AGENT =
    "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) " +
        "AppleWebKit/537.36 (KHTML, like Gecko) " +
        "Chrome/148.0.0.0 Safari/537.36"
