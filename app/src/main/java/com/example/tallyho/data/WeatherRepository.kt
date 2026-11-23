package com.example.tallyho.data

import android.content.Context
import com.example.tallyho.network.ForecastApi
import com.example.tallyho.network.GeocodingApi
import kotlinx.coroutines.CancellationException
import kotlin.math.roundToInt

/** What we show on the Today screen. [queryCity] is what the user typed; [city] is the official name found. */
data class Weather(
    val queryCity: String,
    val city: String,
    val temperatureC: Int,
    val description: String,
    val emoji: String,
    val outdoorFriendly: Boolean,
    val fetchedAtMillis: Long,
    /** Wet, snowy, stormy, freezing or very hot: checking in anyway earns the weather bonus XP. */
    val harsh: Boolean = false
)

sealed interface WeatherResult {
    /** [stale] = true when we couldn't reach the network and are showing the last saved weather. */
    data class Success(val weather: Weather, val stale: Boolean) : WeatherResult
    object CityNotFound : WeatherResult
    object Unavailable : WeatherResult
}

interface WeatherCache {
    fun load(): Weather?
    fun save(weather: Weather)
}

class SharedPrefsWeatherCache(context: Context) : WeatherCache {
    private val prefs = context.getSharedPreferences("weather_cache", Context.MODE_PRIVATE)

    override fun load(): Weather? {
        val query = prefs.getString("query", null) ?: return null
        return Weather(
            queryCity = query,
            city = prefs.getString("city", query) ?: query,
            temperatureC = prefs.getInt("temp", 0),
            description = prefs.getString("desc", "") ?: "",
            emoji = prefs.getString("emoji", "") ?: "",
            outdoorFriendly = prefs.getBoolean("outdoor", false),
            fetchedAtMillis = prefs.getLong("time", 0L),
            harsh = prefs.getBoolean("harsh", false)
        )
    }

    override fun save(weather: Weather) {
        prefs.edit()
            .putString("query", weather.queryCity).putString("city", weather.city)
            .putInt("temp", weather.temperatureC).putString("desc", weather.description)
            .putString("emoji", weather.emoji).putBoolean("outdoor", weather.outdoorFriendly)
            .putLong("time", weather.fetchedAtMillis).putBoolean("harsh", weather.harsh).apply()
    }
}

/** Turns Open-Meteo's WMO weather codes into text + emoji. Pure function, easy to test. */
object WeatherCodes {
    fun describe(code: Int): Pair<String, String> = when (code) {
        0 -> "Clear sky" to "\u2600\uFE0F"
        1 -> "Mainly clear" to "\uD83C\uDF24\uFE0F"
        2 -> "Partly cloudy" to "\u26C5"
        3 -> "Overcast" to "\u2601\uFE0F"
        45, 48 -> "Fog" to "\uD83C\uDF2B\uFE0F"
        in 51..57 -> "Drizzle" to "\uD83C\uDF26\uFE0F"
        in 61..67 -> "Rain" to "\uD83C\uDF27\uFE0F"
        in 71..77 -> "Snow" to "\u2744\uFE0F"
        in 80..82 -> "Rain showers" to "\uD83C\uDF26\uFE0F"
        85, 86 -> "Snow showers" to "\uD83C\uDF28\uFE0F"
        in 95..99 -> "Thunderstorm" to "\u26C8\uFE0F"
        else -> "Unknown" to "\uD83C\uDF21\uFE0F"
    }

    /** Dry-ish (clear to overcast) and a comfortable temperature -> suggest outdoor habits. */
    fun isOutdoorFriendly(code: Int, temperatureC: Int): Boolean = code in 0..3 && temperatureC in 5..30

    /** Drizzle or worse (codes 51+), freezing, or very hot. */
    fun isHarsh(code: Int, temperatureC: Int): Boolean = code >= 51 || temperatureC <= 0 || temperatureC >= 32
}

/**
 * Offline-first weather:
 * 1. cached weather for this city younger than 30 minutes -> use it (no network)
 * 2. otherwise: geocode the city name, then fetch the current weather, and cache it
 * 3. if the network fails -> show the last cached weather marked as stale, or Unavailable
 */
class WeatherRepository(
    private val geocoding: GeocodingApi,
    private val forecast: ForecastApi,
    private val cache: WeatherCache,
    private val now: () -> Long = { System.currentTimeMillis() }
) {
    suspend fun weatherFor(city: String, forceRefresh: Boolean = false): WeatherResult {
        val cached = cache.load()?.takeIf { it.queryCity.equals(city, ignoreCase = true) }
        if (cached != null && !forceRefresh && now() - cached.fetchedAtMillis < FRESH_MILLIS) {
            return WeatherResult.Success(cached, stale = false)
        }

        return try {
            val place = geocoding.search(city, 1).results?.firstOrNull()
                ?: return WeatherResult.CityNotFound
            val current = forecast.current(
                place.latitude, place.longitude, "temperature_2m,weather_code", "auto"
            ).current ?: return fallback(cached)

            val temp = current.temperature.roundToInt()
            val (description, emoji) = WeatherCodes.describe(current.weatherCode)
            val weather = Weather(
                queryCity = city,
                city = place.name.ifBlank { city },
                temperatureC = temp,
                description = description,
                emoji = emoji,
                outdoorFriendly = WeatherCodes.isOutdoorFriendly(current.weatherCode, temp),
                fetchedAtMillis = now(),
                harsh = WeatherCodes.isHarsh(current.weatherCode, temp)
            )
            cache.save(weather)
            WeatherResult.Success(weather, stale = false)
        } catch (e: CancellationException) {
            throw e // never swallow coroutine cancellation
        } catch (e: Exception) {
            fallback(cached) // no internet, timeout, server error, bad JSON...
        }
    }

    private fun fallback(cached: Weather?): WeatherResult =
        if (cached != null) WeatherResult.Success(cached, stale = true) else WeatherResult.Unavailable

    companion object { const val FRESH_MILLIS = 30 * 60 * 1000L }
}
