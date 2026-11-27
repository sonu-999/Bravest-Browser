package com.example.browser

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.os.Message
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.example.downloads.backend.UrlProber
import com.example.model.BrowserTab
import com.example.model.DetectedPageMedia
import org.json.JSONArray
import java.io.ByteArrayInputStream

const val DESKTOP_USER_AGENT =
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Safari/537.36"

private val MEDIA_SCAN_JS = """
(function() {
  try {
    var seen = {};
    var results = [];
    var exts = ['mp4','mkv','webm','mov','avi','mp3','m4a','flac','wav','zip','rar','7z','tar','gz','iso','apk','pdf','torrent','epub'];
    function add(url, kind) {
      if (!url || seen[url] || url.indexOf('http') !== 0) return;
      seen[url] = true;
      var clean = url.split('?')[0].split('#')[0];
      var name = clean.substring(clean.lastIndexOf('/') + 1) || 'media_file';
      var dot = name.lastIndexOf('.');
      var ext = dot > 0 ? name.substring(dot + 1).toUpperCase() : (kind === 'VIDEO' ? 'MP4' : kind === 'AUDIO' ? 'MP3' : 'FILE');
      results.push({ url: url, fileName: name, extension: ext.substring(0, 6), kind: kind });
    }
    document.querySelectorAll('video, video source').forEach(function(el) {
      if (el.currentSrc) add(el.currentSrc, 'VIDEO');
      if (el.src) add(el.src, 'VIDEO');
    });
    document.querySelectorAll('audio, audio source').forEach(function(el) {
      if (el.currentSrc) add(el.currentSrc, 'AUDIO');
      if (el.src) add(el.src, 'AUDIO');
    });
    document.querySelectorAll('a[href]').forEach(function(a) {
      var href = a.href || '';
      var low = href.split('?')[0].toLowerCase();
      for (var i = 0; i < exts.length; i++) {
        if (low.endsWith('.' + exts[i])) {
          add(href, 'LINK');
          break;
        }
      }
    });
    return JSON.stringify(results.slice(0, 20));
  } catch (e) {
    return '[]';
  }
})();
""".trimIndent()

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun BraveWebView(
    tab: BrowserTab,
    isDesktopMode: Boolean,
    adBlocker: AdBlockerEngine,
    onPageStarted: (url: String) -> Unit,
    onPageFinished: (url: String, title: String?, canBack: Boolean, canForward: Boolean) -> Unit,
    onProgressChanged: (progress: Int) -> Unit,
    onTrackerBlocked: () -> Unit,
    onDownloadDetected: (
        url: String,
        userAgent: String?,
        contentDisposition: String?,
        mimeType: String?,
        contentLength: Long,
        cookies: String?,
        referer: String?
    ) -> Unit,
    onMagnetOrTorrent: (String) -> Unit,
    onMediaFound: (List<DetectedPageMedia>) -> Unit,
    webViewInstanceHolder: (WebView) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentTab by rememberUpdatedState(tab)
    val webView = remember(tab.id) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            setBackgroundColor(android.graphics.Color.BLACK)
            settings.apply {
                javaScriptEnabled = !tab.shieldsConfig.blockScripts
                domStorageEnabled = !tab.isPrivate
                databaseEnabled = !tab.isPrivate
                useWideViewPort = true
                loadWithOverviewMode = true
                setSupportZoom(true)
                builtInZoomControls = true
                displayZoomControls = false
                setSupportMultipleWindows(true)
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            }
            try {
                CookieManager.getInstance().setAcceptThirdPartyCookies(
                    this,
                    !tab.shieldsConfig.blockThirdPartyCookies && !tab.isPrivate
                )
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isDesktopMode) {
        webView.settings.userAgentString = if (isDesktopMode) DESKTOP_USER_AGENT else null
        if (webView.url != null) webView.reload()
    }

    LaunchedEffect(tab.shieldsConfig.blockScripts, tab.shieldsConfig.blockThirdPartyCookies, tab.isPrivate) {
        webView.settings.javaScriptEnabled = !tab.shieldsConfig.blockScripts
        try {
            CookieManager.getInstance().setAcceptThirdPartyCookies(
                webView,
                !tab.shieldsConfig.blockThirdPartyCookies && !tab.isPrivate
            )
        } catch (_: Exception) {}
    }

    LaunchedEffect(tab.url) {
        if (tab.url.isNotBlank() && webView.url != tab.url) {
            webView.loadUrl(tab.url)
        }
    }

    AndroidView(
        factory = {
            webView.apply {
                webViewClient = object : WebViewClient() {
                    override fun shouldInterceptRequest(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): WebResourceResponse? {
                        val activeTab = currentTab
                        val reqUrl = request?.url?.toString() ?: return null
                        val pageHost = try {
                            activeTab.url.takeIf { it.isNotBlank() }?.let { Uri.parse(it).host }
                        } catch (_: Exception) { null }

                        val blockedByShields = ShieldsBlocker.shouldBlock(reqUrl, activeTab.shieldsConfig)
                        val blockedByEasyList = activeTab.shieldsConfig.shieldsUp && adBlocker.shouldBlockRequest(
                            requestUrl = reqUrl,
                            pageHost = pageHost,
                            isMainFrame = request.isForMainFrame
                        )

                        if (blockedByShields || blockedByEasyList) {
                            view?.post { onTrackerBlocked() }
                            return WebResourceResponse(
                                "text/plain",
                                "UTF-8",
                                ByteArrayInputStream(ByteArray(0))
                            )
                        }
                        return super.shouldInterceptRequest(view, request)
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val activeTab = currentTab
                        val targetUrl = request?.url?.toString() ?: return false
                        if (UrlProber.isTorrentUrl(targetUrl)) {
                            onMagnetOrTorrent(targetUrl)
                            return true
                        }
                        val pageHost = try {
                            activeTab.url.takeIf { it.isNotBlank() }?.let { Uri.parse(it).host }
                        } catch (_: Exception) { null }

                        if (activeTab.shieldsConfig.shieldsUp && activeTab.shieldsConfig.blockPopups &&
                            adBlocker.shouldBlockNavigation(
                                targetUrl = targetUrl,
                                pageHost = pageHost,
                                isRedirect = request.isRedirect,
                                hasGesture = request.hasGesture()
                            )
                        ) {
                            view?.post { onTrackerBlocked() }
                            return true
                        }

                        val scheme = request.url?.scheme?.lowercase()
                        if (scheme != "http" && scheme != "https") {
                            return true
                        }
                        return false
                    }

                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        adBlocker.resetPageStats()
                        url?.let { onPageStarted(it) }
                    }

                    override fun onPageCommitVisible(view: WebView?, url: String?) {
                        super.onPageCommitVisible(view, url)
                        val activeTab = currentTab
                        val pageHost = try {
                            if (!url.isNullOrBlank()) Uri.parse(url).host else null
                        } catch (_: Exception) { null }

                        if (activeTab.shieldsConfig.shieldsUp && !adBlocker.isSiteAllowlisted(pageHost)) {
                            if (activeTab.shieldsConfig.blockPopups) {
                                view?.evaluateJavascript(AdBlockerEngine.ANTI_POPUP_AND_REDIRECT_JS, null)
                            }
                            if (activeTab.shieldsConfig.cosmeticFiltering) {
                                view?.evaluateJavascript(AdBlockerEngine.COSMETIC_FILTER_JS, null)
                            }
                        }
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        val activeTab = currentTab
                        val finalUrl = url ?: activeTab.url
                        val pageTitle = view?.title ?: finalUrl
                        onPageFinished(
                            finalUrl,
                            pageTitle,
                            view?.canGoBack() ?: false,
                            view?.canGoForward() ?: false
                        )
                        val pageHost = try {
                            if (finalUrl.isNotBlank()) Uri.parse(finalUrl).host else null
                        } catch (_: Exception) { null }

                        if (activeTab.shieldsConfig.shieldsUp && !adBlocker.isSiteAllowlisted(pageHost)) {
                            if (activeTab.shieldsConfig.blockPopups) {
                                view?.evaluateJavascript(AdBlockerEngine.ANTI_POPUP_AND_REDIRECT_JS, null)
                            }
                            if (activeTab.shieldsConfig.cosmeticFiltering) {
                                view?.evaluateJavascript(AdBlockerEngine.COSMETIC_FILTER_JS, null)
                            }
                        }
                        view?.evaluateJavascript(MEDIA_SCAN_JS) { rawJson ->
                            onMediaFound(parseMediaJson(rawJson))
                        }
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        super.onReceivedError(view, request, error)
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        super.onProgressChanged(view, newProgress)
                        onProgressChanged(newProgress)
                    }

                    override fun onReceivedTitle(view: WebView?, title: String?) {
                        super.onReceivedTitle(view, title)
                        if (!title.isNullOrBlank()) {
                            onPageFinished(
                                view?.url ?: currentTab.url,
                                title,
                                view?.canGoBack() ?: false,
                                view?.canGoForward() ?: false
                            )
                        }
                    }

                    override fun onCreateWindow(
                        view: WebView?,
                        isDialog: Boolean,
                        isUserGesture: Boolean,
                        resultMsg: Message?
                    ): Boolean {
                        val activeTab = currentTab
                        val hitResult = view?.hitTestResult
                        val targetUrl = hitResult?.extra
                        val pageHost = try {
                            activeTab.url.takeIf { it.isNotBlank() }?.let { Uri.parse(it).host }
                        } catch (_: Exception) { null }

                        val blockingActive = activeTab.shieldsConfig.shieldsUp &&
                            activeTab.shieldsConfig.blockPopups &&
                            !adBlocker.isSiteAllowlisted(pageHost)

                        if (blockingActive) {
                            if (targetUrl.isNullOrBlank() || !isUserGesture) {
                                adBlocker.recordBlockedPopup("js-popup")
                                view?.post { onTrackerBlocked() }
                                return false
                            }
                            if (adBlocker.shouldBlockPopupOrRedirect(targetUrl, pageHost)) {
                                view?.post { onTrackerBlocked() }
                                return false
                            }
                            val targetHost = AdBlockRuleMatcher.extractHost(targetUrl)
                            val isThirdParty = targetHost != null && pageHost != null &&
                                AdBlockRuleMatcher.isThirdParty(targetHost, pageHost)
                            if (isThirdParty && !AdBlockRuleMatcher.looksLikeDirectDownload(targetUrl)) {
                                adBlocker.recordBlockedPopup(targetHost ?: "popup")
                                view?.post { onTrackerBlocked() }
                                return false
                            }
                        }

                        if (view != null && !targetUrl.isNullOrBlank() &&
                            (targetUrl.startsWith("http://") || targetUrl.startsWith("https://"))
                        ) {
                            view.loadUrl(targetUrl)
                        }
                        return false
                    }
                }

                setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
                    val cookies = try {
                        CookieManager.getInstance().getCookie(url)
                    } catch (_: Exception) { null }
                    onDownloadDetected(
                        url,
                        userAgent,
                        contentDisposition,
                        mimetype,
                        contentLength,
                        cookies,
                        currentTab.url.takeIf { it.isNotBlank() }
                    )
                }

                webViewInstanceHolder(this)
            }
        },
        update = {
            webViewInstanceHolder(it)
        },
        modifier = modifier.fillMaxSize()
    )

    DisposableEffect(tab.id) {
        onDispose {
            webView.stopLoading()
        }
    }
}

private fun parseMediaJson(rawJson: String?): List<DetectedPageMedia> {
    if (rawJson.isNullOrBlank() || rawJson == "null") return emptyList()
    return try {
        val unescaped = if (rawJson.startsWith("\"") && rawJson.endsWith("\"")) {
            JSONArray("[$rawJson]").getString(0)
        } else {
            rawJson
        }
        val arr = JSONArray(unescaped)
        val list = mutableListOf<DetectedPageMedia>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val url = obj.optString("url")
            val name = obj.optString("fileName", "file")
            val ext = obj.optString("extension", "FILE")
            val kind = obj.optString("kind", "LINK")
            if (url.isNotBlank()) {
                list.add(DetectedPageMedia(url = url, fileName = name, extension = ext, sourceKind = kind))
            }
        }
        list
    } catch (_: Exception) {
        emptyList()
    }
}
