package com.example.gandha_siri.utils

import android.content.Context

object AlertTracker {
    private const val PREFS = "gandha_siri_alerts"
    private const val KEY_ALERT_COUNT = "alert_count"

    fun increment(context: Context): Int {
        val next = count(context) + 1
        prefs(context).edit().putInt(KEY_ALERT_COUNT, next).apply()
        return next
    }

    fun count(context: Context): Int {
        return prefs(context).getInt(KEY_ALERT_COUNT, 0)
    }

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
