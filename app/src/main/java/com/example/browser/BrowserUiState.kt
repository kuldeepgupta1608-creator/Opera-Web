package com.example.browser

sealed interface BrowserError {
    val failingUrl: String

    data class NetworkError(
        override val failingUrl: String,
        val description: String,
    ) : BrowserError

    data class SslError(
        override val failingUrl: String,
    ) : BrowserError
}

data class BrowserUiState(
    val currentUrl: String = UrlResolver.HOME_URL,
    val addressText: String = UrlResolver.HOME_URL,
    val pageTitle: String = "MiniBrowser",
    val progress: Int = 0,
    val isLoading: Boolean = true,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isDesktopMode: Boolean = false,
    val isAddressFocused: Boolean = false,
    val error: BrowserError? = null,
) {
    val isSecure: Boolean
        get() = UrlResolver.isSecure(currentUrl)

    val hostLabel: String
        get() = UrlResolver.extractHost(currentUrl)
}

sealed interface BrowserCommand {
    data class LoadUrl(val url: String) : BrowserCommand
    data object GoBack : BrowserCommand
    data object GoForward : BrowserCommand
    data object Reload : BrowserCommand
    data object StopLoading : BrowserCommand
    data class SetDesktopMode(val enabled: Boolean) : BrowserCommand
    data object ClearData : BrowserCommand
}
