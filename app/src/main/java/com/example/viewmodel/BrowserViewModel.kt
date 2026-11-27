package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.webkit.URLUtil
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.browser.AdBlockStats
import com.example.browser.AdBlockerEngine
import com.example.browser.ShieldsBlocker
import com.example.data.BrowserStorage
import com.example.downloads.backend.DownloadEngine
import com.example.downloads.backend.DownloadEngineState
import com.example.downloads.backend.MultiNetworkManager
import com.example.downloads.backend.NetworkAdapterType
import com.example.downloads.backend.NetworkAdapterInfo
import com.example.downloads.backend.UrlProber
import com.example.downloads.data.DownloadItem
import com.example.model.ActiveScreen
import com.example.model.Bookmark
import com.example.model.BraveStats
import com.example.model.BrowserTab
import com.example.model.DetectedDownload
import com.example.model.DetectedPageMedia
import com.example.model.HistoryItem
import com.example.model.SearchEngine
import com.example.model.ShieldsConfig
import com.example.model.TopSite
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

enum class DownloadViewMode {
    QUEUE,
    ADD,
    DETAIL
}

data class BrowserUiState(
    val tabs: List<BrowserTab> = emptyList(),
    val activeTabId: String = "",
    val activeScreen: ActiveScreen = ActiveScreen.BROWSER,
    val isPrivateTabsMode: Boolean = false,
    val showShieldsSheet: Boolean = false,
    val showStreamSnifferSheet: Boolean = false,
    val bookmarks: List<Bookmark> = emptyList(),
    val history: List<HistoryItem> = emptyList(),
    val topSites: List<TopSite> = emptyList(),
    val braveStats: BraveStats = BraveStats(),
    val adBlockStats: AdBlockStats = AdBlockStats(),
    val searchEngine: SearchEngine = SearchEngine.BRAVE_SEARCH,
    val isDesktopMode: Boolean = false,
    val autoFetchDownloads: Boolean = false,
    val inputUrl: String = "",
    val statusMessage: String? = null,
    // Sonu-Merger Integration States
    val detectedDownload: DetectedDownload? = null,
    val detectedPageMedia: List<DetectedPageMedia> = emptyList(),
    val downloadViewMode: DownloadViewMode = DownloadViewMode.QUEUE,
    val downloadDetailTab: Int = 0, // 0: Overview, 1: Networks, 2: Chunks, 3: Throughput
    val downloadState: DownloadEngineState = DownloadEngineState(),
    val networkStates: Map<NetworkAdapterType, NetworkAdapterInfo> = emptyMap(),
    val isWifiEnabled: Boolean = true,
    val isCellularEnabled: Boolean = true,
    val speedUnit: String = "MB/s"
) {
    val activeTab: BrowserTab?
        get() = tabs.firstOrNull { it.id == activeTabId } ?: tabs.firstOrNull()

    val regularTabs: List<BrowserTab>
        get() = tabs.filterNot { it.isPrivate }

    val privateTabs: List<BrowserTab>
        get() = tabs.filter { it.isPrivate }
}

class BrowserViewModel(application: Application) : AndroidViewModel(application) {

    private val storage = BrowserStorage(application)
    val adBlocker = AdBlockerEngine.getInstance(application)
    private val downloadEngine = DownloadEngine.getInstance(application)
    private val networkManager = MultiNetworkManager.getInstance(application)

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState: StateFlow<BrowserUiState> = _uiState.asStateFlow()

    init {
        val defaultTab = BrowserTab(
            id = UUID.randomUUID().toString(),
            title = "New Tab",
            url = "",
            isPrivate = false
        )

        _uiState.value = BrowserUiState(
            tabs = listOf(defaultTab),
            activeTabId = defaultTab.id,
            bookmarks = storage.getBookmarks(),
            history = storage.getHistory(),
            topSites = storage.getTopSites(),
            braveStats = storage.getBraveStats(),
            adBlockStats = adBlocker.stats.value,
            searchEngine = storage.getSearchEngine(),
            isDesktopMode = storage.isDesktopMode(),
            autoFetchDownloads = storage.isAutoFetchDownloads(),
            downloadState = downloadEngine.engineState.value,
            networkStates = networkManager.networkStates.value,
            isWifiEnabled = downloadEngine.isWifiActive(),
            isCellularEnabled = downloadEngine.isCellularActive()
        )

        networkManager.startMonitoring()

        viewModelScope.launch {
            downloadEngine.engineState.collect { dlState ->
                _uiState.update { it.copy(downloadState = dlState) }
            }
        }
        viewModelScope.launch {
            networkManager.networkStates.collect { netStates ->
                _uiState.update { it.copy(networkStates = netStates) }
            }
        }
        viewModelScope.launch {
            adBlocker.stats.collect { stats ->
                _uiState.update { it.copy(adBlockStats = stats) }
            }
        }
    }

