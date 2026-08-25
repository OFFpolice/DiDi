package com.offpolice.didi.adblock

import android.net.Uri
import android.webkit.WebResourceResponse
import java.io.ByteArrayInputStream
import java.util.concurrent.atomic.AtomicInteger

object AdBlockEngine {

    var isEnabled: Boolean = true
    val totalBlockedCount = AtomicInteger(0)

    // Common ad, tracking, telemetry, and analytics domains and patterns
    private val adHostnames = hashSetOf(
        // Google Ads & Analytics
        "doubleclick.net",
        "googleads.g.doubleclick.net",
        "adservice.google.com",
        "pagead2.googlesyndication.com",
        "googlesyndication.com",
        "google-analytics.com",
        "googletagmanager.com",
        "googletagservices.com",
        "admob.com",
        "ads.google.com",
        "analytics.google.com",

        // Yandex Ads & Analytics
        "an.yandex.ru",
        "mc.yandex.ru",
        "yandex.ru/ads",
        "adfox.ru",
        "adfox.yandex.ru",
        "direct.yandex.ru",
        "yabs.yandex.ru",
        "clck.yandex.ru",
        "metrika.yandex.ru",

        // Major Ad Networks
        "criteo.com",
        "criteo.net",
        "taboola.com",
        "outbrain.com",
        "adroll.com",
        "rubiconproject.com",
        "adnxs.com",
        "openx.net",
        "pubmatic.com",
        "casalemedia.com",
        "advertising.com",
        "popads.net",
        "popcash.net",
        "propellerads.com",
        "propellerclick.com",
        "adcolony.com",
        "unityads.unity3d.com",
        "applovin.com",
        "chartboost.com",
        "ironsrc.com",
        "vungle.com",
        "inmobi.com",
        "mopub.com",
        "smartadserver.com",
        "adform.net",
        "yieldmo.com",
        "sovrn.com",
        "medianet.com",
        "scorecardresearch.com",
        "quantserve.com",
        "zedo.com",
        "mgid.com",
        "bidswitch.net",
        "adsafeprotected.com",
        "moatads.com",
        "hotjar.com",
        "amplitude.com",
        "segment.io",
        "mixpanel.com",
        "appsflyer.com",
        "adjust.com",
        "branch.io"
    )

    private val adKeywords = listOf(
        "/ads/",
        "/ad/",
        "/advert/",
        "/banner/",
        "/banners/",
        "/popunder",
        "/popup-ad",
        "ad_type=",
        "ad_channel=",
        "partner.googleadservices.com",
        "adservice",
        "telemetry",
        "tracking"
    )

    fun isAd(url: String): Boolean {
        if (!isEnabled || url.isEmpty()) return false
        val uri = try {
            Uri.parse(url)
        } catch (e: Exception) {
            return false
        }

        val host = uri.host?.lowercase() ?: return false

        // Check if host matches or ends with any ad domain
        for (adHost in adHostnames) {
            if (host == adHost || host.endsWith(".$adHost")) {
                totalBlockedCount.incrementAndGet()
                return true
            }
        }

        val lowerUrl = url.lowercase()
        for (keyword in adKeywords) {
            if (lowerUrl.contains(keyword)) {
                // Avoid blocking main URLs if user searches for ad keywords
                if (!isMainPageUrl(lowerUrl)) {
                    totalBlockedCount.incrementAndGet()
                    return true
                }
            }
        }

        return false
    }

    private fun isMainPageUrl(url: String): Boolean {
        return url.startsWith("http://") || url.startsWith("https://") && (url.endsWith(".html") || url.endsWith(".com") || url.endsWith(".org") || url.endsWith(".ru") || url.endsWith(".net") || url.endsWith("/"))
    }

    fun createEmptyResponse(): WebResourceResponse {
        return WebResourceResponse("text/plain", "UTF-8", ByteArrayInputStream("".toByteArray()))
    }

    // JavaScript to hide common ad layout elements and popups
    const val AD_BLOCK_CSS_INJECTION_JS = """
        (function() {
            var css = `
                .adsbygoogle,
                [id^="ad-"],
                [id^="ad_"],
                [id*="-ad-"],
                [class*="banner-ad"],
                [class*="sponsored-post"],
                [class*="ad-container"],
                [class*="ad-slot"],
                [class*="ad-wrapper"],
                [class*="ad-banner"],
                [class*="advertisement"],
                [class*="yandex-adaptive"],
                [data-ad-client],
                [data-ad-slot],
                div[id*="google_ads"],
                iframe[src*="doubleclick"],
                iframe[src*="adservice"],
                iframe[src*="yandex"],
                iframe[src*="adfox"],
                iframe[id*="google_ads"] {
                    display: none !important;
                    visibility: hidden !important;
                    height: 0 !important;
                    min-height: 0 !important;
                    opacity: 0 !important;
                    pointer-events: none !important;
                }
            `;
            var style = document.getElementById('aistudio-adblock-style');
            if (!style) {
                style = document.createElement('style');
                style.id = 'aistudio-adblock-style';
                style.type = 'text/css';
                style.appendChild(document.createTextNode(css));
                (document.head || document.documentElement).appendChild(style);
            }
        })();
    """
}
