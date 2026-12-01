package com.techcity.techcityassist

import android.content.Context
import android.content.SharedPreferences

/**
 * Persisted view-mode choices for the phone list screen
 * (spec: compact-mode-phone-list).
 *
 * Kept in its own preferences file so the sync-state clear on sign-out and
 * the location preference never touch it: Compact Mode is a layout choice
 * for the device, not account data.
 */
object ViewModePrefs {
    private const val PREFS_NAME = "view_mode_prefs"
    private const val KEY_COMPACT_MODE = "compact_mode"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    /** Whether the phone list should hide the card image column. Defaults to off. */
    fun isCompactMode(context: Context): Boolean {
        return getPrefs(context).getBoolean(KEY_COMPACT_MODE, false)
    }

    fun setCompactMode(context: Context, enabled: Boolean) {
        getPrefs(context).edit().putBoolean(KEY_COMPACT_MODE, enabled).apply()
    }
}