    // --- Browser Navigation & Tabs ---

    fun openUrl(url: String) {
        if (UrlProber.isTorrentUrl(url)) {
            onMagnetOrTorrentDetected(url)
            return
        }
        val state = _uiState.value
        val active = state.activeTab ?: return
        val formatted = sanitizeUrl(url, active.shieldsConfig)

        _uiState.update { current ->
            val updatedTabs = current.tabs.map { tab ->
                if (tab.id == active.id) {
                    tab.copy(url = formatted, isLoading = true, progress = 10)
                } else tab
            }
            current.copy(
                tabs = updatedTabs,
                inputUrl = formatted,
                detectedPageMedia = emptyList(),
                activeScreen = ActiveScreen.BROWSER
            )
        }
    }

    fun goHome() {
        val active = _uiState.value.activeTab ?: return
        _uiState.update { current ->
            val updatedTabs = current.tabs.map { tab ->
                if (tab.id == active.id) {
                    tab.copy(
                        url = "",
                        title = if (tab.isPrivate) "Private Tab" else "New Tab",
                        isLoading = false,
                        progress = 0,
                        canGoBack = false,
                        canGoForward = false
                    )
                } else tab
            }
            current.copy(
                tabs = updatedTabs,
                inputUrl = "",
                detectedPageMedia = emptyList(),
                activeScreen = ActiveScreen.BROWSER
            )
        }
    }

    fun loadQueryOrUrl(queryOrUrl: String) {
        val trimmed = queryOrUrl.trim()
        if (trimmed.isEmpty()) return
        if (UrlProber.isTorrentUrl(trimmed)) {
            onMagnetOrTorrentDetected(trimmed)
            return
        }
        val state = _uiState.value
        val url = if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else if (trimmed.contains(".") && !trimmed.contains(" ") && trimmed.length > 3) {
            "https://$trimmed"
        } else {
            state.searchEngine.buildSearchUrl(trimmed)
        }
        openUrl(url)
    }

    fun createNewTab(isPrivate: Boolean = false, initialUrl: String = "") {
        val newTab = BrowserTab(
            id = UUID.randomUUID().toString(),
            title = if (initialUrl.isEmpty()) (if (isPrivate) "Private Tab" else "New Tab") else initialUrl,
            url = initialUrl,
            isPrivate = isPrivate
        )

        _uiState.update { current ->
            current.copy(
                tabs = current.tabs + newTab,
                activeTabId = newTab.id,
                activeScreen = ActiveScreen.BROWSER,
                isPrivateTabsMode = isPrivate,
                detectedPageMedia = emptyList(),
                inputUrl = initialUrl
            )
        }
    }

    fun selectTab(tabId: String) {
        _uiState.update { current ->
            val tab = current.tabs.firstOrNull { it.id == tabId }
            current.copy(
                activeTabId = tabId,
                activeScreen = ActiveScreen.BROWSER,
                isPrivateTabsMode = tab?.isPrivate ?: current.isPrivateTabsMode,
                detectedPageMedia = emptyList(),
                inputUrl = tab?.url ?: ""
            )
        }
    }

    fun closeTab(tabId: String) {
        val current = _uiState.value
        val remaining = current.tabs.filterNot { it.id == tabId }

        if (remaining.isEmpty()) {
            val freshTab = BrowserTab(
                id = UUID.randomUUID().toString(),
                title = "New Tab",
                url = "",
                isPrivate = current.isPrivateTabsMode
            )
            _uiState.update {
                it.copy(
                    tabs = listOf(freshTab),
                    activeTabId = freshTab.id,
                    inputUrl = ""
                )
            }
        } else {
            val newActiveId = if (current.activeTabId == tabId) remaining.last().id else current.activeTabId
            val active = remaining.firstOrNull { it.id == newActiveId }
            _uiState.update {
                it.copy(
                    tabs = remaining,
                    activeTabId = newActiveId,
                    inputUrl = active?.url ?: ""
                )
            }
        }
    }

