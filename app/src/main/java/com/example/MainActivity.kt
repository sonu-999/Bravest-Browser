package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.browser.BraveWebView
import com.example.model.ActiveScreen
import com.example.ui.components.BraveBottomBar
import com.example.ui.components.BraveDashboard
import com.example.ui.components.BraveTopBar
import com.example.ui.components.AetherCorners
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.BookmarksScreen
import com.example.ui.screens.DownloadDetectedDialog
import com.example.ui.screens.DownloadsHubScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShieldsBottomSheet
import com.example.ui.screens.StreamSnifferSheet
import com.example.ui.screens.TabsSwitcherScreen
import com.example.ui.theme.AetherInk
import com.example.ui.theme.AetherType
import com.example.ui.theme.BraveTheme
import com.example.viewmodel.BrowserViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {

    private val viewModel: BrowserViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )
        handleIncomingIntent(intent)

        setContent {
            BraveTheme {
                BraveAetherApp(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        val dataUrl = intent?.dataString ?: return
        if (dataUrl.startsWith("http://") ||
            dataUrl.startsWith("https://") ||
            dataUrl.startsWith("magnet:", ignoreCase = true)
        ) {
            viewModel.openUrl(dataUrl)
        }
    }
}

@Composable
private fun BraveAetherApp(viewModel: BrowserViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var currentWebView by remember(uiState.activeTabId) { mutableStateOf<WebView?>(null) }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(uiState.statusMessage) {
        if (uiState.statusMessage != null) {
            delay(2600)
            viewModel.dismissStatusMessage()
        }
    }

    val activeTab = uiState.activeTab

    BackHandler(
        enabled = uiState.activeScreen == ActiveScreen.BROWSER &&
            activeTab != null &&
            (activeTab.canGoBack || activeTab.url.isNotBlank())
    ) {
        val webView = currentWebView
        if (webView != null && webView.canGoBack()) {
            webView.goBack()
        } else {
            viewModel.goHome()
        }
    }

    LiquidGlassBackground(
        modifier = Modifier.fillMaxSize()
    ) {
        when (uiState.activeScreen) {
            ActiveScreen.BROWSER -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(AetherInk.Black)
                        .imePadding()
                ) {
                    BraveTopBar(
                        tab = activeTab,
                        detectedMediaCount = uiState.detectedPageMedia.size,
                        onSearchOrNavigate = { query -> viewModel.loadQueryOrUrl(query) },
                        onReload = { currentWebView?.reload() },
                        onStopLoading = { currentWebView?.stopLoading() },
                        onOpenShields = { viewModel.setShowShieldsSheet(true) },
                        onOpenStreamSniffer = { viewModel.setShowStreamSnifferSheet(true) },
                        onBookmarkPage = { viewModel.addBookmarkForActiveTab() },
                        modifier = Modifier.statusBarsPadding()
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(AetherInk.Black)
                    ) {
                        if (activeTab == null || activeTab.url.isBlank()) {
                            BraveDashboard(
                                isPrivate = activeTab?.isPrivate == true,
                                stats = uiState.braveStats,
                                topSites = uiState.topSites,
                                searchEngine = uiState.searchEngine,
                                downloadState = uiState.downloadState,
                                onNavigate = { query -> viewModel.loadQueryOrUrl(query) },
                                onOpenDownloads = { viewModel.setScreen(ActiveScreen.DOWNLOADS) }
                            )
                        } else {
                            BraveWebView(
                                tab = activeTab,
                                isDesktopMode = uiState.isDesktopMode,
                                adBlocker = viewModel.adBlocker,
                                onPageStarted = { url -> viewModel.onPageStarted(activeTab.id, url) },
                                onPageFinished = { url, title, canBack, canForward ->
                                    viewModel.onPageFinished(activeTab.id, url, title, canBack, canForward)
                                },
                                onProgressChanged = { progress -> viewModel.onProgressChanged(activeTab.id, progress) },
                                onTrackerBlocked = { viewModel.recordTrackerBlocked(activeTab.id) },
                                onDownloadDetected = { url, ua, cd, mime, len, cookies, referer ->
                                    viewModel.onDownloadDetected(url, ua, cd, mime, len, cookies, referer)
                                },
                                onMagnetOrTorrent = { magnetUrl -> viewModel.onMagnetOrTorrentDetected(magnetUrl) },
                                onMediaFound = { items -> viewModel.onPageMediaFound(items) },
                                webViewInstanceHolder = { webView -> currentWebView = webView }
                            )
                        }
                    }

                    BraveBottomBar(
                        tab = activeTab,
                        tabCount = if (uiState.isPrivateTabsMode) uiState.privateTabs.size.coerceAtLeast(1) else uiState.regularTabs.size.coerceAtLeast(1),
                        isDesktopMode = uiState.isDesktopMode,
                        isDownloadActive = uiState.downloadState.isDownloading,
                        activeDownloadsCount = uiState.downloadState.queue.size + if (uiState.downloadState.activeItem != null) 1 else 0,
                        onBack = {
                            val wv = currentWebView
                            if (wv != null && wv.canGoBack()) {
                                wv.goBack()
                            } else {
                                viewModel.goHome()
                            }
                        },
                        onForward = {
                            val wv = currentWebView
                            if (wv != null && wv.canGoForward()) {
                                wv.goForward()
                            }
                        },
                        onHome = { viewModel.goHome() },
                        onOpenDownloads = { viewModel.setScreen(ActiveScreen.DOWNLOADS) },
                        onOpenTabs = { viewModel.setScreen(ActiveScreen.TABS) },
                        onNewTab = { isPrivate -> viewModel.createNewTab(isPrivate = isPrivate) },
                        onOpenBookmarks = { viewModel.setScreen(ActiveScreen.BOOKMARKS) },
                        onOpenHistory = { viewModel.setScreen(ActiveScreen.HISTORY) },
                        onOpenSettings = { viewModel.setScreen(ActiveScreen.SETTINGS) },
                        onOpenShields = { viewModel.setShowShieldsSheet(true) },
                        onToggleDesktopMode = { viewModel.setDesktopMode(!uiState.isDesktopMode) },
                        onShare = {
                            val shareUrl = activeTab?.url?.takeIf { it.isNotBlank() } ?: return@BraveBottomBar
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, activeTab.title)
                                putExtra(Intent.EXTRA_TEXT, shareUrl)
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share link"))
                        }
                    )
                }
            }

            ActiveScreen.TABS -> {
                TabsSwitcherScreen(
                    regularTabs = uiState.regularTabs,
                    privateTabs = uiState.privateTabs,
                    activeTabId = uiState.activeTabId,
                    isPrivateMode = uiState.isPrivateTabsMode,
                    onTogglePrivateMode = { viewModel.setPrivateTabsMode(it) },
                    onSelectTab = { viewModel.selectTab(it) },
                    onCloseTab = { viewModel.closeTab(it) },
                    onNewTab = { isPrivate -> viewModel.createNewTab(isPrivate = isPrivate) },
                    onCloseAll = { privateOnly -> viewModel.closeAllTabs(privateOnly) },
                    onBack = { viewModel.setScreen(ActiveScreen.BROWSER) }
                )
            }

            ActiveScreen.DOWNLOADS -> {
                DownloadsHubScreen(
                    viewMode = uiState.downloadViewMode,
                    detailTab = uiState.downloadDetailTab,
                    downloadState = uiState.downloadState,
                    networkStates = uiState.networkStates,
                    isWifiEnabled = uiState.isWifiEnabled,
                    isCellularEnabled = uiState.isCellularEnabled,
                    speedUnit = uiState.speedUnit,
                    onBackToBrowser = { viewModel.setScreen(ActiveScreen.BROWSER) },
                    onChangeViewMode = { viewModel.setDownloadViewMode(it) },
                    onChangeDetailTab = { viewModel.setDownloadDetailTab(it) },
                    onStartManualDownload = { url, name, bytes, resumable, treeUri, path ->
                        viewModel.startManualDownload(url, name, bytes, resumable, treeUri, path, openDetail = true)
                    },
                    onTogglePause = { viewModel.togglePauseDownload() },
                    onCancelActive = { viewModel.cancelActiveDownload() },
                    onStartQueued = { viewModel.startQueuedDownload(it) },
                    onRemoveQueued = { viewModel.removeQueuedDownload(it) },
                    onDeleteItem = { viewModel.deleteDownloadItem(it) },
                    onOpenFile = { viewModel.openDownloadedFile(it) },
                    onToggleWifi = { viewModel.toggleWifiNetwork() },
                    onToggleCellular = { viewModel.toggleCellularNetwork() },
                    onToggleSpeedUnit = { viewModel.setSpeedUnit(it) }
                )
            }

            ActiveScreen.BOOKMARKS -> {
                BookmarksScreen(
                    bookmarks = uiState.bookmarks,
                    onOpenUrl = { url -> viewModel.openUrl(url) },
                    onRemoveBookmark = { id -> viewModel.removeBookmark(id) },
                    onBack = { viewModel.setScreen(ActiveScreen.BROWSER) }
                )
            }

            ActiveScreen.HISTORY -> {
                HistoryScreen(
                    history = uiState.history,
                    onOpenUrl = { url -> viewModel.openUrl(url) },
                    onClearHistory = { viewModel.clearHistory() },
                    onBack = { viewModel.setScreen(ActiveScreen.BROWSER) }
                )
            }

            ActiveScreen.SETTINGS -> {
                SettingsScreen(
                    searchEngine = uiState.searchEngine,
                    isDesktopMode = uiState.isDesktopMode,
                    autoFetchDownloads = uiState.autoFetchDownloads,
                    onSelectSearchEngine = { viewModel.setSearchEngine(it) },
                    onToggleDesktopMode = { viewModel.setDesktopMode(it) },
                    onToggleAutoFetch = { viewModel.setAutoFetchDownloads(it) },
                    onClearHistory = { viewModel.clearHistory() },
                    onResetStats = { viewModel.resetPrivacyStats() },
                    onBack = { viewModel.setScreen(ActiveScreen.BROWSER) }
                )
            }
        }

        // Shields Modal Sheet
        if (uiState.showShieldsSheet && activeTab != null) {
            val currentHost = try {
                activeTab.url.takeIf { it.isNotBlank() }?.let { Uri.parse(it).host }
            } catch (_: Exception) { null }
            ShieldsBottomSheet(
                tab = activeTab,
                adBlockStats = uiState.adBlockStats,
                isSiteAllowlisted = viewModel.adBlocker.isSiteAllowlisted(currentHost),
                onToggleShields = { viewModel.toggleShieldsForActiveTab() },
                onUpdateConfig = { newConfig -> viewModel.updateShieldsConfig(activeTab.id, newConfig) },
                onToggleAllowlistSite = { viewModel.adBlocker.toggleSiteAllowlist(currentHost) },
                onSyncFilterLists = { viewModel.adBlocker.updateOpenSourceLists() },
                onDismiss = { viewModel.setShowShieldsSheet(false) }
            )
        }

        // Stream Sniffer Modal Sheet
        if (uiState.showStreamSnifferSheet) {
            StreamSnifferSheet(
                mediaList = uiState.detectedPageMedia,
                onSelectMedia = { media ->
                    val cookies = try {
                        CookieManager.getInstance().getCookie(media.url)
                    } catch (_: Exception) { null }
                    viewModel.selectDetectedMedia(
                        media = media,
                        cookies = cookies,
                        userAgent = currentWebView?.settings?.userAgentString,
                        referer = activeTab?.url
                    )
                },
                onDismiss = { viewModel.setShowStreamSnifferSheet(false) }
            )
        }

        // Sonu-Merger Download Intercept Dialog
        uiState.detectedDownload?.let { detected ->
            DownloadDetectedDialog(
                detected = detected,
                networkStates = uiState.networkStates,
                autoFetchEnabled = uiState.autoFetchDownloads,
                onFileNameChange = { viewModel.updateDetectedDownloadFileName(it) },
                onDestinationChange = { uri, path -> viewModel.updateDetectedDownloadDestination(uri, path) },
                onToggleAutoFetch = { viewModel.setAutoFetchDownloads(it) },
                onConfirmDownload = { viewModel.confirmDetectedDownload() },
                onDismiss = { viewModel.dismissDetectedDownload() }
            )
        }

        // Floating AETHER Status Toast Pill
        AnimatedVisibility(
            visible = uiState.statusMessage != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 86.dp, start = 20.dp, end = 20.dp)
        ) {
            uiState.statusMessage?.let { msg ->
                Box(
                    modifier = Modifier
                        .clip(AetherCorners.Pill)
                        .background(AetherInk.Charcoal)
                        .border(1.dp, AetherInk.Edge, AetherCorners.Pill)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Text(text = msg, style = AetherType.Meta.copy(color = AetherInk.White))
                }
            }
        }
    }
}
