package com.ccextractor.uac_companion.Utils

import android.content.Context

object Preferences {

    private const val PREF_NAME = "uac_companion_prefs"
    private const val KEY_SNOOZE_DURATION_MINUTES = "snooze_duration_minutes"
    private const val DEFAULT_SNOOZE_MINUTES = 5

    fun getSnoozeDurationMinutes(context: Context): Int {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getInt(KEY_SNOOZE_DURATION_MINUTES, DEFAULT_SNOOZE_MINUTES)
    }

    fun setSnoozeDurationMinutes(context: Context, minutes: Int) {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        prefs.edit().putInt(KEY_SNOOZE_DURATION_MINUTES, minutes).apply()
    }
}