    fun closeAllTabs(isPrivateOnly: Boolean) {
        val current = _uiState.value
        val remaining = if (isPrivateOnly) current.tabs.filterNot { it.isPrivate } else emptyList()

        if (remaining.isEmpty()) {
            val fresh = BrowserTab(
                id = UUID.randomUUID().toString(),
                title = "New Tab",
                url = "",
                isPrivate = false
            )
            _uiState.update {
                it.copy(
                    tabs = listOf(fresh),
                    activeTabId = fresh.id,
                    isPrivateTabsMode = false,
                    inputUrl = ""
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    tabs = remaining,
                    activeTabId = remaining.first().id,
                    isPrivateTabsMode = false,
                    inputUrl = remaining.first().url
                )
            }
        }
    }

    // --- Shields & AdBlocker ---

    fun toggleShieldsForActiveTab() {
        val active = _uiState.value.activeTab ?: return
        val newConfig = active.shieldsConfig.copy(shieldsUp = !active.shieldsConfig.shieldsUp)
        updateShieldsConfig(active.id, newConfig)
    }

    fun updateShieldsConfig(tabId: String, newConfig: ShieldsConfig) {
        _uiState.update { current ->
            val updated = current.tabs.map { tab ->
                if (tab.id == tabId) tab.copy(shieldsConfig = newConfig) else tab
            }
            current.copy(tabs = updated)
        }
    }

    fun recordTrackerBlocked(tabId: String) {
        storage.recordBlockedTracker(1)
        val newStats = storage.getBraveStats()
        _uiState.update { current ->
            val updatedTabs = current.tabs.map { tab ->
                if (tab.id == tabId) tab.copy(trackersBlocked = tab.trackersBlocked + 1) else tab
            }
            current.copy(tabs = updatedTabs, braveStats = newStats)
        }
    }

    fun resetPrivacyStats() {
        storage.resetStats()
        _uiState.update { it.copy(braveStats = storage.getBraveStats(), statusMessage = "Privacy counters reset") }
    }

    // --- WebView Page Lifecycle ---

    fun onPageStarted(tabId: String, url: String) {
        _uiState.update { current ->
            val updated = current.tabs.map { tab ->
                if (tab.id == tabId) {
                    tab.copy(
                        url = url,
                        isLoading = true,
                        progress = 15,
                        isSecure = url.startsWith("https://")
                    )
                } else tab
            }
            current.copy(
                tabs = updated,
                inputUrl = if (current.activeTabId == tabId) url else current.inputUrl
            )
        }
    }

    fun onPageFinished(tabId: String, url: String, title: String?, canBack: Boolean, canForward: Boolean) {
        val tab = _uiState.value.tabs.firstOrNull { it.id == tabId }
        val finalTitle = if (title.isNullOrBlank()) url else title

        if (tab != null && !tab.isPrivate && url.isNotBlank()) {
            storage.addHistoryItem(finalTitle, url)
        }

        _uiState.update { current ->
            val updated = current.tabs.map { t ->
                if (t.id == tabId) {
                    t.copy(
                        url = url,
                        title = finalTitle,
                        isLoading = false,
                        progress = 100,
                        canGoBack = canBack,
                        canGoForward = canForward,
                        isSecure = url.startsWith("https://")
                    )
                } else t
            }
            current.copy(
                tabs = updated,
                history = storage.getHistory(),
                inputUrl = if (current.activeTabId == tabId) url else current.inputUrl
            )
        }
    }

    fun onProgressChanged(tabId: String, progress: Int) {
        _uiState.update { current ->
            val updated = current.tabs.map { tab ->
                if (tab.id == tabId) tab.copy(progress = progress, isLoading = progress < 100) else tab
            }
            current.copy(tabs = updated)
        }
    }

    // --- Sonu-Merger Browser Interception & Stream Sniffer ---

