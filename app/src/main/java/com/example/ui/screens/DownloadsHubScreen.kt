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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.downloads.backend.DownloadEngineState
import com.example.downloads.backend.NetworkAdapterType
import com.example.downloads.backend.NetworkAdapterInfo
import com.example.downloads.backend.ProbeResult
import com.example.downloads.backend.UrlProber
import com.example.downloads.data.DownloadItem
import com.example.downloads.data.DownloadStatus
import com.example.downloads.util.ByteFormatter
import com.example.ui.components.AetherCard
import com.example.ui.components.AetherChunkMatrixCanvas
import com.example.ui.components.AetherCorners
import com.example.ui.components.AetherFileBadge
import com.example.ui.components.AetherInsetBox
import com.example.ui.components.AetherNetworkDot
import com.example.ui.components.AetherPillButton
import com.example.ui.components.AetherPillToggle
import com.example.ui.components.AetherSpeedMergerCanvas
import com.example.ui.components.AetherStatBar
import com.example.ui.components.AetherThroughputChartCanvas
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType
import com.example.viewmodel.DownloadViewMode
import kotlinx.coroutines.delay

@Composable
fun DownloadsHubScreen(
    viewMode: DownloadViewMode,
    detailTab: Int,
    downloadState: DownloadEngineState,
    networkStates: Map<NetworkAdapterType, NetworkAdapterInfo>,
    isWifiEnabled: Boolean,
    isCellularEnabled: Boolean,
    speedUnit: String,
    onBackToBrowser: () -> Unit,
    onChangeViewMode: (DownloadViewMode) -> Unit,
    onChangeDetailTab: (Int) -> Unit,
    onStartManualDownload: (String, String, Long, Boolean, Uri?, String) -> Unit,
    onTogglePause: () -> Unit,
    onCancelActive: () -> Unit,
    onStartQueued: (String) -> Unit,
    onRemoveQueued: (String) -> Unit,
    onDeleteItem: (DownloadItem) -> Unit,
    onOpenFile: (DownloadItem) -> Unit,
    onToggleWifi: () -> Unit,
    onToggleCellular: () -> Unit,
    onToggleSpeedUnit: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        when (viewMode) {
            DownloadViewMode.ADD, DownloadViewMode.DETAIL -> onChangeViewMode(DownloadViewMode.QUEUE)
            DownloadViewMode.QUEUE -> onBackToBrowser()
        }
    }

    val isWifiConnected = networkStates[NetworkAdapterType.WIFI]?.isConnected == true
    val isCellularConnected = networkStates[NetworkAdapterType.CELLULAR]?.isConnected == true

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AetherInk.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        when (viewMode) {
            DownloadViewMode.QUEUE -> {
                DownloadsQueueView(
                    downloadState = downloadState,
                    isWifiConnected = isWifiConnected,
                    isCellularConnected = isCellularConnected,
                    isWifiEnabled = isWifiEnabled,
                    isCellularEnabled = isCellularEnabled,
                    speedUnit = speedUnit,
                    onBackToBrowser = onBackToBrowser,
                    onOpenAdd = { onChangeViewMode(DownloadViewMode.ADD) },
                    onOpenDetail = { onChangeViewMode(DownloadViewMode.DETAIL) },
                    onTogglePause = onTogglePause,
                    onCancelActive = onCancelActive,
                    onStartQueued = onStartQueued,
                    onRemoveQueued = onRemoveQueued,
                    onDeleteItem = onDeleteItem,
                    onOpenFile = onOpenFile
                )
            }

            DownloadViewMode.ADD -> {
                AddDownloadView(
                    isWifiConnected = isWifiConnected,
                    isCellularConnected = isCellularConnected,
                    onBack = { onChangeViewMode(DownloadViewMode.QUEUE) },
                    onStartDownload = onStartManualDownload
                )
            }

            DownloadViewMode.DETAIL -> {
                DownloadDetailView(
                    activeTab = detailTab,
                    downloadState = downloadState,
                    networkStates = networkStates,
                    isWifiEnabled = isWifiEnabled,
                    isCellularEnabled = isCellularEnabled,
                    speedUnit = speedUnit,
                    onSelectTab = onChangeDetailTab,
                    onBack = { onChangeViewMode(DownloadViewMode.QUEUE) },
                    onTogglePause = onTogglePause,
                    onCancelActive = onCancelActive,
                    onToggleWifi = onToggleWifi,
                    onToggleCellular = onToggleCellular,
                    onToggleSpeedUnit = onToggleSpeedUnit
                )
            }
        }
    }
}

