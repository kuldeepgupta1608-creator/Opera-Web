package com.example.browser

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.net.http.SslError
import android.os.Build
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.SslErrorHandler
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.flow.SharedFlow

private const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BrowserWebView(
    initialUrl: String,
    commands: SharedFlow<BrowserCommand>,
    onPageStarted: (String) -> Unit,
    onProgressChanged: (Int) -> Unit,
    onPageFinished: (url: String, canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onHistoryUpdated: (canGoBack: Boolean, canGoForward: Boolean) -> Unit,
    onTitleReceived: (String?) -> Unit,
    onNetworkError: (failingUrl: String, description: String) -> Unit,
    onSslError: (failingUrl: String) -> Unit,
    onShowCustomView: (View, WebChromeClient.CustomViewCallback) -> Unit,
    onHideCustomView: () -> Unit,
    onExternalLinkFallback: () -> Unit,
    onDataCleared: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current

    val webView = remember(context) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT,
            )

            val defaultUserAgent = settings.userAgentString
            tag = defaultUserAgent

            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                builtInZoomControls = true
                displayZoomControls = false
                setSupportZoom(true)
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    safeBrowsingEnabled = true
                }
            }

            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(
                    view: WebView,
                    request: WebResourceRequest,
                ): Boolean {
                    val uri = request.url ?: return false
                    val scheme = uri.scheme?.lowercase().orEmpty()
                    if (scheme == "http" || scheme == "https") {
                        return false
                    }
                    openExternalScheme(context, uri, onExternalLinkFallback)
                    return true
                }

                override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
                    super.onPageStarted(view, url, favicon)
                    onPageStarted(url)
                }

                override fun onPageFinished(view: WebView, url: String) {
                    super.onPageFinished(view, url)
                    onPageFinished(url, view.canGoBack(), view.canGoForward())
                }

                override fun doUpdateVisitedHistory(view: WebView, url: String?, isReload: Boolean) {
                    super.doUpdateVisitedHistory(view, url, isReload)
                    onHistoryUpdated(view.canGoBack(), view.canGoForward())
                }

                override fun onReceivedError(
                    view: WebView,
                    request: WebResourceRequest,
                    error: WebResourceError,
                ) {
                    super.onReceivedError(view, request, error)
                    if (request.isForMainFrame) {
                        onNetworkError(
                            request.url?.toString().orEmpty(),
                            error.description?.toString().orEmpty(),
                        )
                    }
                }

                override fun onReceivedSslError(
                    view: WebView,
                    handler: SslErrorHandler,
                    error: SslError,
                ) {
                    // Always cancel invalid SSL certificates for security compliance.
                    handler.cancel()
                    onSslError(error.url.orEmpty())
                }
            }

            webChromeClient = object : WebChromeClient() {
                override fun onProgressChanged(view: WebView, newProgress: Int) {
                    super.onProgressChanged(view, newProgress)
                    onProgressChanged(newProgress)
                }

                override fun onReceivedTitle(view: WebView, title: String?) {
                    super.onReceivedTitle(view, title)
                    onTitleReceived(title)
                }

                override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                    onShowCustomView(view, callback)
                }

                override fun onHideCustomView() {
                    onHideCustomView()
                }
            }

            loadUrl(initialUrl)
        }
    }

    LaunchedEffect(commands) {
        commands.collect { command ->
            when (command) {
                is BrowserCommand.LoadUrl -> webView.loadUrl(command.url)
                BrowserCommand.GoBack -> if (webView.canGoBack()) webView.goBack()
                BrowserCommand.GoForward -> if (webView.canGoForward()) webView.goForward()
                BrowserCommand.Reload -> webView.reload()
                BrowserCommand.StopLoading -> webView.stopLoading()
                is BrowserCommand.SetDesktopMode -> {
                    val mobileUa = webView.tag as? String
                    if (mobileUa != null) {
                        webView.settings.userAgentString =
                            if (command.enabled) DESKTOP_USER_AGENT else mobileUa
                    }
                    webView.settings.useWideViewPort = true
                    webView.settings.loadWithOverviewMode = true
                    webView.reload()
                }
                BrowserCommand.ClearData -> {
                    webView.clearCache(true)
                    webView.clearFormData()
                    webView.clearHistory()
                    val cookieManager = CookieManager.getInstance()
                    cookieManager.removeAllCookies {
                        cookieManager.flush()
                    }
                    onHistoryUpdated(webView.canGoBack(), webView.canGoForward())
                    onDataCleared()
                }
            }
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier,
    )
}

private fun openExternalScheme(
    context: Context,
    uri: Uri,
    onFallback: () -> Unit,
) {
    val intent = Intent(Intent.ACTION_VIEW, uri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(intent)
    }.onFailure {
        onFallback()
    }
}