    fun onDownloadDetected(
        url: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?,
        contentLength: Long,
        cookies: String?,
        referer: String?
    ) {
        if (UrlProber.isTorrentUrl(url)) {
            onMagnetOrTorrentDetected(url)
            return
        }
        val guessedName = try {
            URLUtil.guessFileName(url, contentDisposition, mimeType)
        } catch (_: Exception) {
            url.substringAfterLast('/').substringBefore('?').ifBlank { "download_${System.currentTimeMillis()}.bin" }
        }
        val headers = buildMap {
            if (!userAgent.isNullOrBlank()) put("User-Agent", userAgent)
            if (!cookies.isNullOrBlank()) put("Cookie", cookies)
            if (!referer.isNullOrBlank()) put("Referer", referer)
        }
        val ext = guessedName.substringAfterLast('.', "BIN").uppercase().take(6)

        if (_uiState.value.autoFetchDownloads) {
            viewModelScope.launch {
                val probe = UrlProber.probe(url, headers = headers)
                val finalUrl = if (probe.isSuccess) probe.url else url
                val finalName = if (probe.isSuccess && probe.fileName.isNotBlank()) probe.fileName else guessedName
                val finalBytes = if (probe.isSuccess && probe.totalBytes > 0L) probe.totalBytes else contentLength.coerceAtLeast(0L)
                val resumable = if (probe.isSuccess) probe.isResumable else true
                downloadEngine.startDownload(finalUrl, finalName, finalBytes, resumable, null, "Downloads/SonuMerger/", headers)
                _uiState.update { it.copy(statusMessage = "Downloading $finalName via Sonu-Merger") }
            }
            return
        }

        val initialDetected = DetectedDownload(
            url = url,
            fileName = guessedName,
            fileExtension = ext,
            totalBytes = contentLength.coerceAtLeast(0L),
            mimeType = mimeType,
            isResumable = true,
            isProbing = true,
            headers = headers
        )
        _uiState.update { it.copy(detectedDownload = initialDetected) }

        viewModelScope.launch {
            val probe = UrlProber.probe(url, headers = headers)
            _uiState.update { current ->
                val active = current.detectedDownload ?: return@update current
                if (active.url != url) return@update current
                if (probe.isSuccess) {
                    val refinedName = if (probe.fileName.isNotBlank() && !probe.fileName.startsWith("download_")) {
                        probe.fileName
                    } else active.fileName
                    val refinedExt = refinedName.substringAfterLast('.', active.fileExtension).uppercase().take(6)
                    current.copy(
                        detectedDownload = active.copy(
                            url = probe.url.ifBlank { active.url },
                            fileName = refinedName,
                            fileExtension = refinedExt,
                            totalBytes = if (probe.totalBytes > 0L) probe.totalBytes else active.totalBytes,
                            isResumable = probe.isResumable,
                            isProbing = false
                        )
                    )
                } else {
                    current.copy(detectedDownload = active.copy(isProbing = false))
                }
            }
        }
    }

    fun onMagnetOrTorrentDetected(url: String) {
        val guessedName = if (url.startsWith("magnet:", ignoreCase = true)) {
            "torrent_download.torrent"
        } else {
            url.substringAfterLast('/').substringBefore('?').ifBlank { "download.torrent" }
        }
        val initial = DetectedDownload(
            url = url,
            fileName = guessedName,
            fileExtension = "TORRENT",
            totalBytes = 0L,
            mimeType = "application/x-bittorrent",
            isResumable = true,
            isProbing = true
        )
        _uiState.update { it.copy(detectedDownload = initial) }

        viewModelScope.launch {
            val probe = UrlProber.probe(url)
            _uiState.update { current ->
                val active = current.detectedDownload ?: return@update current
                if (active.url != url) return@update current
                current.copy(
                    detectedDownload = active.copy(
                        fileName = if (probe.isSuccess && probe.fileName.isNotBlank()) probe.fileName else active.fileName,
                        fileExtension = if (probe.isSuccess) probe.fileExtension else "TORRENT",
                        totalBytes = probe.totalBytes.coerceAtLeast(0L),
                        isProbing = false
                    )
                )
            }
        }
    }

    fun onPageMediaFound(items: List<DetectedPageMedia>) {
        val filtered = items.filter { media ->
            val host = try { Uri.parse(media.url).host } catch (_: Exception) { null }
            host == null || !adBlocker.isDomainBlocked(host)
        }.distinctBy { it.url }
        _uiState.update { it.copy(detectedPageMedia = filtered) }
    }