@Composable
private fun DownloadsQueueView(
    downloadState: DownloadEngineState,
    isWifiConnected: Boolean,
    isCellularConnected: Boolean,
    isWifiEnabled: Boolean,
    isCellularEnabled: Boolean,
    speedUnit: String,
    onBackToBrowser: () -> Unit,
    onOpenAdd: () -> Unit,
    onOpenDetail: () -> Unit,
    onTogglePause: () -> Unit,
    onCancelActive: () -> Unit,
    onStartQueued: (String) -> Unit,
    onRemoveQueued: (String) -> Unit,
    onDeleteItem: (DownloadItem) -> Unit,
    onOpenFile: (DownloadItem) -> Unit
) {
    var showCancelConfirm by remember { mutableStateOf(false) }

    val activeItem = downloadState.activeItem
    val isLive = activeItem != null && (downloadState.isDownloading || activeItem.status == DownloadStatus.PAUSED)
    val totalSpeed = downloadState.wifiSpeedMBps + downloadState.cellularSpeedMBps

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBackToBrowser) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to browser",
                            tint = AetherInk.White
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column {
                        Text(text = "Downloads", style = AetherType.Display)
                        Text(
                            text = "Sonu-Merger multi-network engine",
                            style = AetherType.Aside.copy(fontSize = 12.5.sp)
                        )
                    }
                }

                // Active Network Pills
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isWifiConnected && isWifiEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(AetherCorners.Pill)
                                .background(AetherInk.Charcoal)
                                .border(1.dp, AetherInk.BraveFlame.copy(alpha = 0.5f), AetherCorners.Pill)
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            AetherNetworkDot(color = AetherInk.BraveFlame, size = 6.dp, hasHalo = false)
                            Text("WI-FI", style = AetherType.MonoMeta.copy(fontSize = 10.sp, color = AetherInk.OffWhite))
                        }
                    }
                    if (isCellularConnected && isCellularEnabled) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier
                                .clip(AetherCorners.Pill)
                                .background(AetherInk.Charcoal)
                                .border(1.dp, AetherInk.Edge, AetherCorners.Pill)
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            AetherNetworkDot(color = AetherInk.White, size = 6.dp, hasHalo = false)
                            Text("CELL", style = AetherType.MonoMeta.copy(fontSize = 10.sp, color = AetherInk.OffWhite))
                        }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AetherInk.Hairline))

            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Active / Paused Transfer Card
                if (isLive && activeItem != null) {
                    item(key = "active_${activeItem.id}") {
                        val progress = if (activeItem.totalBytes > 0) {
                            (activeItem.downloadedBytes.toFloat() / activeItem.totalBytes).coerceIn(0f, 1f)
                        } else 0f
                        val pct = (progress * 100).toInt()
                        val isPaused = downloadState.isPaused || activeItem.status == DownloadStatus.PAUSED

                        AetherCard(
                            litRim = !isPaused,
                            modifier = Modifier
                                .testTag("active_download_card")
                                .clickable { onOpenDetail() }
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
                                    AetherFileBadge(
                                        extension = activeItem.fileExtension,
                                        accent = if (isPaused) AetherInk.Grey else AetherInk.BraveFlame
                                    )
                                    Text(
                                        text = activeItem.fileName,
                                        style = AetherType.TitleSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    IconButton(
                                        onClick = onTogglePause,
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(AetherInk.Coal)
                                            .border(1.dp, AetherInk.Edge, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                            contentDescription = if (isPaused) "Resume" else "Pause",
                                            tint = AetherInk.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { showCancelConfirm = true },
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(AetherInk.Coal)
                                            .border(1.dp, AetherInk.Hairline, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Cancel",
                                            tint = AetherInk.Signal,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            // Progress bar
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(AetherCorners.Pill)
                                    .background(AetherInk.Track)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .fillMaxHeight()
                                        .clip(AetherCorners.Pill)
                                        .background(if (isPaused) AetherInk.Dim else AetherInk.BraveFlame)
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                val statusStr = when {
                                    isPaused -> "Paused"
                                    downloadState.statusMessage != null -> downloadState.statusMessage
                                    downloadState.etaSeconds > 0 -> ByteFormatter.formatEta(downloadState.etaSeconds)
                                    else -> "Merging streams"
                                }
                                Text(
                                    text = "${ByteFormatter.formatProgress(activeItem.downloadedBytes, activeItem.totalBytes)} · $statusStr",
                                    style = AetherType.MonoMeta,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = if (isPaused) "$pct%" else "${ByteFormatter.formatSpeedText(totalSpeed, speedUnit)} · $pct%",
                                    style = AetherType.MonoMeta.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isPaused) AetherInk.Grey else AetherInk.White
                                    )
                                )
                            }

                            Text(
                                text = "TAP FOR CHUNKS, NETWORKS & THROUGHPUT ANALYTICS →",
                                style = AetherType.Label.copy(fontSize = 9.5.sp, color = AetherInk.Dim)
                            )
                        }
                    }
                }

                // Queued Items
                if (downloadState.queue.isNotEmpty()) {
                    item {
                        Text("QUEUED", style = AetherType.Label.copy(color = AetherInk.Dim))
                    }
                    items(downloadState.queue, key = { "q_${it.id}" }) { item ->
                        AetherCard(padding = 14.dp) {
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
                                    AetherFileBadge(extension = item.fileExtension, accent = AetherInk.Amber)
                                    Column {
                                        Text(
                                            text = item.fileName,
                                            style = AetherType.TitleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${ByteFormatter.formatBytes(item.totalBytes)} · Queued",
                                            style = AetherType.MonoMeta
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AetherPillButton(
                                        text = "Start",
                                        onClick = { onStartQueued(item.id) },
                                        height = 32.dp
                                    )
                                    IconButton(
                                        onClick = { onRemoveQueued(item.id) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = AetherInk.Grey, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Completed Items
                if (downloadState.finished.isNotEmpty()) {
                    item {
                        Text("COMPLETED", style = AetherType.Label.copy(color = AetherInk.Dim))
                    }
                    items(downloadState.finished, key = { "fin_${it.id}" }) { item ->
                        AetherCard(
                            padding = 14.dp,
                            modifier = Modifier.clickable { onOpenFile(item) }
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
                                    AetherFileBadge(extension = item.fileExtension, accent = AetherInk.Teal)
                                    Column {
                                        Text(
                                            text = item.fileName,
                                            style = AetherType.TitleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${ByteFormatter.formatBytes(item.totalBytes)} · ${item.destinationPath}",
                                            style = AetherType.MonoMeta,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AetherPillButton(
                                        text = "Open",
                                        onClick = { onOpenFile(item) },
                                        lit = true,
                                        accentColor = AetherInk.Teal,
                                        height = 32.dp
                                    )
                                    IconButton(
                                        onClick = { onDeleteItem(item) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(Icons.Default.Close, contentDescription = "Delete", tint = AetherInk.Grey, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Empty State
                if (!isLive && downloadState.queue.isEmpty() && downloadState.finished.isEmpty()) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 96.dp)
                        ) {
                            Text("No active transfers", style = AetherType.Display)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Paste a direct link, magnet URI, or pick a .torrent file to merge Wi-Fi and Cellular streams.",
                                style = AetherType.Meta.copy(textAlign = TextAlign.Center),
                                modifier = Modifier.padding(horizontal = 24.dp)
                            )
                            Spacer(modifier = Modifier.height(22.dp))
                            AetherPillButton(
                                text = "Add Download",
                                onClick = onOpenAdd,
                                lit = true
                            )
                        }
                    }
                }
            }
        }

        // Floating AETHER Add Pill Button
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 22.dp)
                .size(56.dp)
                .clip(CircleShape)
                .background(AetherInk.White)
                .clickable { onOpenAdd() }
                .testTag("add_download_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "New download",
                tint = AetherInk.Black,
                modifier = Modifier.size(26.dp)
            )
        }
    }

    if (showCancelConfirm) {
        AlertDialog(
            onDismissRequest = { showCancelConfirm = false },
            containerColor = AetherInk.Charcoal,
            titleContentColor = AetherInk.White,
            textContentColor = AetherInk.Grey,
            title = { Text("Cancel Transfer", style = AetherType.Title) },
            text = {
                Text(
                    "Remove ${activeItem?.fileName ?: "this download"} and delete partial chunks from disk?",
                    style = AetherType.Body
                )
            },
            confirmButton = {
                AetherPillButton(
                    text = "Cancel Download",
                    onClick = {
                        showCancelConfirm = false
                        onCancelActive()
                    },
                    lit = true,
                    accentColor = AetherInk.Signal,
                    height = 38.dp
                )
            },
            dismissButton = {
                AetherPillButton(
                    text = "Keep",
                    onClick = { showCancelConfirm = false },
                    height = 38.dp
                )
            }
        )
    }
}

@Composable
private fun AddDownloadView(
    isWifiConnected: Boolean,
    isCellularConnected: Boolean,
    onBack: () -> Unit,
    onStartDownload: (String, String, Long, Boolean, Uri?, String) -> Unit
) {
    val context = LocalContext.current
    var urlInput by remember { mutableStateOf("") }
    var probeResult by remember { mutableStateOf<ProbeResult?>(null) }
    var isProbing by remember { mutableStateOf(false) }
    var selectedFolderUri by remember { mutableStateOf<Uri?>(null) }
    var savePath by remember { mutableStateOf("Downloads/SonuMerger/") }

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
            selectedFolderUri = uri
            val clean = uri.lastPathSegment?.substringAfterLast(':')?.substringAfterLast('/')
                ?.ifBlank { "Downloads" } ?: "Downloads"
            savePath = "$clean/"
        }
    }

    val torrentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            urlInput = uri.toString()
        }
    }

    LaunchedEffect(urlInput) {
        val trimmed = urlInput.trim()
        if (trimmed.isBlank()) {
            probeResult = null
            isProbing = false
            return@LaunchedEffect
        }
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://") || UrlProber.isTorrentUrl(trimmed)) {
            isProbing = true
            delay(450)
            probeResult = UrlProber.probe(trimmed, context = context)
            isProbing = false
        } else {
            probeResult = null
            isProbing = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AetherInk.White)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text("New Transfer", style = AetherType.Display)
                Text("HTTP/HTTPS · Magnet · .torrent", style = AetherType.Aside.copy(fontSize = 12.5.sp))
            }
        }

        AetherCard(litRim = true) {
            Text("SOURCE URL OR MAGNET", style = AetherType.Label)
            AetherInsetBox(padding = 14.dp) {
                BasicTextField(
                    value = urlInput,
                    onValueChange = { urlInput = it },
                    singleLine = true,
                    textStyle = AetherType.MonoValue.copy(color = AetherInk.White),
                    cursorBrush = SolidColor(AetherInk.White),
                    decorationBox = { inner ->
                        if (urlInput.isEmpty()) {
                            Text(
                                "https://... or magnet:?xt=urn:btih:...",
                                style = AetherType.MonoMeta.copy(color = AetherInk.Dim)
                            )
                        }
                        inner()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_download_url_input")
                )
            }

            // Probe Preview
            when {
                isProbing -> {
                    Text("Probing target & resolving headers...", style = AetherType.MonoMeta.copy(color = AetherInk.Amber))
                }
                probeResult != null -> {
                    val p = probeResult!!
                    if (!p.isSuccess || !p.isDownloadable) {
                        Text(
                            text = p.validationWarning ?: p.errorMessage ?: "Target is not directly downloadable",
                            style = AetherType.Meta.copy(color = AetherInk.Signal)
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AetherFileBadge(extension = p.fileExtension, accent = AetherInk.Teal)
                            Column {
                                Text(p.fileName, style = AetherType.TitleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                val sizeStr = if (p.totalBytes > 0) ByteFormatter.formatBytes(p.totalBytes) else "Stream"
                                val modeStr = if (p.isResumable) "Multi-chunk resumable" else "Single-stream"
                                Text("$sizeStr · $modeStr", style = AetherType.MonoMeta.copy(color = AetherInk.Teal))
                            }
                        }
                    }
                }
            }
        }

        AetherCard {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Torrent File", style = AetherType.TitleSmall)
                    Text("Load local .torrent metadata", style = AetherType.Meta)
                }
                AetherPillButton(
                    text = "Pick .torrent",
                    onClick = { torrentPicker.launch("*/*") },
                    height = 36.dp
                )
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AetherInk.Hairline))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Destination", style = AetherType.TitleSmall)
                    Text(savePath, style = AetherType.MonoMeta, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                AetherPillButton(
                    text = "Folder",
                    onClick = { folderPicker.launch(null) },
                    height = 36.dp
                )
            }

            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(AetherInk.Hairline))

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Available Adapters", style = AetherType.TitleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isWifiConnected) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            AetherNetworkDot(AetherInk.BraveFlame, size = 6.dp, hasHalo = false)
                            Text("Wi-Fi", style = AetherType.MonoMeta)
                        }
                    }
                    if (isCellularConnected) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            AetherNetworkDot(AetherInk.White, size = 6.dp, hasHalo = false)
                            Text("Cellular", style = AetherType.MonoMeta)
                        }
                    }
                    if (!isWifiConnected && !isCellularConnected) {
                        Text("Offline", style = AetherType.MonoMeta.copy(color = AetherInk.Dim))
                    }
                }
            }
        }

        val readyProbe = probeResult?.takeIf { it.isSuccess && it.isDownloadable }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AetherPillButton(
                text = "Cancel",
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )
            AetherPillButton(
                text = if (isProbing) "Probing..." else "Start Merge",
                onClick = {
                    val p = readyProbe ?: return@AetherPillButton
                    onStartDownload(
                        p.url.ifBlank { urlInput.trim() },
                        p.fileName,
                        p.totalBytes,
                        p.isResumable,
                        selectedFolderUri,
                        savePath
                    )
                },
                lit = true,
                enabled = readyProbe != null && !isProbing,
                modifier = Modifier.weight(1.4f)
            )
        }
    }
}

