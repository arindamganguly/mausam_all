package com.example.data.remote

import com.example.data.remote.dto.WeatherbitCurrentResponseDto
import com.example.data.remote.dto.WeatherbitForecastResponseDto
import com.example.data.remote.dto.WeatherbitHourlyResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherbitApiService {

    /**
     * Current Weather API
     * Returns real-time weather observations for given latitude and longitude.
     */
    @GET("v2.0/current")
    suspend fun getCurrentWeather(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("key") apiKey: String
    ): WeatherbitCurrentResponseDto

    /**
     * 16-Day Daily Weather Forecast API
     * Returns daily weather predictions up to 16 days.
     */
    @GET("v2.0/forecast/daily")
    suspend fun getDailyForecast(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("key") apiKey: String,
        @Query("days") days: Int = 7
    ): WeatherbitForecastResponseDto

    /**
     * Hourly Weather Forecast API
     * Returns hourly forecasts up to 120 hours.
     */
    @GET("v2.0/forecast/hourly")
    suspend fun getHourlyForecast(
        @Query("lat") lat: Double,
        @Query("lon") lon: Double,
        @Query("key") apiKey: String,
        @Query("hours") hours: Int = 24
    ): WeatherbitHourlyResponseDto
}
