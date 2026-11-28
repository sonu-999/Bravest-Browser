package com.example.model

import android.net.Uri

data class BrowserTab(
    val id: String,
    val title: String = "New Tab",
    val url: String = "",
    val isPrivate: Boolean = false,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isSecure: Boolean = true,
    val trackersBlocked: Int = 0,
    val shieldsConfig: ShieldsConfig = ShieldsConfig(),
    val createdAt: Long = System.currentTimeMillis()
)

data class ShieldsConfig(
    val shieldsUp: Boolean = true,
    val adTrackerBlocking: AdBlockLevel = AdBlockLevel.AGGRESSIVE,
    val httpsUpgrade: Boolean = true,
    val blockScripts: Boolean = false,
    val blockFingerprinting: Boolean = true,
    val blockThirdPartyCookies: Boolean = true,
    val blockPopups: Boolean = true,
    val cosmeticFiltering: Boolean = true
)

enum class AdBlockLevel(val label: String) {
    AGGRESSIVE("Aggressive — Block all trackers & ads"),
    STANDARD("Standard — Block cross-site trackers"),
    DISABLED("Disabled")
}

data class Bookmark(
    val id: String,
    val title: String,
    val url: String,
    val folder: String = "Bookmarks",
    val createdAt: Long = System.currentTimeMillis()
)

data class HistoryItem(
    val id: String,
    val title: String,
    val url: String,
    val visitedAt: Long = System.currentTimeMillis()
)

data class TopSite(
    val id: String,
    val title: String,
    val url: String,
    val iconLetter: String,
    val tag: String
)

data class BraveStats(
    val trackersBlocked: Long = 0L,
    val bandwidthSavedBytes: Long = 0L,
    val timeSavedSeconds: Long = 0L
) {
    val bandwidthFormatted: String
        get() {
            val mb = bandwidthSavedBytes / (1024.0 * 1024.0)
            return if (mb >= 1000) {
                String.format("%.1f GB", mb / 1024.0)
            } else {
                String.format("%.1f MB", mb)
            }
        }

    val timeFormatted: String
        get() {
            val mins = timeSavedSeconds / 60
            val secs = timeSavedSeconds % 60
            return if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
        }
}

data class SearchEngine(
    val id: String,
    val name: String,
    val searchUrlPrefix: String,
    val homeUrl: String,
    val isDefault: Boolean = false
) {
    fun buildSearchUrl(query: String): String {
        val encodedQuery = java.net.URLEncoder.encode(query, "UTF-8")
        return "$searchUrlPrefix$encodedQuery"
    }

    companion object {
        val BRAVE_SEARCH = SearchEngine(
            id = "brave",
            name = "Bravest Search",
            searchUrlPrefix = "https://search.brave.com/search?q=",
            homeUrl = "https://search.brave.com",
            isDefault = true
        )
        val DUCK_DUCK_GO = SearchEngine(
            id = "ddg",
            name = "DuckDuckGo",
            searchUrlPrefix = "https://duckduckgo.com/?q=",
            homeUrl = "https://duckduckgo.com"
        )
        val STARTPAGE = SearchEngine(
            id = "startpage",
            name = "Startpage",
            searchUrlPrefix = "https://www.startpage.com/do/search?q=",
            homeUrl = "https://www.startpage.com"
        )
        val GOOGLE = SearchEngine(
            id = "google",
            name = "Google",
            searchUrlPrefix = "https://www.google.com/search?q=",
            homeUrl = "https://www.google.com"
        )

        val ALL_ENGINES = listOf(BRAVE_SEARCH, DUCK_DUCK_GO, STARTPAGE, GOOGLE)
    }
}

data class DetectedDownload(
    val url: String,
    val fileName: String,
    val fileExtension: String,
    val totalBytes: Long = 0L,
    val mimeType: String? = null,
    val isResumable: Boolean = true,
    val isProbing: Boolean = false,
    val headers: Map<String, String> = emptyMap(),
    val saveTreeUri: Uri? = null,
    val saveDisplayPath: String = "Downloads/SonuMerger/"
)

data class DetectedPageMedia(
    val url: String,
    val fileName: String,
    val extension: String,
    val sourceKind: String = "LINK" // "VIDEO" | "AUDIO" | "LINK"
)

enum class ActiveScreen {
    BROWSER,
    TABS,
    DOWNLOADS,
    BOOKMARKS,
    HISTORY,
    SETTINGS
}
