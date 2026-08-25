package com.offpolice.didi.model

import androidx.compose.ui.graphics.Color

data class SpeedDialItem(
    val title: String,
    val url: String,
    val iconKey: String = "web",
    val colorHex: Long = 0xFF4F46E5,
    val iconLetter: String = title.take(1).uppercase(),
    val iconColor: Color = Color.White
) {
    companion object {
        val DEFAULT_SHORTCUTS = listOf(
            SpeedDialItem(
                title = "DiDiPic",
                url = "https://tgmediahub.ai.studio/",
                iconKey = "didipic",
                colorHex = 0xFFD0BCFF,
                iconLetter = "DP",
                iconColor = Color(0xFF1C1B1F)
            ),
            SpeedDialItem(
                title = "Google",
                url = "https://www.google.com",
                iconKey = "google",
                colorHex = 0xFF4285F4,
                iconLetter = "G",
                iconColor = Color(0xFF60A5FA)
            ),
            SpeedDialItem(
                title = "Яндекс",
                url = "https://yandex.ru",
                iconKey = "yandex",
                colorHex = 0xFFFC3F1D,
                iconLetter = "Я",
                iconColor = Color(0xFFEF4444)
            ),
            SpeedDialItem(
                title = "DuckDuckGo",
                url = "https://duckduckgo.com",
                iconKey = "duckduckgo",
                colorHex = 0xFFDE5833,
                iconLetter = "🦆",
                iconColor = Color(0xFFF97316)
            ),
            SpeedDialItem(
                title = "Wikipedia",
                url = "https://ru.wikipedia.org",
                iconKey = "wikipedia",
                colorHex = 0xFF334155,
                iconLetter = "W",
                iconColor = Color.White
            ),
            SpeedDialItem(
                title = "GitHub",
                url = "https://github.com",
                iconKey = "github",
                colorHex = 0xFF181717,
                iconLetter = "GH",
                iconColor = Color(0xFFD0BCFF)
            )
        )
    }
}