    fun selectDetectedMedia(media: DetectedPageMedia, cookies: String?, userAgent: String?, referer: String?) {
        val headers = buildMap {
            if (!userAgent.isNullOrBlank()) put("User-Agent", userAgent)
            if (!cookies.isNullOrBlank()) put("Cookie", cookies)
            if (!referer.isNullOrBlank()) put("Referer", referer)
        }
        val initial = DetectedDownload(
            url = media.url,
            fileName = media.fileName,
            fileExtension = media.extension,
            totalBytes = 0L,
            isResumable = true,
            isProbing = true,
            headers = headers
        )
        _uiState.update { it.copy(detectedDownload = initial, showStreamSnifferSheet = false) }
        viewModelScope.launch {
            val probe = UrlProber.probe(media.url, headers = headers)
            _uiState.update { current ->
                val active = current.detectedDownload ?: return@update current
                if (active.url != media.url) return@update current
                if (probe.isSuccess) {
                    current.copy(
                        detectedDownload = active.copy(
                            url = probe.url.ifBlank { active.url },
                            fileName = probe.fileName.ifBlank { active.fileName },
                            fileExtension = probe.fileExtension.ifBlank { active.fileExtension },
                            totalBytes = probe.totalBytes.coerceAtLeast(0L),
                            isResumable = probe.isResumable,
                            isProbing = false
                        )
                    )
                } else {
                    current.copy(detectedDownload = active.copy(isProbing = false))
                }
            }
        }
    }

    fun updateDetectedDownloadFileName(newName: String) {
        _uiState.update { current ->
            val dl = current.detectedDownload ?: return@update current
            val ext = newName.substringAfterLast('.', dl.fileExtension).uppercase().take(6).ifBlank { dl.fileExtension }
            current.copy(detectedDownload = dl.copy(fileName = newName, fileExtension = ext))
        }
    }

    fun updateDetectedDownloadDestination(treeUri: Uri?, displayPath: String) {
        _uiState.update { current ->
            val dl = current.detectedDownload ?: return@update current
            current.copy(detectedDownload = dl.copy(saveTreeUri = treeUri, saveDisplayPath = displayPath))
        }
    }

    fun dismissDetectedDownload() {
        _uiState.update { it.copy(detectedDownload = null) }
    }

    fun confirmDetectedDownload() {
        val dl = _uiState.value.detectedDownload ?: return
        downloadEngine.startDownload(
            url = dl.url,
            suggestedFileName = dl.fileName,
            totalBytes = dl.totalBytes,
            isResumable = dl.isResumable,
            customTreeUri = dl.saveTreeUri,
            displayPath = dl.saveDisplayPath,
            requestHeaders = dl.headers
        )
        _uiState.update {
            it.copy(
                detectedDownload = null,
                statusMessage = "Started ${dl.fileName} · Sonu-Merger"
            )
        }
    }

    // --- Sonu-Merger Engine Controls ---

    fun startManualDownload(
        url: String,
        fileName: String,
        totalBytes: Long,
        isResumable: Boolean,
        treeUri: Uri?,
        savePath: String,
        openDetail: Boolean = true
    ) {
        downloadEngine.startDownload(url, fileName, totalBytes, isResumable, treeUri, savePath)
        _uiState.update {
            it.copy(
                downloadViewMode = if (openDetail) DownloadViewMode.DETAIL else DownloadViewMode.QUEUE,
                downloadDetailTab = 0,
                statusMessage = "Downloading $fileName"
            )
        }
    }

    fun setDownloadViewMode(mode: DownloadViewMode) {
        _uiState.update { it.copy(downloadViewMode = mode) }
    }

    fun setDownloadDetailTab(tabIndex: Int) {
        _uiState.update { it.copy(downloadDetailTab = tabIndex.coerceIn(0, 3)) }
    }

    fun togglePauseDownload() {
        downloadEngine.togglePause()
    }

    fun cancelActiveDownload() {
        downloadEngine.cancelDownload()
        _uiState.update { it.copy(downloadViewMode = DownloadViewMode.QUEUE) }
    }

