package com.example.tallyho.data

import com.example.tallyho.network.CurrentDto
import com.example.tallyho.network.ForecastApi
import com.example.tallyho.network.ForecastResponse
import com.example.tallyho.network.GeoResult
import com.example.tallyho.network.GeocodingApi
import com.example.tallyho.network.GeocodingResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** Fakes: no internet or device needed. */
class FakeGeocodingApi(
    var results: List<GeoResult>? = listOf(GeoResult("London", 51.5, -0.12, "UK")),
    var error: Exception? = null
) : GeocodingApi {
    var calls = 0
    override suspend fun search(name: String, count: Int): GeocodingResponse {
        calls++
        error?.let { throw it }
        return GeocodingResponse(results)
    }
}

class FakeForecastApi(
    var current: CurrentDto? = CurrentDto(temperature = 12.4, weatherCode = 2),
    var error: Exception? = null
) : ForecastApi {
    var calls = 0
    override suspend fun current(latitude: Double, longitude: Double, current: String, timezone: String): ForecastResponse {
        calls++
        error?.let { throw it }
        return ForecastResponse(this.current)
    }
}

class FakeWeatherCache(var stored: Weather? = null) : WeatherCache {
    override fun load(): Weather? = stored
    override fun save(weather: Weather) { stored = weather }
}

class WeatherRepositoryTest {
    private var time = 1_000_000L
    private val geo = FakeGeocodingApi()
    private val forecast = FakeForecastApi()
    private val cache = FakeWeatherCache()
    private fun repo() = WeatherRepository(geo, forecast, cache) { time }

    private fun cachedWeather(query: String = "london", fetchedAt: Long = time) =
        Weather(query, "London", 9, "Rain", "x", false, fetchedAt)

    @Test
    fun fetchesRoundsAndCaches() {
        runBlocking {
            val result = repo().weatherFor("london") as WeatherResult.Success
            assertEquals("London", result.weather.city)
            assertEquals(12, result.weather.temperatureC)
            assertEquals("Partly cloudy", result.weather.description)
            assertFalse(result.stale)
            assertEquals("london", cache.stored?.queryCity)
        }
    }

    @Test
    fun freshCacheMeansNoNetworkCalls() {
        runBlocking {
            cache.stored = cachedWeather(fetchedAt = time - 10 * 60 * 1000)
            val result = repo().weatherFor("London") as WeatherResult.Success
            assertEquals(9, result.weather.temperatureC)
            assertEquals(0, geo.calls)
            assertEquals(0, forecast.calls)
        }
    }

    @Test
    fun oldCacheIsRefreshed() {
        runBlocking {
            cache.stored = cachedWeather(fetchedAt = time - 31 * 60 * 1000)
            val result = repo().weatherFor("london") as WeatherResult.Success
            assertEquals(12, result.weather.temperatureC)
            assertEquals(1, forecast.calls)
        }
    }

    @Test
    fun forceRefreshBypassesFreshCache() {
        runBlocking {
            cache.stored = cachedWeather()
            repo().weatherFor("london", forceRefresh = true)
            assertEquals(1, forecast.calls)
        }
    }

    @Test
    fun differentCityIgnoresCache() {
        runBlocking {
            cache.stored = cachedWeather(query = "paris")
            repo().weatherFor("london")
            assertEquals(1, geo.calls)
        }
    }

    @Test
    fun unknownCityReturnsCityNotFound() {
        runBlocking {
            geo.results = null
            assertTrue(repo().weatherFor("zzzzzz") is WeatherResult.CityNotFound)
            assertEquals(0, forecast.calls)
        }
    }

    @Test
    fun offlineWithCacheShowsStaleWeather() {
        runBlocking {
            cache.stored = cachedWeather(fetchedAt = time - 5 * 60 * 60 * 1000)
            geo.error = IOException("no internet")
            val result = repo().weatherFor("london") as WeatherResult.Success
            assertTrue(result.stale)
            assertEquals(9, result.weather.temperatureC)
        }
    }

    @Test
    fun offlineWithoutCacheIsUnavailable() {
        runBlocking {
            forecast.error = IOException("timeout")
            assertTrue(repo().weatherFor("london") is WeatherResult.Unavailable)
        }
    }

    @Test
    fun weatherCodesAndOutdoorRule() {
        assertEquals("Clear sky", WeatherCodes.describe(0).first)
        assertEquals("Rain", WeatherCodes.describe(63).first)
        assertEquals("Thunderstorm", WeatherCodes.describe(95).first)
        assertTrue(WeatherCodes.isOutdoorFriendly(1, 18))
        assertFalse(WeatherCodes.isOutdoorFriendly(63, 18)) // raining
        assertFalse(WeatherCodes.isOutdoorFriendly(0, 0))   // too cold
        assertFalse(WeatherCodes.isOutdoorFriendly(0, 35))  // too hot
        assertTrue(WeatherCodes.isHarsh(63, 10))   // rain
        assertTrue(WeatherCodes.isHarsh(0, -2))    // freezing
        assertFalse(WeatherCodes.isHarsh(1, 18))   // pleasant
    }
}
