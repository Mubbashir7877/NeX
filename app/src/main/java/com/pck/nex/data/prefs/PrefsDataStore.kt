package com.pck.nex.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "nex_prefs")

object PrefsKeys {
    // Minutes since midnight local, e.g., 21:30 = 21*60 + 30
    val PLAN_REMINDER_MIN = intPreferencesKey("plan_reminder_min")
    // Enable/disable the daily planning reminder
    val PLAN_REMINDER_ENABLED = intPreferencesKey("plan_reminder_enabled")

    // Persisted content URI string for custom library background image
    val LIBRARY_BACKGROUND_URI = stringPreferencesKey("library_background_uri")

    // ISO date (yyyy-MM-dd) the widget was last known to be showing; used to detect
    // a midnight rollover that AlarmManager/broadcast missed.
    val WIDGET_LAST_SHOWN_DATE = stringPreferencesKey("widget_last_shown_date")
}

class PrefsDataStore(private val context: Context) {
    val reminderMinuteOfDay = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.PLAN_REMINDER_MIN] ?: (21 * 60) // default 9:00 PM
    }

    val reminderEnabled = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.PLAN_REMINDER_ENABLED] ?: 1 // 1 = enabled, 0 = disabled
    }

    val libraryBackgroundUri = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.LIBRARY_BACKGROUND_URI]
    }

    val widgetLastShownDate = context.dataStore.data.map { prefs ->
        prefs[PrefsKeys.WIDGET_LAST_SHOWN_DATE]
    }

    suspend fun setReminderMinuteOfDay(minute: Int) {
        context.dataStore.edit { it[PrefsKeys.PLAN_REMINDER_MIN] = minute }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PrefsKeys.PLAN_REMINDER_ENABLED] = if (enabled) 1 else 0 }
    }

    suspend fun setLibraryBackgroundUri(uri: String?) {
        context.dataStore.edit { prefs ->
            if (uri.isNullOrBlank()) {
                prefs.remove(PrefsKeys.LIBRARY_BACKGROUND_URI)
            } else {
                prefs[PrefsKeys.LIBRARY_BACKGROUND_URI] = uri
            }
        }
    }

    suspend fun setWidgetLastShownDate(isoDate: String) {
        context.dataStore.edit { it[PrefsKeys.WIDGET_LAST_SHOWN_DATE] = isoDate }
    }
}