    fun startQueuedDownload(itemId: String) {
        downloadEngine.startQueuedDownload(itemId)
        _uiState.update { it.copy(downloadViewMode = DownloadViewMode.DETAIL) }
    }

    fun removeQueuedDownload(itemId: String) {
        downloadEngine.removeQueuedDownload(itemId)
    }

    fun deleteDownloadItem(item: DownloadItem) {
        downloadEngine.deleteDownload(item)
    }

    fun openDownloadedFile(item: DownloadItem) {
        downloadEngine.openDownloadedFile(item)
    }

    fun toggleWifiNetwork() {
        val current = _uiState.value
        val isCellUsable = (current.networkStates[NetworkAdapterType.CELLULAR]?.isConnected == true) && current.isCellularEnabled
        if (current.isWifiEnabled && !isCellUsable) {
            _uiState.update { it.copy(statusMessage = "At least one active network is required") }
            return
        }
        val next = !current.isWifiEnabled
        downloadEngine.setWifiActive(next)
        _uiState.update { it.copy(isWifiEnabled = next) }
    }

    fun toggleCellularNetwork() {
        val current = _uiState.value
        val isWifiUsable = (current.networkStates[NetworkAdapterType.WIFI]?.isConnected == true) && current.isWifiEnabled
        if (current.isCellularEnabled && !isWifiUsable) {
            _uiState.update { it.copy(statusMessage = "At least one active network is required") }
            return
        }
        val next = !current.isCellularEnabled
        downloadEngine.setCellularActive(next)
        _uiState.update { it.copy(isCellularEnabled = next) }
    }

    fun setSpeedUnit(unit: String) {
        _uiState.update { it.copy(speedUnit = unit) }
    }

    fun setAutoFetchDownloads(enabled: Boolean) {
        storage.setAutoFetchDownloads(enabled)
        _uiState.update {
            it.copy(
                autoFetchDownloads = enabled,
                statusMessage = if (enabled) "Auto-fetch downloads enabled" else "Download confirmation prompt enabled"
            )
        }
    }

    // --- Bookmarks, History & Settings ---

    fun addBookmarkForActiveTab() {
        val active = _uiState.value.activeTab ?: return
        if (active.url.isBlank()) return
        storage.addBookmark(active.title, active.url)
        _uiState.update {
            it.copy(
                bookmarks = storage.getBookmarks(),
                statusMessage = "Saved to Bookmarks"
            )
        }
    }

    fun removeBookmark(id: String) {
        storage.removeBookmark(id)
        _uiState.update {
            it.copy(
                bookmarks = storage.getBookmarks(),
                statusMessage = "Bookmark removed"
            )
        }
    }

    fun clearHistory() {
        storage.clearHistory()
        _uiState.update {
            it.copy(
                history = emptyList(),
                statusMessage = "Browsing history cleared"
            )
        }
    }

    fun setSearchEngine(engine: SearchEngine) {
        storage.setSearchEngine(engine.id)
        _uiState.update {
            it.copy(
                searchEngine = engine,
                statusMessage = "Search engine: ${engine.name}"
            )
        }
    }

    fun setDesktopMode(enabled: Boolean) {
        storage.setDesktopMode(enabled)
        _uiState.update {
            it.copy(
                isDesktopMode = enabled,
                statusMessage = if (enabled) "Desktop site enabled" else "Mobile site enabled"
            )
        }
    }

    fun setScreen(screen: ActiveScreen) {
        _uiState.update {
            it.copy(
                activeScreen = screen,
                showShieldsSheet = false,
                showStreamSnifferSheet = false
            )
        }
    }

    fun setPrivateTabsMode(isPrivate: Boolean) {
        _uiState.update { it.copy(isPrivateTabsMode = isPrivate) }
    }

    fun setShowShieldsSheet(show: Boolean) {
        _uiState.update { it.copy(showShieldsSheet = show) }
    }

    fun setShowStreamSnifferSheet(show: Boolean) {
        _uiState.update { it.copy(showStreamSnifferSheet = show) }
    }

    fun setInputUrl(input: String) {
        _uiState.update { it.copy(inputUrl = input) }
    }

    fun dismissStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun sanitizeUrl(input: String, config: ShieldsConfig): String {
        var url = input.trim()
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://$url"
        }
        return ShieldsBlocker.upgradeToHttps(url, config)
    }
}