@Composable
private fun DownloadDetailView(
    activeTab: Int,
    downloadState: DownloadEngineState,
    networkStates: Map<NetworkAdapterType, NetworkAdapterInfo>,
    isWifiEnabled: Boolean,
    isCellularEnabled: Boolean,
    speedUnit: String,
    onSelectTab: (Int) -> Unit,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onCancelActive: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleCellular: () -> Unit,
    onToggleSpeedUnit: (String) -> Unit
) {
    val activeItem = downloadState.activeItem
    val isWifiConnected = networkStates[NetworkAdapterType.WIFI]?.isConnected == true
    val isCellularConnected = networkStates[NetworkAdapterType.CELLULAR]?.isConnected == true
    val wifiIface = networkStates[NetworkAdapterType.WIFI]?.interfaceName ?: "wlan0"
    val cellIface = networkStates[NetworkAdapterType.CELLULAR]?.interfaceName ?: "rmnet0"
    val totalSpeedMBps = downloadState.wifiSpeedMBps + downloadState.cellularSpeedMBps
    val isPaused = downloadState.isPaused || activeItem?.status == DownloadStatus.PAUSED

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AetherInk.White)
                }
                Column {
                    Text(
                        text = activeItem?.fileName ?: "Active Transfer",
                        style = AetherType.TitleSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "SONU-MERGER TELEMETRY",
                        style = AetherType.Label.copy(fontSize = 9.5.sp, color = AetherInk.Dim)
                    )
                }
            }

            // Unit toggle pill (MB/s vs Mbps)
            Box(
                modifier = Modifier
                    .clip(AetherCorners.Pill)
                    .background(AetherInk.Charcoal)
                    .border(1.dp, AetherInk.Hairline, AetherCorners.Pill)
                    .clickable {
                        onToggleSpeedUnit(if (speedUnit == "MB/s") "Mbps" else "MB/s")
                    }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(speedUnit, style = AetherType.MonoMeta.copy(color = AetherInk.White))
            }
        }

        // 4 Segmented Tabs (Overview | Networks | Chunks | Throughput)
        val tabs = listOf("Overview", "Networks", "Chunks", "Throughput")
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
        ) {
            tabs.forEachIndexed { idx, title ->
                val selected = activeTab == idx
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(AetherCorners.Pill)
                        .background(if (selected) AetherInk.White else AetherInk.Charcoal)
                        .border(1.dp, if (selected) AetherInk.White else AetherInk.Hairline, AetherCorners.Pill)
                        .clickable { onSelectTab(idx) }
                ) {
                    Text(
                        text = title,
                        style = AetherType.Label.copy(
                            fontSize = 10.sp,
                            letterSpacing = 0.04.em,
                            color = if (selected) AetherInk.Black else AetherInk.Grey
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            when (activeTab) {
                0 -> {
                    // OVERVIEW TAB
                    AetherCard(litRim = !isPaused) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("MERGED THROUGHPUT", style = AetherType.Label)
                            val fmt = ByteFormatter.formatSpeed(totalSpeedMBps, speedUnit)
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(fmt.value, style = AetherType.MonoHero)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    fmt.unit,
                                    style = AetherType.MonoMeta.copy(color = AetherInk.Grey),
                                    modifier = Modifier.padding(bottom = 5.dp)
                                )
                            }
                        }

                        AetherSpeedMergerCanvas(
                            wifiSpeedMBps = downloadState.wifiSpeedMBps,
                            cellularSpeedMBps = downloadState.cellularSpeedMBps,
                            wifiStreams = downloadState.wifiStreams,
                            cellularStreams = downloadState.cellularStreams,
                            isWifiConnected = isWifiConnected,
                            isCellularConnected = isCellularConnected,
                            isWifiActive = isWifiEnabled,
                            isCellularActive = isCellularEnabled,
                            isPaused = isPaused,
                            unitMode = speedUnit
                        )

                        AetherThroughputChartCanvas(history = downloadState.throughputHistory)
                    }

                    if (activeItem != null) {
                        val progress = if (activeItem.totalBytes > 0) {
                            (activeItem.downloadedBytes.toFloat() / activeItem.totalBytes).coerceIn(0f, 1f)
                        } else 0f

                        AetherCard {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("TRANSFER PROGRESS", style = AetherType.Label)
                                Text("${(progress * 100).toInt()}%", style = AetherType.MonoValue)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(AetherCorners.Pill)
                                    .background(AetherInk.Track)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .fillMaxHeight()
                                        .clip(AetherCorners.Pill)
                                        .background(AetherInk.BraveFlame)
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    ByteFormatter.formatProgress(activeItem.downloadedBytes, activeItem.totalBytes),
                                    style = AetherType.MonoMeta
                                )
                                val eta = if (isPaused) "Paused" else ByteFormatter.formatEta(downloadState.etaSeconds)
                                Text(eta, style = AetherType.MonoMeta.copy(color = AetherInk.OffWhite))
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AetherPillButton(
                            text = if (isPaused) "Resume" else "Pause",
                            onClick = onTogglePause,
                            lit = true,
                            modifier = Modifier.weight(1f)
                        )
                        AetherPillButton(
                            text = "Cancel",
                            onClick = onCancelActive,
                            accentColor = AetherInk.Signal,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                1 -> {
                    // NETWORKS TAB
                    AetherCard {
                        Text("BONDED ADAPTERS", style = AetherType.Label)

                        if (isWifiConnected) {
                            AetherInsetBox {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AetherNetworkDot(if (isWifiEnabled) AetherInk.BraveFlame else AetherInk.Dim)
                                        Column {
                                            Text("Wi-Fi", style = AetherType.TitleSmall)
                                            Text(
                                                "$wifiIface · ${downloadState.wifiStreams} streams",
                                                style = AetherType.MonoMeta
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (isWifiEnabled) ByteFormatter.formatSpeedText(downloadState.wifiSpeedMBps, speedUnit) else "OFF",
                                            style = AetherType.MonoValue.copy(
                                                color = if (isWifiEnabled) AetherInk.BraveFlame else AetherInk.Dim
                                            )
                                        )
                                        AetherPillToggle(
                                            checked = isWifiEnabled,
                                            onCheckedChange = { onToggleWifi() },
                                            label = "Wi-Fi bonding",
                                            activeTrackColor = AetherInk.BraveFlame
                                        )
                                    }
                                }
                            }
                        }

                        if (isCellularConnected) {
                            AetherInsetBox {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        AetherNetworkDot(if (isCellularEnabled) AetherInk.White else AetherInk.Dim)
                                        Column {
                                            Text("Cellular", style = AetherType.TitleSmall)
                                            Text(
                                                "$cellIface · ${downloadState.cellularStreams} streams",
                                                style = AetherType.MonoMeta
                                            )
                                        }
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = if (isCellularEnabled) ByteFormatter.formatSpeedText(downloadState.cellularSpeedMBps, speedUnit) else "OFF",
                                            style = AetherType.MonoValue.copy(
                                                color = if (isCellularEnabled) AetherInk.White else AetherInk.Dim
                                            )
                                        )
                                        AetherPillToggle(
                                            checked = isCellularEnabled,
                                            onCheckedChange = { onToggleCellular() },
                                            label = "Cellular bonding"
                                        )
                                    }
                                }
                            }
                        }

                        if (!isWifiConnected && !isCellularConnected) {
                            Text("No active network adapters detected.", style = AetherType.Meta)
                        }
                    }
                }

                2 -> {
                    // CHUNKS TAB
                    val totalChunks = downloadState.totalChunks.coerceAtLeast(1)
                    val completed = downloadState.completedChunks.coerceIn(0, totalChunks)
                    val remaining = (totalChunks - completed).coerceAtLeast(0)

                    AetherCard {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("SEGMENT MATRIX", style = AetherType.Label)
                            Text("$completed / $totalChunks chunks", style = AetherType.MonoMeta)
                        }
                        AetherInsetBox {
                            AetherChunkMatrixCanvas(
                                completedChunks = completed,
                                cellularActive = isCellularEnabled && isCellularConnected,
                                isPaused = isPaused,
                                totalChunks = totalChunks,
                                cols = 12
                            )
                        }
                        AetherStatBar(
                            stats = listOf(
                                Triple("Completed", "$completed", AetherInk.Teal),
                                Triple("Streams", "${downloadState.wifiStreams + downloadState.cellularStreams}", AetherInk.BraveFlame),
                                Triple("Remaining", "$remaining", AetherInk.OffWhite)
                            )
                        )
                    }
                }

                3 -> {
                    // THROUGHPUT TAB
                    val history = downloadState.throughputHistory
                    val avg = if (history.isNotEmpty()) history.average().toFloat() else 0f
                    val peak = history.maxOrNull() ?: 0f

                    AetherCard {
                        Text("60S WAVEFORM", style = AetherType.Label)
                        AetherThroughputChartCanvas(history = history)
                        AetherStatBar(
                            stats = listOf(
                                Triple("Current", ByteFormatter.formatSpeedText(totalSpeedMBps, speedUnit), AetherInk.BraveFlame),
                                Triple("Average", ByteFormatter.formatSpeedText(avg, speedUnit), AetherInk.OffWhite),
                                Triple("Peak", ByteFormatter.formatSpeedText(peak, speedUnit), AetherInk.Teal)
                            )
                        )
                    }

                    val wifiShare = if (totalSpeedMBps > 0.01f) (downloadState.wifiSpeedMBps / totalSpeedMBps).coerceIn(0f, 1f) else 0f
                    val cellShare = if (totalSpeedMBps > 0.01f) (downloadState.cellularSpeedMBps / totalSpeedMBps).coerceIn(0f, 1f) else 0f

                    AetherCard {
                        Text("ADAPTER SPLIT", style = AetherType.Label)
                        SplitBarRow("Wi-Fi", ByteFormatter.formatSpeedText(downloadState.wifiSpeedMBps, speedUnit), wifiShare, AetherInk.BraveFlame)
                        SplitBarRow("Cellular", ByteFormatter.formatSpeedText(downloadState.cellularSpeedMBps, speedUnit), cellShare, AetherInk.White)
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SplitBarRow(
    name: String,
    speed: String,
    ratio: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(name, style = AetherType.TitleSmall)
            Text("$speed · ${(ratio * 100).toInt()}%", style = AetherType.MonoMeta.copy(color = color))
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(AetherCorners.Pill)
                .background(AetherInk.Track)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .clip(AetherCorners.Pill)
                    .background(color)
            )
        }
    }
}
