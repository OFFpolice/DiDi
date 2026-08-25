package com.offpolice.didi.model

import android.graphics.Bitmap
import android.webkit.WebView
import java.util.UUID

data class WebTab(
    val id: String = UUID.randomUUID().toString(),
    val url: String = "about:blank",
    val title: String = "Новая вкладка",
    val favicon: Bitmap? = null,
    val isLoading: Boolean = false,
    val progress: Int = 0,
    val canGoBack: Boolean = false,
    val canGoForward: Boolean = false,
    val isIncognito: Boolean = false,
    val isDesktopMode: Boolean = false,
    val blockedAdsCount: Int = 0,
    val isSecure: Boolean = false,
    @Transient var webView: WebView? = null
) {
    val isBlank: Boolean
        get() = url == "about:blank" || url.isEmpty()

    val displayUrl: String
        get() = if (isBlank) "" else url

    val domain: String
        get() {
            return try {
                val uri = android.net.Uri.parse(url)
                uri.host?.removePrefix("www.") ?: url
            } catch (e: Exception) {
                url
            }
        }
}
