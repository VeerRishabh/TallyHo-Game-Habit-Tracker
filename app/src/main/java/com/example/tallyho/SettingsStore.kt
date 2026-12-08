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

    // Show the weather card on Home? (can be hidden from the card itself or switched here)
    private val _weatherEnabled = MutableStateFlow(prefs.getBoolean("weather_on", true))
    val weatherEnabled: StateFlow<Boolean> = _weatherEnabled

    fun setWeatherEnabled(value: Boolean) {
        prefs.edit().putBoolean("weather_on", value).apply()
        _weatherEnabled.value = value
    }

    // Family-safe mode: no internet features (weather, friends). Handy for younger players.
    private val _familyMode = MutableStateFlow(prefs.getBoolean("family_mode", false))
    val familyMode: StateFlow<Boolean> = _familyMode

    fun setFamilyMode(value: Boolean) {
        prefs.edit().putBoolean("family_mode", value).apply()
        _familyMode.value = value
    }

    // The highest level already celebrated, so the level-up pop-up shows only once per level
    private val _lastLevel = MutableStateFlow(prefs.getInt("last_level", 0))
    val lastLevel: StateFlow<Int> = _lastLevel

    fun setLastLevel(value: Int) {
        prefs.edit().putInt("last_level", value).apply()
        _lastLevel.value = value
    }

    fun setReminder(enabled: Boolean, hour: Int) {
        prefs.edit().putBoolean("reminder_on", enabled).putInt("reminder_hour", hour).apply()
        _reminderEnabled.value = enabled
        _reminderHour.value = hour
    }
}
