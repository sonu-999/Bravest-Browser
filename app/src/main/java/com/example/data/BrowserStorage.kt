package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.Bookmark
import com.example.model.BraveStats
import com.example.model.HistoryItem
import com.example.model.SearchEngine
import com.example.model.TopSite
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

/**
 * Strictly local, zero-telemetry persistence for bookmarks, history, stats, and preferences.
 * No remote analytics, P3A, usage pings, or sponsored feeds.
 */
class BrowserStorage(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("brave_aether_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_BOOKMARKS = "key_bookmarks"
        private const val KEY_HISTORY = "key_history"
        private const val KEY_STATS_TRACKERS = "key_stats_trackers"
        private const val KEY_STATS_BANDWIDTH = "key_stats_bandwidth"
        private const val KEY_STATS_TIME = "key_stats_time"
        private const val KEY_SEARCH_ENGINE = "key_search_engine"
        private const val KEY_DESKTOP_MODE = "key_desktop_mode"
        private const val KEY_AUTO_FETCH_DOWNLOADS = "key_auto_fetch_downloads"
        private const val KEY_TOP_SITES = "key_top_sites"
    }

    fun getBraveStats(): BraveStats {
        val trackers = prefs.getLong(KEY_STATS_TRACKERS, 0L)
        val bandwidth = prefs.getLong(KEY_STATS_BANDWIDTH, 0L)
        val time = prefs.getLong(KEY_STATS_TIME, 0L)
        return BraveStats(trackers, bandwidth, time)
    }

    fun recordBlockedTracker(count: Int = 1) {
        val currentTrackers = prefs.getLong(KEY_STATS_TRACKERS, 0L) + count
        val currentBandwidth = prefs.getLong(KEY_STATS_BANDWIDTH, 0L) + (count * 45_000L)
        val currentTime = prefs.getLong(KEY_STATS_TIME, 0L) + (count * 2L)

        prefs.edit()
            .putLong(KEY_STATS_TRACKERS, currentTrackers)
            .putLong(KEY_STATS_BANDWIDTH, currentBandwidth)
            .putLong(KEY_STATS_TIME, currentTime)
            .apply()
    }

    fun resetStats() {
        prefs.edit()
            .putLong(KEY_STATS_TRACKERS, 0L)
            .putLong(KEY_STATS_BANDWIDTH, 0L)
            .putLong(KEY_STATS_TIME, 0L)
            .apply()
    }

    fun getBookmarks(): List<Bookmark> {
        val raw = prefs.getString(KEY_BOOKMARKS, null)
        if (raw.isNullOrEmpty()) {
            return getDefaultBookmarks().also { saveBookmarks(it) }
        }
        return try {
            val jsonArray = JSONArray(raw)
            val list = mutableListOf<Bookmark>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    Bookmark(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        title = obj.optString("title", "Bookmark"),
                        url = obj.optString("url", ""),
                        folder = obj.optString("folder", "Bookmarks"),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
            list
        } catch (_: Exception) {
            getDefaultBookmarks()
        }
    }

    fun saveBookmarks(bookmarks: List<Bookmark>) {
        val array = JSONArray()
        for (b in bookmarks) {
            val obj = JSONObject().apply {
                put("id", b.id)
                put("title", b.title)
                put("url", b.url)
                put("folder", b.folder)
                put("createdAt", b.createdAt)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_BOOKMARKS, array.toString()).apply()
    }

    fun addBookmark(title: String, url: String): Bookmark {
        val current = getBookmarks().toMutableList()
        val existing = current.firstOrNull { it.url == url }
        if (existing != null) return existing
        val newBookmark = Bookmark(
            id = UUID.randomUUID().toString(),
            title = if (title.isBlank()) url else title,
            url = url
        )
        current.add(0, newBookmark)
        saveBookmarks(current)
        return newBookmark
    }

    fun removeBookmark(id: String) {
        val current = getBookmarks().filterNot { it.id == id }
        saveBookmarks(current)
    }

    fun getHistory(): List<HistoryItem> {
        val raw = prefs.getString(KEY_HISTORY, null) ?: return emptyList()
        return try {
            val jsonArray = JSONArray(raw)
            val list = mutableListOf<HistoryItem>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    HistoryItem(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        title = obj.optString("title", "Page"),
                        url = obj.optString("url", ""),
                        visitedAt = obj.optLong("visitedAt", System.currentTimeMillis())
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addHistoryItem(title: String, url: String) {
        if (url.isBlank() || url.startsWith("about:") || url.startsWith("chrome:")) return
        val current = getHistory().toMutableList()
        current.removeAll { it.url == url }
        current.add(
            0,
            HistoryItem(
                id = UUID.randomUUID().toString(),
                title = if (title.isBlank()) url else title,
                url = url,
                visitedAt = System.currentTimeMillis()
            )
        )
        val trimmed = if (current.size > 200) current.take(200) else current
        val array = JSONArray()
        for (h in trimmed) {
            val obj = JSONObject().apply {
                put("id", h.id)
                put("title", h.title)
                put("url", h.url)
                put("visitedAt", h.visitedAt)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_HISTORY, array.toString()).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(KEY_HISTORY).apply()
    }

    fun getTopSites(): List<TopSite> {
        val raw = prefs.getString(KEY_TOP_SITES, null)
        if (raw.isNullOrEmpty()) {
            return getDefaultTopSites().also { saveTopSites(it) }
        }
        return try {
            val jsonArray = JSONArray(raw)
            val list = mutableListOf<TopSite>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                list.add(
                    TopSite(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        title = obj.optString("title", ""),
                        url = obj.optString("url", ""),
                        iconLetter = obj.optString("iconLetter", "W"),
                        tag = obj.optString("tag", "WEB")
                    )
                )
            }
            list
        } catch (_: Exception) {
            getDefaultTopSites()
        }
    }

    fun saveTopSites(topSites: List<TopSite>) {
        val array = JSONArray()
        for (site in topSites) {
            val obj = JSONObject().apply {
                put("id", site.id)
                put("title", site.title)
                put("url", site.url)
                put("iconLetter", site.iconLetter)
                put("tag", site.tag)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_TOP_SITES, array.toString()).apply()
    }

    fun getSearchEngine(): SearchEngine {
        val id = prefs.getString(KEY_SEARCH_ENGINE, "brave")
        return SearchEngine.ALL_ENGINES.firstOrNull { it.id == id } ?: SearchEngine.BRAVE_SEARCH
    }

    fun setSearchEngine(id: String) {
        prefs.edit().putString(KEY_SEARCH_ENGINE, id).apply()
    }

    fun isDesktopMode(): Boolean = prefs.getBoolean(KEY_DESKTOP_MODE, false)

    fun setDesktopMode(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DESKTOP_MODE, enabled).apply()
    }

    fun isAutoFetchDownloads(): Boolean = prefs.getBoolean(KEY_AUTO_FETCH_DOWNLOADS, false)

    fun setAutoFetchDownloads(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_AUTO_FETCH_DOWNLOADS, enabled).apply()
    }

    private fun getDefaultBookmarks(): List<Bookmark> {
        return listOf(
            Bookmark("1", "Bravest Search", "https://search.brave.com/"),
            Bookmark("2", "DuckDuckGo", "https://duckduckgo.com/"),
            Bookmark("3", "GitHub", "https://github.com/"),
            Bookmark("4", "Internet Archive", "https://archive.org/"),
            Bookmark("5", "F-Droid", "https://f-droid.org/"),
            Bookmark("6", "Wikipedia", "https://en.wikipedia.org/")
        )
    }

    private fun getDefaultTopSites(): List<TopSite> {
        return listOf(
            TopSite("s1", "Search", "https://search.brave.com", "B", "SEARCH"),
            TopSite("s2", "DuckDuckGo", "https://duckduckgo.com", "D", "PRIVACY"),
            TopSite("s3", "GitHub", "https://github.com", "G", "CODE"),
            TopSite("s4", "Archive", "https://archive.org", "A", "FILES"),
            TopSite("s5", "F-Droid", "https://f-droid.org", "F", "APK"),
            TopSite("s6", "Ubuntu", "https://releases.ubuntu.com", "U", "ISO"),
            TopSite("s7", "Wikipedia", "https://en.wikipedia.org", "W", "DOCS"),
            TopSite("s8", "Hacker News", "https://news.ycombinator.com", "Y", "READ")
        )
    }
}
