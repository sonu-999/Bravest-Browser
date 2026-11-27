package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.browser.AdBlockStats
import com.example.downloads.backend.NetworkAdapterType
import com.example.downloads.backend.NetworkAdapterInfo
import com.example.downloads.util.ByteFormatter
import com.example.model.AdBlockLevel
import com.example.model.Bookmark
import com.example.model.BrowserTab
import com.example.model.DetectedDownload
import com.example.model.DetectedPageMedia
import com.example.model.HistoryItem
import com.example.model.SearchEngine
import com.example.model.ShieldsConfig
import com.example.ui.components.AetherCard
import com.example.ui.components.AetherCorners
import com.example.ui.components.AetherFileBadge
import com.example.ui.components.AetherInsetBox
import com.example.ui.components.AetherNetworkDot
import com.example.ui.components.AetherPillButton
import com.example.ui.components.AetherPillToggle
import com.example.ui.components.AetherSheetGrabber
import com.example.ui.components.AetherStatBar
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShieldsBottomSheet(
    tab: BrowserTab?,
    adBlockStats: AdBlockStats,
    isSiteAllowlisted: Boolean,
    onToggleShields: () -> Unit,
    onUpdateConfig: (ShieldsConfig) -> Unit,
    onToggleAllowlistSite: () -> Unit,
    onSyncFilterLists: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val config = tab?.shieldsConfig ?: ShieldsConfig()
    val host = try {
        tab?.url?.takeIf { it.isNotBlank() }?.let { Uri.parse(it).host } ?: "Global"
    } catch (_: Exception) { "Global" }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AetherInk.Charcoal,
        shape = AetherCorners.Sheet,
        dragHandle = { AetherSheetGrabber() }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Shields", style = AetherType.Display)
                    Text(
                        text = "$host · on-device filter engine",
                        style = AetherType.Aside.copy(fontSize = 13.sp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AetherPillToggle(
                    checked = config.shieldsUp,
                    onCheckedChange = { onToggleShields() },
                    label = "Brave Shields",
                    activeTrackColor = AetherInk.BraveFlame
                )
            }

            AetherStatBar(
                stats = listOf(
                    Triple("This Page", "${tab?.trackersBlocked ?: 0}", AetherInk.BraveFlame),
                    Triple("Total Blocked", "${adBlockStats.totalBlockedCount}", AetherInk.White),
                    Triple("Filter Rules", "${adBlockStats.ruleCount}", AetherInk.Teal)
                )
            )

            if (config.shieldsUp) {
                AetherCard(containerColor = AetherInk.Coal) {
                    Text("TRACKING & AD PROTECTION", style = AetherType.Label)

                    AdBlockLevel.entries.forEach { level ->
                        val selected = config.adTrackerBlocking == level
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(AetherCorners.Small)
                                .clickable { onUpdateConfig(config.copy(adTrackerBlocking = level)) }
                                .padding(vertical = 6.dp)
                        ) {
                            Text(
                                text = level.label,
                                style = AetherType.Body.copy(
                                    color = if (selected) AetherInk.White else AetherInk.Grey,
                                    fontSize = 13.sp
                                )
                            )
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = null, tint = AetherInk.Teal, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                AetherCard(containerColor = AetherInk.Coal) {
                    Text("PRIVACY CONTROLS", style = AetherType.Label)
                    ShieldSwitchRow("Upgrade to HTTPS", config.httpsUpgrade) {
                        onUpdateConfig(config.copy(httpsUpgrade = it))
                    }
                    ShieldSwitchRow("Block Popups & Redirects", config.blockPopups) {
                        onUpdateConfig(config.copy(blockPopups = it))
                    }
                    ShieldSwitchRow("Cosmetic Element Hiding", config.cosmeticFiltering) {
                        onUpdateConfig(config.copy(cosmeticFiltering = it))
                    }
                    ShieldSwitchRow("Block Fingerprinting", config.blockFingerprinting) {
                        onUpdateConfig(config.copy(blockFingerprinting = it))
                    }
                    ShieldSwitchRow("Block 3rd-Party Cookies", config.blockThirdPartyCookies) {
                        onUpdateConfig(config.copy(blockThirdPartyCookies = it))
                    }
                    ShieldSwitchRow("Block Scripts", config.blockScripts) {
                        onUpdateConfig(config.copy(blockScripts = it))
                    }
                    if (host != "Global") {
                        ShieldSwitchRow("Allowlist $host", isSiteAllowlisted) {
                            onToggleAllowlistSite()
                        }
                    }
                }
            }

            AetherPillButton(
                text = if (adBlockStats.isUpdatingLists) "Syncing Open-Source Lists..." else "Sync EasyList & AdAway Rules",
                onClick = onSyncFilterLists,
                enabled = !adBlockStats.isUpdatingLists,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ShieldSwitchRow(
    title: String,
    checked: Boolean,
    onChanged: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text = title, style = AetherType.Body.copy(fontSize = 13.sp))
        AetherPillToggle(checked = checked, onCheckedChange = onChanged, label = title)
    }
}

@Composable
fun DownloadDetectedDialog(
    detected: DetectedDownload,
    networkStates: Map<NetworkAdapterType, NetworkAdapterInfo>,
    autoFetchEnabled: Boolean,
    onFileNameChange: (String) -> Unit,
    onDestinationChange: (Uri?, String) -> Unit,
    onToggleAutoFetch: (Boolean) -> Unit,
    onConfirmDownload: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isWifi = networkStates[NetworkAdapterType.WIFI]?.isConnected == true
    val isCell = networkStates[NetworkAdapterType.CELLULAR]?.isConnected == true

    val folderPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            } catch (_: Exception) {}
            val clean = uri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/')
                ?.ifBlank { "Downloads" } ?: "Downloads"
            onDestinationChange(uri, "$clean/")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        AetherCard(
            litRim = true,
            containerColor = AetherInk.Charcoal,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AetherFileBadge(extension = detected.fileExtension, accent = AetherInk.BraveFlame)
                    Column {
                        Text("Download Intercepted", style = AetherType.TitleSmall)
                        Text("Sonu-Merger Multi-Network", style = AetherType.MonoMeta)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = AetherInk.Grey, modifier = Modifier.size(18.dp))
                }
            }

            AetherInsetBox {
                BasicTextField(
                    value = detected.fileName,
                    onValueChange = onFileNameChange,
                    singleLine = true,
                    textStyle = AetherType.Body.copy(color = AetherInk.White),
                    cursorBrush = SolidColor(AetherInk.White),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (detected.isProbing) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CircularProgressIndicator(modifier = Modifier.size(14.dp), color = AetherInk.White, strokeWidth = 2.dp)
                        Text("Probing file size & chunks...", style = AetherType.MonoMeta)
                    }
                } else {
                    val sizeText = if (detected.totalBytes > 0) ByteFormatter.formatBytes(detected.totalBytes) else "Unknown size"
                    val modeText = if (detected.isResumable) "Multi-chunk" else "Single-stream"
                    Text("$sizeText · $modeText", style = AetherType.MonoMeta.copy(color = AetherInk.Teal))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isWifi) AetherNetworkDot(AetherInk.BraveFlame, size = 7.dp, hasHalo = false)
                    if (isCell) AetherNetworkDot(AetherInk.White, size = 7.dp, hasHalo = false)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Save to", style = AetherType.Label)
                    Text(detected.saveDisplayPath, style = AetherType.MonoMeta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                AetherPillButton(
                    text = "Folder",
                    onClick = { folderPicker.launch(null) },
                    height = 32.dp
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Auto-fetch future downloads", style = AetherType.Meta.copy(color = AetherInk.OffWhite))
                AetherPillToggle(
                    checked = autoFetchEnabled,
                    onCheckedChange = onToggleAutoFetch,
                    label = "Auto-fetch"
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                AetherPillButton(
                    text = "Cancel",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f)
                )
                AetherPillButton(
                    text = "Merge & Download",
                    onClick = onConfirmDownload,
                    lit = true,
                    accentColor = AetherInk.BraveFlame,
                    modifier = Modifier.weight(1.4f)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StreamSnifferSheet(
    mediaList: List<DetectedPageMedia>,
    onSelectMedia: (DetectedPageMedia) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AetherInk.Charcoal,
        shape = AetherCorners.Sheet,
        dragHandle = { AetherSheetGrabber() }
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp)
                .navigationBarsPadding()
        ) {
            Text("Detected Streams", style = AetherType.Display)
            Text("Tap any captured media or archive to download via Sonu-Merger.", style = AetherType.Meta)

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(mediaList) { media ->
                    AetherCard(
                        containerColor = AetherInk.Coal,
                        padding = 12.dp,
                        modifier = Modifier.clickable { onSelectMedia(media) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                AetherFileBadge(extension = media.extension, accent = AetherInk.Teal)
                                Column {
                                    Text(media.fileName, style = AetherType.TitleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${media.sourceKind} · ${media.url}", style = AetherType.MonoMeta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Icon(Icons.Default.Download, contentDescription = "Download", tint = AetherInk.Teal, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
fun TabsSwitcherScreen(
    regularTabs: List<BrowserTab>,
    privateTabs: List<BrowserTab>,
    activeTabId: String,
    isPrivateMode: Boolean,
    onTogglePrivateMode: (Boolean) -> Unit,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onNewTab: (Boolean) -> Unit,
    onCloseAll: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val visibleTabs = if (isPrivateMode) privateTabs else regularTabs

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AetherInk.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AetherInk.White)
                }
                Text("Tabs", style = AetherType.Display)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AetherPillButton(
                    text = "New",
                    onClick = { onNewTab(isPrivateMode) },
                    lit = true,
                    height = 36.dp
                )
            }
        }

        // Regular vs Private Segment
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            val regSelected = !isPrivateMode
            AetherPillButton(
                text = "Standard (${regularTabs.size})",
                onClick = { onTogglePrivateMode(false) },
                lit = regSelected,
                modifier = Modifier.weight(1f),
                height = 38.dp
            )
            AetherPillButton(
                text = "Private (${privateTabs.size})",
                onClick = { onTogglePrivateMode(true) },
                lit = !regSelected,
                accentColor = AetherInk.PrivatePurple,
                modifier = Modifier.weight(1f),
                height = 38.dp
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(visibleTabs, key = { it.id }) { tab ->
                val isCurrent = tab.id == activeTabId
                AetherCard(
                    litRim = isCurrent,
                    padding = 14.dp,
                    modifier = Modifier.clickable { onSelectTab(tab.id) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            if (tab.isPrivate) {
                                Icon(Icons.Default.VisibilityOff, contentDescription = null, tint = AetherInk.PrivatePurple, modifier = Modifier.size(16.dp))
                            }
                            Column {
                                Text(
                                    text = tab.title.ifBlank { "New Tab" },
                                    style = AetherType.TitleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tab.url.ifBlank { "Home" },
                                    style = AetherType.MonoMeta,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(onClick = { onCloseTab(tab.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Close tab", tint = AetherInk.Grey, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        if (visibleTabs.isNotEmpty()) {
            Box(modifier = Modifier.padding(16.dp)) {
                AetherPillButton(
                    text = if (isPrivateMode) "Close All Private Tabs" else "Close All Tabs",
                    onClick = { onCloseAll(isPrivateMode) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun BookmarksScreen(
    bookmarks: List<Bookmark>,
    onOpenUrl: (String) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AetherInk.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AetherInk.White)
            }
            Text("Bookmarks", style = AetherType.Display)
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AetherInk.Hairline))

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(bookmarks, key = { it.id }) { bm ->
                AetherCard(
                    padding = 14.dp,
                    modifier = Modifier.clickable { onOpenUrl(bm.url) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Bookmark, contentDescription = null, tint = AetherInk.Grey, modifier = Modifier.size(18.dp))
                            Column {
                                Text(bm.title, style = AetherType.TitleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(bm.url, style = AetherType.MonoMeta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        IconButton(onClick = { onRemoveBookmark(bm.id) }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete", tint = AetherInk.Grey, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistoryScreen(
    history: List<HistoryItem>,
    onOpenUrl: (String) -> Unit,
    onClearHistory: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AetherInk.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AetherInk.White)
                }
                Text("History", style = AetherType.Display)
            }
            if (history.isNotEmpty()) {
                AetherPillButton(
                    text = "Clear",
                    onClick = onClearHistory,
                    accentColor = AetherInk.Signal,
                    height = 34.dp
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AetherInk.Hairline))

        if (history.isEmpty()) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Text("No local history recorded", style = AetherType.Meta)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(history, key = { it.id }) { item ->
                    AetherCard(
                        padding = 14.dp,
                        modifier = Modifier.clickable { onOpenUrl(item.url) }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(Icons.Default.History, contentDescription = null, tint = AetherInk.Dim, modifier = Modifier.size(18.dp))
                            Column {
                                Text(item.title, style = AetherType.TitleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(item.url, style = AetherType.MonoMeta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    searchEngine: SearchEngine,
    isDesktopMode: Boolean,
    autoFetchDownloads: Boolean,
    onSelectSearchEngine: (SearchEngine) -> Unit,
    onToggleDesktopMode: (Boolean) -> Unit,
    onToggleAutoFetch: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    onResetStats: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AetherInk.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AetherInk.White)
            }
            Text("Settings", style = AetherType.Display)
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AetherInk.Hairline))

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            AetherCard {
                Text("SEARCH ENGINE", style = AetherType.Label)
                SearchEngine.ALL_ENGINES.forEach { engine ->
                    val selected = engine.id == searchEngine.id
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(AetherCorners.Small)
                            .clickable { onSelectSearchEngine(engine) }
                            .padding(vertical = 8.dp)
                    ) {
                        Text(
                            text = engine.name,
                            style = AetherType.Body.copy(
                                color = if (selected) AetherInk.White else AetherInk.Grey
                            )
                        )
                        if (selected) {
                            Icon(Icons.Default.Check, contentDescription = null, tint = AetherInk.Teal, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            AetherCard {
                Text("BROWSER & DOWNLOADS", style = AetherType.Label)
                ShieldSwitchRow("Request Desktop Site", isDesktopMode, onToggleDesktopMode)
                ShieldSwitchRow("Auto-Fetch Downloads (Sonu-Merger)", autoFetchDownloads, onToggleAutoFetch)
            }

            // Debloated Zero-Telemetry Status
            AetherCard(litRim = true) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.VerifiedUser, contentDescription = null, tint = AetherInk.Teal, modifier = Modifier.size(18.dp))
                    Text("ZERO TELEMETRY & DEBLOATED", style = AetherType.Label.copy(color = AetherInk.Teal))
                }
                Text(
                    text = "Permanently stripped: P3A telemetry, daily usage pings, crash reporters, Brave Rewards/Ads, Crypto Wallet, Brave News, Sponsored Images, Leo AI, Brave Talk, and VPN promos.",
                    style = AetherType.Meta.copy(color = AetherInk.Grey, lineHeight = 18.sp)
                )
            }

            AetherCard {
                Text("LOCAL DATA", style = AetherType.Label)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AetherPillButton(
                        text = "Clear History",
                        onClick = onClearHistory,
                        modifier = Modifier.weight(1f)
                    )
                    AetherPillButton(
                        text = "Reset Counters",
                        onClick = onResetStats,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
