package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenMeteoResponse(
    val current: OpenMeteoCurrent? = null,
    val hourly: OpenMeteoHourly? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrent(
    @Json(name = "temperature_2m") val temperature2m: Double = 0.0,
    @Json(name = "relative_humidity_2m") val humidity: Int = 0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double = 0.0,
    @Json(name = "weather_code") val weatherCode: Int = 0,
    @Json(name = "wind_speed_10m") val windSpeed: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class OpenMeteoHourly(
    @Json(name = "precipitation_probability") val precipitationProbability: List<Int> = emptyList()
)

interface OpenMeteoService {
    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,weather_code,wind_speed_10m",
        @Query("hourly") hourly: String = "precipitation_probability",
        @Query("forecast_days") forecastDays: Int = 1,
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoResponse
}

object WeatherClient {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    val api: OpenMeteoService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(okHttp)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenMeteoService::class.java)
    }

    fun weatherCodeToUzbek(code: Int): String = when (code) {
        0 -> "Ochiq havo"
        1 -> "Asosan ochiq"
        2 -> "Qisman bulutli"
        3 -> "Bulutli"
        45, 48 -> "Tuman"
        51, 53, 55 -> "Mayda yomg‘ir"
        56, 57 -> "Muzlovchi yomg‘ir"
        61 -> "Yengil yomg‘ir"
        63 -> "Yomg‘ir"
        65 -> "Kuchli yomg‘ir"
        71, 73, 75 -> "Qor"
        77 -> "Qor uchqunlari"
        80, 81, 82 -> "Jala"
        85, 86 -> "Qor bo‘roni"
        95, 96, 99 -> "Momaqaldiroq"
        else -> "O‘zgaruvchan"
    }
}
