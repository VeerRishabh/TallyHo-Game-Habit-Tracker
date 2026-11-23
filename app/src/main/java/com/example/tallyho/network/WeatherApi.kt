package com.example.tallyho.network

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// ---------- JSON shapes (Open-Meteo, free, no API key) ----------

/** https://geocoding-api.open-meteo.com/v1/search?name=London&count=1 */
data class GeocodingResponse(val results: List<GeoResult>? = null)

data class GeoResult(
    val name: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val country: String? = null
)

/** https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=temperature_2m,weather_code */
data class ForecastResponse(val current: CurrentDto? = null)

data class CurrentDto(
    @SerializedName("temperature_2m") val temperature: Double = 0.0,
    @SerializedName("weather_code") val weatherCode: Int = 0
)

// ---------- Retrofit interfaces ----------

/** Step 1: turn a city name into coordinates. */
interface GeocodingApi {
    @GET("v1/search")
    suspend fun search(@Query("name") name: String, @Query("count") count: Int): GeocodingResponse
}

/** Step 2: ask for the current weather at those coordinates. */
interface ForecastApi {
    @GET("v1/forecast")
    suspend fun current(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String,
        @Query("timezone") timezone: String
    ): ForecastResponse
}

/** The two APIs live on different hosts, so we build one Retrofit instance for each. */
object WeatherService {
    private fun retrofit(baseUrl: String) = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create()) // JSON -> Kotlin objects
        .build()

    val geocodingApi: GeocodingApi by lazy {
        retrofit("https://geocoding-api.open-meteo.com/").create(GeocodingApi::class.java)
    }
    val forecastApi: ForecastApi by lazy {
        retrofit("https://api.open-meteo.com/").create(ForecastApi::class.java)
    }
}
