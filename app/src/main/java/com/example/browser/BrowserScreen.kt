package com.example.browser

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.net.Uri
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import kotlinx.coroutines.launch

@Composable
fun BrowserScreen(
    browserViewModel: BrowserViewModel = viewModel(),
) {
    val uiState by browserViewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var fullscreenView by remember { mutableStateOf<View?>(null) }
    var fullscreenCallback by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    val msgDataCleared = stringResource(R.string.msg_data_cleared)
    val msgLinkCopied = stringResource(R.string.msg_link_copied)
    val msgNoAppForLink = stringResource(R.string.msg_no_app_for_link)
    val msgDesktopOn = stringResource(R.string.msg_desktop_on)
    val msgDesktopOff = stringResource(R.string.msg_desktop_off)

    val showSnackbar: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }

    val exitFullscreen: () -> Unit = {
        fullscreenCallback?.onCustomViewHidden()
        fullscreenCallback = null
        fullscreenView = null
    }

    BackHandler(enabled = fullscreenView != null || uiState.canGoBack) {
        if (fullscreenView != null) {
            exitFullscreen()
        } else {
            browserViewModel.goBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                BrowserTopChrome(
                    uiState = uiState,
                    onAddressTextChanged = browserViewModel::onAddressTextChanged,
                    onAddressFocusChanged = browserViewModel::onAddressFocusChanged,
                    onClearAddress = browserViewModel::onClearAddress,
                    onSubmitAddress = browserViewModel::openAddress,
                    onRefreshOrStop = browserViewModel::refreshOrStop,
                    onShare = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, uiState.pageTitle)
                            putExtra(Intent.EXTRA_TEXT, uiState.currentUrl)
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, uiState.pageTitle))
                        }
                    },
                    onCopyLink = {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText("URL", uiState.currentUrl))
                        showSnackbar(msgLinkCopied)
                    },
                    onOpenExternal = {
                        val viewIntent = Intent(Intent.ACTION_VIEW, Uri.parse(uiState.currentUrl))
                        runCatching {
                            context.startActivity(viewIntent)
                        }.onFailure {
                            showSnackbar(msgNoAppForLink)
                        }
                    },
                    onToggleDesktopMode = {
                        val nextDesktop = !uiState.isDesktopMode
                        browserViewModel.toggleDesktopMode()
                        showSnackbar(if (nextDesktop) msgDesktopOn else msgDesktopOff)
                    },
                    onClearData = browserViewModel::clearBrowsingData,
                )
            },
            bottomBar = {
                BrowserBottomBar(
                    canGoBack = uiState.canGoBack,
                    canGoForward = uiState.canGoForward,
                    isLoading = uiState.isLoading,
                    onBack = browserViewModel::goBack,
                    onForward = browserViewModel::goForward,
                    onHome = browserViewModel::goHome,
                    onRefreshOrStop = browserViewModel::refreshOrStop,
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                BrowserWebView(
                    initialUrl = UrlResolver.HOME_URL,
                    commands = browserViewModel.commands,
                    onPageStarted = browserViewModel::onPageStarted,
                    onProgressChanged = browserViewModel::onProgressChanged,
                    onPageFinished = browserViewModel::onPageFinished,
                    onHistoryUpdated = browserViewModel::onHistoryUpdated,
                    onTitleReceived = browserViewModel::onTitleReceived,
                    onNetworkError = browserViewModel::onNetworkError,
                    onSslError = browserViewModel::onSslError,
                    onShowCustomView = { view, callback ->
                        fullscreenView = view
                        fullscreenCallback = callback
                    },
                    onHideCustomView = {
                        fullscreenCallback = null
                        fullscreenView = null
                    },
                    onExternalLinkFallback = { showSnackbar(msgNoAppForLink) },
                    onDataCleared = { showSnackbar(msgDataCleared) },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("browser_webview"),
                )

                val currentError = uiState.error
                AnimatedVisibility(
                    visible = currentError != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    if (currentError != null) {
                        BrowserErrorView(
                            error = currentError,
                            onRetry = browserViewModel::retry,
                            onGoHome = browserViewModel::goHome,
                        )
                    }
                }
            }
        }

        // HTML5 fullscreen video container overlay
        fullscreenView?.let { customView ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
            ) {
                AndroidView(
                    factory = { ctx ->
                        FrameLayout(ctx).apply {
                            (customView.parent as? ViewGroup)?.removeView(customView)
                            addView(
                                customView,
                                FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                ),
                            )
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}
