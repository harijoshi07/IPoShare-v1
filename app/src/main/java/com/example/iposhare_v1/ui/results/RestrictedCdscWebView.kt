package com.example.iposhare_v1.ui.results

import android.net.Uri
import android.os.Build
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream

internal const val CDSC_URL = "https://iporesult.cdsc.com.np/"
private const val CDSC_HOST = "iporesult.cdsc.com.np"

internal fun WebView.configureRestrictedCdscWebView() {
    WebView.setWebContentsDebuggingEnabled(false)
    settings.apply {
        javaScriptEnabled = true
        domStorageEnabled = true
        allowFileAccess = false
        allowContentAccess = false
        javaScriptCanOpenWindowsAutomatically = false
        setSupportMultipleWindows(false)
        mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        mediaPlaybackRequiresUserGesture = true
        setGeolocationEnabled(false)
        cacheMode = WebSettings.LOAD_NO_CACHE
        saveFormData = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            safeBrowsingEnabled = true
        }
    }
    CookieManager.getInstance().apply {
        setAcceptCookie(true)
        setAcceptThirdPartyCookies(this@configureRestrictedCdscWebView, false)
    }
    setDownloadListener { _, _, _, _, _ -> }
    webViewClient = RestrictedCdscWebViewClient()
}

internal fun WebView.clearCdscState() {
    stopLoading()
    clearHistory()
    clearCache(true)
    clearFormData()
    clearSslPreferences()
    removeAllViews()
    destroy()
}

private class RestrictedCdscWebViewClient : WebViewClient() {
    override fun shouldOverrideUrlLoading(
        view: WebView?,
        request: WebResourceRequest?,
    ): Boolean = request?.url?.isAllowedCdscPage() != true

    @Deprecated("Deprecated in Android")
    override fun shouldOverrideUrlLoading(
        view: WebView?,
        url: String?,
    ): Boolean = url?.let(Uri::parse)?.isAllowedCdscPage() != true

    override fun shouldInterceptRequest(
        view: WebView?,
        request: WebResourceRequest?,
    ): WebResourceResponse? {
        val uri = request?.url ?: return blockedResponse()
        return if (uri.scheme.equals("https", ignoreCase = true)) {
            null
        } else {
            blockedResponse()
        }
    }
}

private fun Uri.isAllowedCdscPage(): Boolean =
    scheme.equals("https", ignoreCase = true) &&
        host.equals(CDSC_HOST, ignoreCase = true)

private fun blockedResponse() = WebResourceResponse(
    "text/plain",
    Charsets.UTF_8.name(),
    ByteArrayInputStream(ByteArray(0)),
)
