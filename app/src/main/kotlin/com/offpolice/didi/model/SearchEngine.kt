package com.offpolice.didi.model

data class SearchEngine(
    val id: String,
    val name: String,
    val searchUrl: String,
    val homeUrl: String,
    val isCustom: Boolean = false,
    val iconKey: String = "default"
) {
    fun buildSearchUrl(query: String): String {
        val encodedQuery = java.net.URLEncoder.encode(query.trim(), "UTF-8")
        return if (searchUrl.contains("%s")) {
            searchUrl.replace("%s", encodedQuery)
        } else {
            "$searchUrl$encodedQuery"
        }
    }

    fun getDomain(): String {
        return try {
            val target = if (homeUrl.isNotBlank()) homeUrl else searchUrl
            val cleanTarget = if (!target.startsWith("http://") && !target.startsWith("https://")) "https://$target" else target
            val uri = android.net.Uri.parse(cleanTarget)
            val host = uri.host ?: ""
            val stripped = host.removePrefix("www.")
            if (stripped.isNotBlank()) {
                stripped
            } else {
                when (id) {
                    "google" -> "google.com"
                    "yandex" -> "yandex.ru"
                    "duckduckgo" -> "duckduckgo.com"
                    "wikipedia" -> "wikipedia.org"
                    "didipic" -> "tgmediahub.ai.studio"
                    "bing" -> "bing.com"
                    "brave" -> "brave.com"
                    "ecosia" -> "ecosia.org"
                    else -> id
                }
            }
        } catch (e: Exception) {
            when (id) {
                "google" -> "google.com"
                "yandex" -> "yandex.ru"
                "duckduckgo" -> "duckduckgo.com"
                "wikipedia" -> "wikipedia.org"
                "didipic" -> "tgmediahub.ai.studio"
                "bing" -> "bing.com"
                "brave" -> "brave.com"
                "ecosia" -> "ecosia.org"
                else -> id
            }
        }
    }

    fun getIconUrl(): String {
        val domain = getDomain()
        return "https://www.google.com/s2/favicons?domain=$domain&sz=128"
    }

    companion object {
        val GOOGLE = SearchEngine(
            id = "google",
            name = "Google",
            searchUrl = "https://www.google.com/search?q=%s",
            homeUrl = "https://www.google.com",
            iconKey = "google"
        )
        val YANDEX = SearchEngine(
            id = "yandex",
            name = "Яндекс",
            searchUrl = "https://yandex.ru/search/?text=%s",
            homeUrl = "https://yandex.ru",
            iconKey = "yandex"
        )
        val DUCKDUCKGO = SearchEngine(
            id = "duckduckgo",
            name = "DuckDuckGo",
            searchUrl = "https://duckduckgo.com/?q=%s",
            homeUrl = "https://duckduckgo.com",
            iconKey = "duckduckgo"
        )
        val WIKIPEDIA = SearchEngine(
            id = "wikipedia",
            name = "Wikipedia",
            searchUrl = "https://ru.wikipedia.org/w/index.php?search=%s",
            homeUrl = "https://ru.wikipedia.org",
            iconKey = "wikipedia"
        )
        val DIDIPIC = SearchEngine(
            id = "didipic",
            name = "DiDiPic",
            searchUrl = "https://tgmediahub.ai.studio/?q=%s",
            homeUrl = "https://tgmediahub.ai.studio/",
            iconKey = "didipic"
        )
        val BING = SearchEngine(
            id = "bing",
            name = "Bing",
            searchUrl = "https://www.bing.com/search?q=%s",
            homeUrl = "https://www.bing.com",
            iconKey = "bing"
        )
        val BRAVE = SearchEngine(
            id = "brave",
            name = "Brave",
            searchUrl = "https://search.brave.com/search?q=%s",
            homeUrl = "https://search.brave.com",
            iconKey = "brave"
        )
        val ECOSIA = SearchEngine(
            id = "ecosia",
            name = "Ecosia",
            searchUrl = "https://www.ecosia.org/search?q=%s",
            homeUrl = "https://www.ecosia.org",
            iconKey = "ecosia"
        )

        val DEFAULT_LIST = listOf(
            GOOGLE,
            YANDEX,
            DUCKDUCKGO,
            WIKIPEDIA,
            DIDIPIC,
            BRAVE,
            BING,
            ECOSIA
        )
    }
}
