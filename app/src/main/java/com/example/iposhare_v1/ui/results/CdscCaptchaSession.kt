package com.example.iposhare_v1.ui.results

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.util.Base64
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.coroutines.resume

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

@Composable
internal fun CdscCaptchaSession(
    request: CdscFallbackRequest,
    reloadRequest: Int,
    submission: CdscSubmission?,
    onStateChange: (CdscCaptchaUiState) -> Unit,
    onSubmitStateChange: (CdscSubmitUiState) -> Unit,
    onResult: (CdscResultOutcome) -> Unit,
    modifier: Modifier = Modifier,
) {
    val webViewState = remember { mutableStateOf<WebView?>(null) }
    val captchaIdentifier = remember { mutableStateOf<String?>(null) }
    val companyShareId = remember { mutableStateOf<Long?>(null) }
    var pageReady by remember { mutableStateOf(false) }

    LaunchedEffect(pageReady, reloadRequest) {
        if (!pageReady) return@LaunchedEffect
        val webView = webViewState.value ?: return@LaunchedEffect
        onStateChange(CdscCaptchaUiState.Loading)
        when (val response = webView.fetchCaptcha(captchaIdentifier.value)) {
            null -> onStateChange(CdscCaptchaUiState.Error)
            else -> {
                captchaIdentifier.value = response.identifier
                if (response.companies.isNotEmpty()) {
                    companyShareId.value = response.companies.resolveCompanyId(request)
                }
                onStateChange(CdscCaptchaUiState.Ready(response.image))
            }
        }
    }
    LaunchedEffect(submission?.nonce) {
        val currentSubmission = submission ?: return@LaunchedEffect
        val webView = webViewState.value
        val identifier = captchaIdentifier.value
        val shareId = companyShareId.value
        if (webView == null || identifier == null) {
            onSubmitStateChange(
                CdscSubmitUiState.Error("Captcha session expired. Reload and try again."),
            )
            return@LaunchedEffect
        }
        if (shareId == null) {
            onSubmitStateChange(
                CdscSubmitUiState.Error(
                    "Could not match this issue on CDSC. Try again after the result is listed.",
                ),
            )
            return@LaunchedEffect
        }
        onSubmitStateChange(CdscSubmitUiState.Submitting)
        when (
            val result = webView.submitResult(
                companyShareId = shareId,
                boid = currentSubmission.boid,
                captcha = currentSubmission.captcha,
                captchaIdentifier = identifier,
            )
        ) {
            is CdscSubmitResult.Success -> onResult(result.outcome)
            is CdscSubmitResult.Failure -> {
                onSubmitStateChange(CdscSubmitUiState.Error(result.message))
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            captchaIdentifier.value = null
            companyShareId.value = null
            webViewState.value?.destroy()
            webViewState.value = null
        }
    }

    Box(modifier = modifier.size(1.dp).alpha(0f)) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    configureCaptchaSession(
                        onReady = {
                            webViewState.value = this
                            pageReady = true
                        },
                    )
                }
            },
            modifier = Modifier.size(1.dp),
        )
    }
}

@SuppressLint("SetJavaScriptEnabled")
private fun WebView.configureCaptchaSession(onReady: () -> Unit) {
    settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        allowFileAccess = false
        allowContentAccess = false
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        setSupportMultipleWindows(false)
    }
    webViewClient = object : WebViewClient() {
        private var ready = false

        override fun shouldOverrideUrlLoading(
            view: WebView?,
            request: WebResourceRequest?,
        ): Boolean = request?.url?.host != CDSC_HOST

        override fun onPageFinished(view: WebView?, url: String?) {
            if (!ready && url?.startsWith(CDSC_ORIGIN) == true) {
                ready = true
                onReady()
            }
        }
    }
    loadUrl(CDSC_ORIGIN)
}

