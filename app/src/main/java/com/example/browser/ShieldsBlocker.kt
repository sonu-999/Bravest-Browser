package com.example.browser

import android.net.Uri
import com.example.model.AdBlockLevel
import com.example.model.ShieldsConfig

/**
 * Local Shields blocker combining tracker/ad neutralization, Brave telemetry domain blocking
 * (P3A, usage pings, rewards/ads endpoints), and HTTPS upgrade.
 */
object ShieldsBlocker {

    private val BLOCKED_DOMAINS = hashSetOf(
        // Telemetry & Analytics (including Brave P3A / Rewards / Ads / Usage Ping endpoints)
        "p3a.brave.com",
        "p3a-json.brave.com",
        "laptop-updates.brave.com",
        "updates.bravesoftware.com",
        "rewards.brave.com",
        "ads-serve.brave.com",
        "static.ads.brave.com",
        "variations.brave.com",
        "star-randsrv.bsg.brave.com",
        "collector.bsg.brave.com",
        "usage-ping.brave.com",
        // General Trackers & Ad Networks
        "doubleclick.net",
        "google-analytics.com",
        "googletagmanager.com",
        "googlesyndication.com",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "adnxs.com",
        "criteo.com",
        "criteo.net",
        "amazon-adsystem.com",
        "quantserve.com",
        "scorecardresearch.com",
        "taboola.com",
        "outbrain.com",
        "rubiconproject.com",
        "openx.net",
        "pubmatic.com",
        "chartbeat.com",
        "hotjar.com",
        "segment.io",
        "segment.com",
        "mixpanel.com",
        "amplitude.com",
        "sentry.io",
        "moatads.com",
        "smartadserver.com",
        "advertising.com",
        "bidswitch.net",
        "serving-sys.com",
        "adform.net",
        "casalemedia.com",
        "zedo.com",
        "track.hubspot.com",
        "analytics.twitter.com",
        "adroll.com",
        "yieldmo.com",
        "zergnet.com",
        "revcontent.com",
        "mgid.com",
        "popads.net",
        "propellerads.com",
        "adcolony.com",
        "applovin.com",
        "unityads.unity3d.com",
        "admob.com",
        "flurry.com",
        "branch.io",
        "appsflyer.com",
        "adjust.com"
    )

    private val BLOCKED_PATH_PATTERNS = listOf(
        "/ads/",
        "/pagead/",
        "/adserver/",
        "/telemetry",
        "/p3a",
        "facebook.com/tr",
        "connect.facebook.net/en_US/fbevents.js",
        "/gtag/js",
        "/analytics.js",
        "/pixel.gif",
        "/beacon.js"
    )

    fun shouldBlock(url: String, config: ShieldsConfig): Boolean {
        if (!config.shieldsUp) return false
        if (config.adTrackerBlocking == AdBlockLevel.DISABLED) return false

        if (config.blockScripts) {
            val lower = url.lowercase()
            if (lower.contains(".js") || lower.contains("/javascript")) {
                return true
            }
        }

        try {
            val uri = Uri.parse(url)
            val host = uri.host?.lowercase() ?: return false

            for (blocked in BLOCKED_DOMAINS) {
                if (host == blocked || host.endsWith(".$blocked")) {
                    return true
                }
            }

            val lowerUrl = url.lowercase()
            for (pattern in BLOCKED_PATH_PATTERNS) {
                if (lowerUrl.contains(pattern)) {
                    return true
                }
            }

            if (config.adTrackerBlocking == AdBlockLevel.AGGRESSIVE) {
                if (lowerUrl.contains("ad_") || lowerUrl.contains("ads_") ||
                    lowerUrl.contains("/advert") || lowerUrl.contains("tracking=") ||
                    lowerUrl.contains("utm_source=") || lowerUrl.contains("fbclid=") ||
                    lowerUrl.contains("gclid=")
                ) {
                    return true
                }
            }
        } catch (_: Exception) {
            return false
        }

        return false
    }

    fun upgradeToHttps(url: String, config: ShieldsConfig): String {
        if (!config.shieldsUp || !config.httpsUpgrade) return url
        if (url.startsWith("http://") && !url.contains("localhost") && !url.contains("127.0.0.1")) {
            return url.replaceFirst("http://", "https://")
        }
        return url
    }
}
