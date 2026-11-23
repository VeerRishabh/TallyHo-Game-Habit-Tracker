package com.example.tallyho

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Tiny wrapper around SharedPreferences that exposes values as StateFlows for Compose. */
class SettingsStore(context: Context, defaultDark: Boolean) {
    private val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)

    // First launch follows the phone's theme; after that the user's choice wins.
    private val _dark = MutableStateFlow(prefs.getBoolean("dark", defaultDark))
    val darkTheme: StateFlow<Boolean> = _dark

    fun setDark(value: Boolean) {
        prefs.edit().putBoolean("dark", value).apply()
        _dark.value = value
    }

    // City used for the weather card (empty until the user sets one)
    private val _city = MutableStateFlow(prefs.getString("city", "") ?: "")
    val city: StateFlow<String> = _city

    fun setCity(value: String) {
        prefs.edit().putString("city", value).apply()
        _city.value = value
    }

    private val _reminderEnabled = MutableStateFlow(prefs.getBoolean("reminder_on", false))
    val reminderEnabled: StateFlow<Boolean> = _reminderEnabled

    private val _reminderHour = MutableStateFlow(prefs.getInt("reminder_hour", 20))
    val reminderHour: StateFlow<Int> = _reminderHour

    fun setReminder(enabled: Boolean, hour: Int) {
        prefs.edit().putBoolean("reminder_on", enabled).putInt("reminder_hour", hour).apply()
        _reminderEnabled.value = enabled
        _reminderHour.value = hour
    }
}
