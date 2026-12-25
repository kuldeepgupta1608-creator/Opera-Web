package com.example.browser

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BrowserViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    private val _commands = MutableSharedFlow<BrowserCommand>(extraBufferCapacity = 8)
    val commands: SharedFlow<BrowserCommand> = _commands.asSharedFlow()

    fun onAddressTextChanged(text: String) {
        _uiState.update { it.copy(addressText = text) }
    }

    fun onAddressFocusChanged(focused: Boolean) {
        _uiState.update { state ->
            state.copy(
                isAddressFocused = focused,
                addressText = if (!focused) state.currentUrl else state.addressText,
            )
        }
    }

    fun onClearAddress() {
        _uiState.update { it.copy(addressText = "") }
    }

    fun openAddress(rawInput: String) {
        val resolved = UrlResolver.resolve(rawInput) ?: return
        _uiState.update {
            it.copy(
                addressText = resolved,
                currentUrl = resolved,
                error = null,
                progress = 0,
                isLoading = true,
            )
        }
        emitCommand(BrowserCommand.LoadUrl(resolved))
    }

    fun goHome() {
        openAddress(UrlResolver.HOME_URL)
    }

    fun goBack() {
        if (_uiState.value.canGoBack) {
            _uiState.update { it.copy(error = null) }
            emitCommand(BrowserCommand.GoBack)
        }
    }

    fun goForward() {
        if (_uiState.value.canGoForward) {
            _uiState.update { it.copy(error = null) }
            emitCommand(BrowserCommand.GoForward)
        }
    }

    fun refreshOrStop() {
        if (_uiState.value.isLoading && _uiState.value.progress < 100) {
            emitCommand(BrowserCommand.StopLoading)
            _uiState.update { it.copy(isLoading = false, progress = 100) }
        } else {
            _uiState.update { it.copy(error = null, progress = 0, isLoading = true) }
            emitCommand(BrowserCommand.Reload)
        }
    }

    fun retry() {
        val target = _uiState.value.error?.failingUrl ?: _uiState.value.currentUrl
        openAddress(target)
    }

    fun toggleDesktopMode() {
        val nextDesktop = !_uiState.value.isDesktopMode
        _uiState.update {
            it.copy(
                isDesktopMode = nextDesktop,
                error = null,
                progress = 0,
                isLoading = true,
            )
        }
        emitCommand(BrowserCommand.SetDesktopMode(nextDesktop))
    }

    fun clearBrowsingData() {
        emitCommand(BrowserCommand.ClearData)
    }

    // WebView callbacks
    fun onPageStarted(url: String) {
        _uiState.update { state ->
            state.copy(
                currentUrl = url,
                addressText = if (state.isAddressFocused) state.addressText else url,
                progress = 0,
                isLoading = true,
                error = null,
            )
        }
    }

    fun onProgressChanged(progress: Int) {
        val clamped = progress.coerceIn(0, 100)
        _uiState.update {
            it.copy(
                progress = clamped,
                isLoading = clamped < 100,
            )
        }
    }

    fun onPageFinished(url: String, canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update { state ->
            state.copy(
                currentUrl = url,
                addressText = if (state.isAddressFocused) state.addressText else url,
                progress = 100,
                isLoading = false,
                canGoBack = canGoBack,
                canGoForward = canGoForward,
            )
        }
    }

    fun onHistoryUpdated(canGoBack: Boolean, canGoForward: Boolean) {
        _uiState.update {
            it.copy(
                canGoBack = canGoBack,
                canGoForward = canGoForward,
            )
        }
    }

    fun onTitleReceived(title: String?) {
        val clean = title?.trim().orEmpty()
        _uiState.update {
            it.copy(pageTitle = if (clean.isNotEmpty() && !clean.startsWith("http")) clean else "MiniBrowser")
        }
    }

    fun onNetworkError(failingUrl: String, description: String) {
        _uiState.update {
            it.copy(
                isLoading = false,
                progress = 100,
                error = BrowserError.NetworkError(
                    failingUrl = failingUrl,
                    description = description,
                ),
            )
        }
    }

    fun onSslError(failingUrl: String) {
        _uiState.update {
            it.copy(
                isLoading = false,
                progress = 100,
                error = BrowserError.SslError(failingUrl = failingUrl),
            )
        }
    }

    private fun emitCommand(command: BrowserCommand) {
        viewModelScope.launch {
            _commands.emit(command)
        }
    }
}