private suspend fun WebView.fetchCaptcha(identifier: String?): CdscCaptchaResponse? {
    val endpoint = if (identifier == null) {
        "/result/companyShares/fileUploaded"
    } else {
        "/result/captcha/reload/$identifier"
    }
    val method = if (identifier == null) "GET" else "POST"
    val encodedEndpoint = JSON.encodeToString(endpoint)
    val encodedMethod = JSON.encodeToString(method)
    val script = """
        (() => {
          window.$CAPTCHA_RESULT_KEY = null;
          fetch($encodedEndpoint, {
              method: $encodedMethod,
              headers: { 'X-Security-Request': 'required' }
            })
            .then(response => response.json())
            .then(payload => {
              const source = payload?.body?.captchaData ?? payload?.body;
              window.$CAPTCHA_RESULT_KEY = JSON.stringify({
                success: payload?.success === true,
                body: {
                  captcha: source?.captcha ?? null,
                  captchaIdentifier: source?.captchaIdentifier ?? null,
                  companyShareList: payload?.body?.companyShareList ?? []
                }
              });
            })
            .catch(() => { window.$CAPTCHA_RESULT_KEY = ''; });
          return true;
        })();
    """.trimIndent()
    evaluateString(script)

    repeat(CAPTCHA_POLL_ATTEMPTS) {
        delay(CAPTCHA_POLL_DELAY_MILLIS)
        val responseText = evaluateString("window.$CAPTCHA_RESULT_KEY || ''")
        if (responseText.isEmpty()) return@repeat
        return responseText.toCaptchaResponse()
    }
    return null
}

private suspend fun WebView.evaluateString(script: String): String =
    suspendCancellableCoroutine { continuation ->
        evaluateJavascript(script) { encodedResult ->
            if (continuation.isActive) {
                val value = runCatching {
                    JSON.decodeFromString<String>(encodedResult)
                }.getOrDefault("")
                continuation.resume(value)
            }
        }
    }

private fun String.toCaptchaResponse(): CdscCaptchaResponse? {
    val payload = runCatching {
        JSON.decodeFromString<CdscCaptchaEnvelope>(this)
    }.getOrNull()
    val captcha = payload?.body?.captchaData ?: payload?.body?.asCaptchaData()
    val image = captcha?.captcha?.decodeCaptchaImage()
    val captchaId = captcha?.captchaIdentifier?.takeIf(String::isNotBlank)
    return if (payload?.success == true && image != null && captchaId != null) {
        CdscCaptchaResponse(captchaId, image, payload.body?.companyShareList.orEmpty())
    } else {
        null
    }
}

private suspend fun WebView.submitResult(
    companyShareId: Long,
    boid: String,
    captcha: String,
    captchaIdentifier: String,
): CdscSubmitResult {
    val requestBody = JSON.encodeToString(
        CdscResultRequest(
            companyShareId = companyShareId,
            boid = boid,
            userCaptcha = captcha,
            captchaIdentifier = captchaIdentifier,
        ),
    )
    val script = """
        (() => {
          window.$RESULT_RESPONSE_KEY = null;
          fetch('/result/result/check', {
              method: 'POST',
              headers: {
                'Content-Type': 'application/json',
                'X-Security-Request': 'required'
              },
              body: JSON.stringify($requestBody)
            })
            .then(response => response.json())
            .then(payload => {
              window.$RESULT_RESPONSE_KEY = JSON.stringify({
                success: payload?.success === true,
                message: payload?.message ?? ''
              });
            })
            .catch(() => { window.$RESULT_RESPONSE_KEY = ''; });
          return true;
        })();
    """.trimIndent()
    evaluateString(script)

    repeat(RESULT_POLL_ATTEMPTS) {
        delay(RESULT_POLL_DELAY_MILLIS)
        val responseText = evaluateString("window.$RESULT_RESPONSE_KEY || ''")
        if (responseText.isEmpty()) return@repeat
        val response = runCatching {
            JSON.decodeFromString<CdscResultResponse>(responseText)
        }.getOrNull() ?: return CdscSubmitResult.Failure("CDSC returned an invalid response.")
        return response.toSubmitResult()
    }
    return CdscSubmitResult.Failure("CDSC did not respond. Try again.")
}

private fun String.decodeCaptchaImage(): ImageBitmap? = runCatching {
    val bytes = Base64.decode(this, Base64.DEFAULT)
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
}.getOrNull()

private data class CdscCaptchaResponse(
    val identifier: String,
    val image: ImageBitmap,
    val companies: List<CdscCompanyShare>,
)

private const val CDSC_ORIGIN = "https://iporesult.cdsc.com.np/"
private const val CDSC_HOST = "iporesult.cdsc.com.np"
private const val CAPTCHA_RESULT_KEY = "__ipoShareCaptcha"
private const val RESULT_RESPONSE_KEY = "__ipoShareResult"
private const val CAPTCHA_POLL_ATTEMPTS = 30
private const val CAPTCHA_POLL_DELAY_MILLIS = 250L
private const val RESULT_POLL_ATTEMPTS = 40
private const val RESULT_POLL_DELAY_MILLIS = 250L
private val JSON = Json { ignoreUnknownKeys = true }
