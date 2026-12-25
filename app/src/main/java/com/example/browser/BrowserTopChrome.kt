package com.example.browser

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.BrandCrimsonBar
import com.example.ui.theme.BrandOnCrimsonBar

@Composable
fun BrowserTopChrome(
    uiState: BrowserUiState,
    onAddressTextChanged: (String) -> Unit,
    onAddressFocusChanged: (Boolean) -> Unit,
    onClearAddress: () -> Unit,
    onSubmitAddress: (String) -> Unit,
    onRefreshOrStop: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: () -> Unit,
    onOpenExternal: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onClearData: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    var menuExpanded by remember { mutableStateOf(false) }

    val submitAndClearFocus: () -> Unit = {
        onSubmitAddress(uiState.addressText)
        focusManager.clearFocus()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Surface(
            color = BrandCrimsonBar,
            contentColor = BrandOnCrimsonBar,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
            ) {
                val isWideLayout = maxWidth >= 600.dp

                if (isWideLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        BrandHeaderTitle(
                            pageTitle = uiState.pageTitle,
                            isDesktopMode = uiState.isDesktopMode,
                            modifier = Modifier.padding(end = 12.dp),
                        )
                        AddressPillField(
                            uiState = uiState,
                            onValueChange = onAddressTextChanged,
                            onFocusChanged = onAddressFocusChanged,
                            onClear = onClearAddress,
                            onSubmit = submitAndClearFocus,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        TopBarActions(
                            isLoading = uiState.isLoading,
                            isDesktopMode = uiState.isDesktopMode,
                            menuExpanded = menuExpanded,
                            onMenuExpandedChange = { menuExpanded = it },
                            onRefreshOrStop = onRefreshOrStop,
                            onShare = onShare,
                            onCopyLink = onCopyLink,
                            onOpenExternal = onOpenExternal,
                            onToggleDesktopMode = onToggleDesktopMode,
                            onClearData = onClearData,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            BrandHeaderTitle(
                                pageTitle = uiState.pageTitle,
                                isDesktopMode = uiState.isDesktopMode,
                                modifier = Modifier.weight(1f),
                            )
                            TopBarActions(
                                isLoading = uiState.isLoading,
                                isDesktopMode = uiState.isDesktopMode,
                                menuExpanded = menuExpanded,
                                onMenuExpandedChange = { menuExpanded = it },
                                onRefreshOrStop = onRefreshOrStop,
                                onShare = onShare,
                                onCopyLink = onCopyLink,
                                onOpenExternal = onOpenExternal,
                                onToggleDesktopMode = onToggleDesktopMode,
                                onClearData = onClearData,
                            )
                        }
                        AddressPillField(
                            uiState = uiState,
                            onValueChange = onAddressTextChanged,
                            onFocusChanged = onAddressFocusChanged,
                            onClear = onClearAddress,
                            onSubmit = submitAndClearFocus,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }

        // Crisp animated progress indicator below top chrome
        val animatedProgress by animateFloatAsState(
            targetValue = uiState.progress / 100f,
            animationSpec = tween(durationMillis = 160),
            label = "load_progress",
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp),
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = uiState.isLoading && uiState.progress < 100,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(240)),
            ) {
                LinearProgressIndicator(
                    progress = { animatedProgress.coerceIn(0.03f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .testTag("loading_progress_bar"),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                )
            }
        }
    }
}

@Composable
private fun BrandHeaderTitle(
    pageTitle: String,
    isDesktopMode: Boolean,
    modifier: Modifier = Modifier,
) {
    val showSubtitle = pageTitle.isNotBlank() && pageTitle != "MiniBrowser"
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleLarge,
                color = BrandOnCrimsonBar,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isDesktopMode) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = BrandOnCrimsonBar.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = "PC",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrandOnCrimsonBar,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp),
                    )
                }
            }
        }
        if (showSubtitle) {
            Text(
                text = pageTitle,
                style = MaterialTheme.typography.bodySmall,
                color = BrandOnCrimsonBar.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AddressPillField(
    uiState: BrowserUiState,
    onValueChange: (String) -> Unit,
    onFocusChanged: (Boolean) -> Unit,
    onClear: () -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        tonalElevation = 1.dp,
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val leadingIcon = when {
                uiState.isAddressFocused -> Icons.Rounded.Search
                uiState.isSecure -> Icons.Rounded.Lock
                else -> Icons.Rounded.Public
            }
            val leadingTint = when {
                !uiState.isAddressFocused && uiState.isSecure -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            val leadingCd = when {
                uiState.isAddressFocused -> stringResource(R.string.cd_search_icon)
                uiState.isSecure -> stringResource(R.string.cd_secure_connection)
                else -> stringResource(R.string.cd_insecure_connection)
            }

            Icon(
                imageVector = leadingIcon,
                contentDescription = leadingCd,
                tint = leadingTint,
                modifier = Modifier.size(18.dp),
            )

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (uiState.addressText.isEmpty()) {
                    Text(
                        text = stringResource(R.string.address_bar_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = uiState.addressText,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Uri,
                        imeAction = ImeAction.Go,
                    ),
                    keyboardActions = KeyboardActions(
                        onGo = { onSubmit() },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focusState ->
                            onFocusChanged(focusState.isFocused)
                        }
                        .testTag("address_bar_input"),
                )
            }

            if (uiState.isAddressFocused && uiState.addressText.isNotEmpty()) {
                IconButton(
                    onClick = onClear,
                    modifier = Modifier.testTag("address_clear_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_clear_url),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            } else {
                IconButton(
                    onClick = onSubmit,
                    modifier = Modifier.testTag("address_go_button"),
                ) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = stringResource(R.string.action_go),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopBarActions(
    isLoading: Boolean,
    isDesktopMode: Boolean,
    menuExpanded: Boolean,
    onMenuExpandedChange: (Boolean) -> Unit,
    onRefreshOrStop: () -> Unit,
    onShare: () -> Unit,
    onCopyLink: () -> Unit,
    onOpenExternal: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onClearData: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = onShare,
            modifier = Modifier.testTag("top_share_button"),
        ) {
            Icon(
                imageVector = Icons.Rounded.Share,
                contentDescription = stringResource(R.string.action_share),
                tint = BrandOnCrimsonBar,
                modifier = Modifier.size(21.dp),
            )
        }

        IconButton(
            onClick = onRefreshOrStop,
            modifier = Modifier.testTag("top_refresh_button"),
        ) {
            Icon(
                imageVector = if (isLoading) Icons.Rounded.Close else Icons.Rounded.Refresh,
                contentDescription = stringResource(
                    if (isLoading) R.string.action_stop else R.string.action_refresh,
                ),
                tint = BrandOnCrimsonBar,
                modifier = Modifier.size(22.dp),
            )
        }

        Box {
            IconButton(
                onClick = { onMenuExpandedChange(true) },
                modifier = Modifier.testTag("more_options_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.action_more_options),
                    tint = BrandOnCrimsonBar,
                    modifier = Modifier.size(22.dp),
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { onMenuExpandedChange(false) },
            ) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_desktop_site)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.DesktopWindows,
                            contentDescription = null,
                        )
                    },
                    trailingIcon = {
                        if (isDesktopMode) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    onClick = {
                        onMenuExpandedChange(false)
                        onToggleDesktopMode()
                    },
                    modifier = Modifier.testTag("menu_desktop_site"),
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_copy_link)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        onMenuExpandedChange(false)
                        onCopyLink()
                    },
                    modifier = Modifier.testTag("menu_copy_link"),
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_open_external)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = null,
                        )
                    },
                    onClick = {
                        onMenuExpandedChange(false)
                        onOpenExternal()
                    },
                    modifier = Modifier.testTag("menu_open_external"),
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_clear_data)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = {
                        onMenuExpandedChange(false)
                        onClearData()
                    },
                    modifier = Modifier.testTag("menu_clear_data"),
                )
            }
        }
    }
}
