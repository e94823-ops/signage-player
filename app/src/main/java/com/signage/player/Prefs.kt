package com.signage.player

import android.content.Context

/** Settings stored on the stick, with defaults from app/build.gradle.kts. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("signage", Context.MODE_PRIVATE)

    /** The page to show; empty until someone sets the sign up. */
    var url: String
        get() = sp.getString(KEY_URL, null)?.takeIf { it.isNotBlank() } ?: BuildConfig.DEFAULT_URL
        set(value) = sp.edit().putString(KEY_URL, value.trim()).apply()

    val isConfigured: Boolean
        get() = isValidUrl(url)

    /** Reload the page every N minutes. 0 turns timed reloads off. */
    var reloadMinutes: Int
        get() = sp.getInt(KEY_RELOAD, BuildConfig.DEFAULT_RELOAD_MINUTES)
        set(value) = sp.edit().putInt(KEY_RELOAD, value.coerceAtLeast(0)).apply()

    /** Ask for the desktop version of the page (like Fully Kiosk's "View in Desktop Mode"). */
    var desktopMode: Boolean
        get() = sp.getBoolean(KEY_DESKTOP, BuildConfig.DEFAULT_DESKTOP_MODE)
        set(value) = sp.edit().putBoolean(KEY_DESKTOP, value).apply()

    companion object {
        private const val KEY_URL = "url"
        private const val KEY_RELOAD = "reload_minutes"
        private const val KEY_DESKTOP = "desktop_mode"

        /** Lets people type "example.com" with the remote and still get a working link. */
        fun normalizeUrl(url: String): String {
            val u = url.trim()
            return if (u.isNotEmpty() && !u.lowercase().startsWith("http://") &&
                !u.lowercase().startsWith("https://")
            ) "https://$u" else u
        }

        fun isValidUrl(url: String): Boolean {
            val u = url.trim().lowercase()
            return (u.startsWith("http://") || u.startsWith("https://")) && u.length > 8
        }
    }
}
