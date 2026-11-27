package com.example.ui.components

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tab
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.BrowserTab
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType

@Composable
fun BraveBottomBar(
    tab: BrowserTab?,
    tabCount: Int,
    isDesktopMode: Boolean,
    isDownloadActive: Boolean,
    activeDownloadsCount: Int,
    onBack: () -> Unit,
    onForward: () -> Unit,
    onHome: () -> Unit,
    onOpenDownloads: () -> Unit,
    onOpenTabs: () -> Unit,
    onNewTab: (Boolean) -> Unit,
    onOpenBookmarks: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShields: () -> Unit,
    onToggleDesktopMode: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val isPrivate = tab?.isPrivate == true

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(AetherInk.Black)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(AetherInk.Hairline)
        )

        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .padding(horizontal = 8.dp)
        ) {
            // Back
            IconButton(
                onClick = onBack,
                enabled = tab?.canGoBack == true,
                modifier = Modifier.testTag("back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = if (tab?.canGoBack == true) AetherInk.White else AetherInk.Dim,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Forward
            IconButton(
                onClick = onForward,
                enabled = tab?.canGoForward == true,
                modifier = Modifier.testTag("forward_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "Forward",
                    tint = if (tab?.canGoForward == true) AetherInk.White else AetherInk.Dim,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Sonu-Merger Downloads Hub Button (replaces default browser download tab)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .testTag("downloads_nav_button")
                    .height(36.dp)
                    .clip(AetherCorners.Pill)
                    .background(
                        if (isDownloadActive) AetherInk.BraveFlame.copy(alpha = 0.16f)
                        else AetherInk.Charcoal
                    )
                    .border(
                        1.dp,
                        if (isDownloadActive) AetherInk.BraveFlame.copy(alpha = 0.65f) else AetherInk.Hairline,
                        AetherCorners.Pill
                    )
                    .clickable { onOpenDownloads() }
                    .padding(horizontal = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Sonu-Merger Downloads",
                        tint = if (isDownloadActive) AetherInk.BraveFlame else AetherInk.OffWhite,
                        modifier = Modifier.size(17.dp)
                    )
                    if (isDownloadActive || activeDownloadsCount > 0) {
                        Text(
                            text = if (isDownloadActive) "LIVE" else "$activeDownloadsCount",
                            style = AetherType.MonoMeta.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDownloadActive) AetherInk.BraveFlame else AetherInk.Grey
                            )
                        )
                    }
                }
            }

            // Tabs Counter Badge
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .testTag("tabs_button")
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(AetherInk.Charcoal)
                    .border(
                        width = 1.2.dp,
                        color = if (isPrivate) AetherInk.PrivatePurple else AetherInk.Edge,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onOpenTabs() }
            ) {
                Text(
                    text = "$tabCount",
                    style = AetherType.MonoMeta.copy(
                        fontWeight = FontWeight.Bold,
                        color = if (isPrivate) AetherInk.PrivatePurple else AetherInk.White
                    )
                )
            }

            // Overflow Menu
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = AetherInk.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    modifier = Modifier
                        .background(AetherInk.Charcoal)
                        .border(1.dp, AetherInk.Edge, RoundedCornerShape(12.dp))
                ) {
                    DropdownMenuItem(
                        text = { Text("Home", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.Home, contentDescription = null, tint = AetherInk.White, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onHome()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("New Tab", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.Tab, contentDescription = null, tint = AetherInk.OffWhite, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onNewTab(false)
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("New Private Tab", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = AetherInk.PrivatePurple, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onNewTab(true)
                        }
                    )
                    HorizontalDivider(color = AetherInk.Hairline)
                    DropdownMenuItem(
                        text = { Text("Downloads · Sonu-Merger", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.Download, contentDescription = null, tint = AetherInk.BraveFlame, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenDownloads()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Shields", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.Security, contentDescription = null, tint = AetherInk.BraveFlame, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenShields()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Bookmarks", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.BookmarkBorder, contentDescription = null, tint = AetherInk.Grey, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenBookmarks()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("History", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.History, contentDescription = null, tint = AetherInk.Grey, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenHistory()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Desktop Site", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.Computer, contentDescription = null, tint = AetherInk.Grey, modifier = Modifier.size(18.dp))
                        },
                        trailingIcon = {
                            AetherPillToggle(
                                checked = isDesktopMode,
                                onCheckedChange = {
                                    menuExpanded = false
                                    onToggleDesktopMode()
                                },
                                label = "Desktop Site"
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onToggleDesktopMode()
                        }
                    )
                    if (tab?.url?.isNotBlank() == true) {
                        DropdownMenuItem(
                            text = { Text("Share Page", style = AetherType.Body) },
                            leadingIcon = {
                                Icon(Icons.Default.Share, contentDescription = null, tint = AetherInk.Grey, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                menuExpanded = false
                                onShare()
                            }
                        )
                    }
                    HorizontalDivider(color = AetherInk.Hairline)
                    DropdownMenuItem(
                        text = { Text("Settings", style = AetherType.Body) },
                        leadingIcon = {
                            Icon(Icons.Default.Settings, contentDescription = null, tint = AetherInk.Grey, modifier = Modifier.size(18.dp))
                        },
                        onClick = {
                            menuExpanded = false
                            onOpenSettings()
                        }
                    )
                }
            }
        }
    }
}
