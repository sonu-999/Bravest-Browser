package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DownloadForOffline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrowserTab
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType

@Composable
fun BraveTopBar(
    tab: BrowserTab?,
    detectedMediaCount: Int,
    onSearchOrNavigate: (String) -> Unit,
    onReload: () -> Unit,
    onStopLoading: () -> Unit,
    onOpenShields: () -> Unit,
    onOpenStreamSniffer: () -> Unit,
    onBookmarkPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    var isEditing by remember { mutableStateOf(false) }
    var textInput by remember(tab?.url) { mutableStateOf(tab?.url ?: "") }

    val currentUrl = tab?.url.orEmpty()
    val isHome = currentUrl.isBlank()
    val isLoading = tab?.isLoading == true
    val progress = (tab?.progress ?: 0) / 100f
    val isPrivate = tab?.isPrivate == true
    val shieldsUp = tab?.shieldsConfig?.shieldsUp == true

    Surface(
        color = AetherInk.Black,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                // Shields Capsule Indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .testTag("shields_button")
                        .height(40.dp)
                        .clip(AetherCorners.Pill)
                        .background(if (shieldsUp) AetherInk.Charcoal else AetherInk.Deep)
                        .border(
                            1.dp,
                            if (shieldsUp) AetherInk.BraveFlame.copy(alpha = 0.45f) else AetherInk.Hairline,
                            AetherCorners.Pill
                        )
                        .clickable { onOpenShields() }
                        .padding(horizontal = 11.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Security,
                        contentDescription = "Shields",
                        tint = if (shieldsUp) AetherInk.BraveFlame else AetherInk.Dim,
                        modifier = Modifier.size(16.dp)
                    )
                    if ((tab?.trackersBlocked ?: 0) > 0) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${tab?.trackersBlocked}",
                            style = AetherType.MonoMeta.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (shieldsUp) AetherInk.White else AetherInk.Dim
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // AETHER Hairline Glass Omnibox
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .clip(AetherCorners.Pill)
                        .background(if (isPrivate) Color(0xFF0E0B1A) else AetherInk.Charcoal)
                        .border(
                            1.dp,
                            if (isPrivate) AetherInk.PrivatePurple.copy(alpha = 0.35f) else AetherInk.Edge,
                            AetherCorners.Pill
                        )
                        .clickable {
                            if (!isEditing) {
                                isEditing = true
                                textInput = currentUrl
                            }
                        }
                        .padding(horizontal = 14.dp)
                ) {
                    if (isEditing) {
                        BasicTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            singleLine = true,
                            textStyle = AetherType.Body.copy(color = AetherInk.White, fontSize = 13.5.sp),
                            cursorBrush = SolidColor(AetherInk.White),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Uri,
                                imeAction = ImeAction.Go
                            ),
                            keyboardActions = KeyboardActions(
                                onGo = {
                                    focusManager.clearFocus()
                                    isEditing = false
                                    onSearchOrNavigate(textInput)
                                }
                            ),
                            decorationBox = { inner ->
                                Box(contentAlignment = Alignment.CenterStart) {
                                    if (textInput.isEmpty()) {
                                        Text(
                                            text = "Search, URL, or magnet...",
                                            style = AetherType.Body.copy(color = AetherInk.Dim, fontSize = 13.sp)
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("search_input")
                        )
                    } else {
                        if (!isHome) {
                            Icon(
                                imageVector = if (tab?.isSecure == true) Icons.Default.Lock else Icons.Default.LockOpen,
                                contentDescription = if (tab?.isSecure == true) "Secure HTTPS" else "Insecure",
                                tint = if (tab?.isSecure == true) AetherInk.Teal else AetherInk.Signal,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(7.dp))
                        }

                        Text(
                            text = if (isHome) {
                                if (isPrivate) "Private search or URL" else "Search or enter URL"
                            } else {
                                currentUrl.removePrefix("https://").removePrefix("http://")
                            },
                            style = if (isHome) {
                                AetherType.Body.copy(color = AetherInk.Grey, fontSize = 13.sp)
                            } else {
                                AetherType.MonoMeta.copy(color = AetherInk.OffWhite, fontSize = 12.sp)
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (!isHome) {
                            IconButton(
                                onClick = onBookmarkPage,
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BookmarkBorder,
                                    contentDescription = "Bookmark",
                                    tint = AetherInk.Grey,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                // Stream Sniffer Pill when media/downloadables detected
                if (detectedMediaCount > 0 && !isEditing && !isHome) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .testTag("stream_sniffer_button")
                            .height(40.dp)
                            .clip(AetherCorners.Pill)
                            .background(AetherInk.Coal)
                            .border(1.dp, AetherInk.Teal.copy(alpha = 0.55f), AetherCorners.Pill)
                            .clickable { onOpenStreamSniffer() }
                            .padding(horizontal = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.DownloadForOffline,
                            contentDescription = "Detected media streams",
                            tint = AetherInk.Teal,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "$detectedMediaCount",
                            style = AetherType.MonoMeta.copy(
                                fontWeight = FontWeight.Bold,
                                color = AetherInk.Teal
                            )
                        )
                    }
                }

                // Cancel Edit / Reload / Stop
                if (isEditing) {
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(
                        onClick = {
                            isEditing = false
                            focusManager.clearFocus()
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cancel",
                            tint = AetherInk.Grey,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else if (!isHome) {
                    Spacer(modifier = Modifier.width(2.dp))
                    IconButton(
                        onClick = { if (isLoading) onStopLoading() else onReload() },
                        modifier = Modifier
                            .testTag("reload_button")
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isLoading) Icons.Default.Close else Icons.Default.Refresh,
                            contentDescription = if (isLoading) "Stop" else "Reload",
                            tint = AetherInk.Grey,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isLoading && !isHome,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = AetherInk.White,
                    trackColor = AetherInk.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.5.dp)
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(AetherInk.Hairline)
            )
        }
    }
}
