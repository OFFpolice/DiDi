package com.offpolice.didi.data.preferences

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("browser_preferences", Context.MODE_PRIVATE)

    var defaultSearchEngineId: String
        get() = prefs.getString(KEY_SEARCH_ENGINE, "google") ?: "google"
        set(value) = prefs.edit().putString(KEY_SEARCH_ENGINE, value).apply()

    var isAdBlockerEnabled: Boolean
        get() = prefs.getBoolean(KEY_AD_BLOCKER, true)
        set(value) = prefs.edit().putBoolean(KEY_AD_BLOCKER, value).apply()

    var isDesktopModeDefault: Boolean
        get() = prefs.getBoolean(KEY_DESKTOP_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DESKTOP_MODE, value).apply()

    var isJavaScriptEnabled: Boolean
        get() = prefs.getBoolean(KEY_JAVASCRIPT, true)
        set(value) = prefs.edit().putBoolean(KEY_JAVASCRIPT, value).apply()

    var isDoNotTrackEnabled: Boolean
        get() = prefs.getBoolean(KEY_DO_NOT_TRACK, true)
        set(value) = prefs.edit().putBoolean(KEY_DO_NOT_TRACK, value).apply()

    companion object {
        private const val KEY_SEARCH_ENGINE = "pref_search_engine"
        private const val KEY_AD_BLOCKER = "pref_ad_blocker"
        private const val KEY_DESKTOP_MODE = "pref_desktop_mode"
        private const val KEY_JAVASCRIPT = "pref_javascript"
        private const val KEY_DO_NOT_TRACK = "pref_do_not_track"
    }
}
