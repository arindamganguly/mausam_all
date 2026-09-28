package com.example.data.remote

import com.example.data.remote.dto.OpenMeteoMarineResponseDto
import com.example.data.remote.dto.OpenMeteoResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenMeteoApiService {

    @GET("v1/forecast")
    suspend fun getForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,apparent_temperature,is_day,precipitation,rain,weather_code,surface_pressure,wind_speed_10m,wind_direction_10m",
        @Query("hourly") hourly: String = "temperature_2m,relative_humidity_2m,precipitation_probability,weather_code,wind_speed_10m,uv_index,soil_moisture_0_to_1cm,soil_moisture_1_to_3cm,soil_temperature_0_to_7cm,et0_fao_evapotranspiration",
        @Query("daily") daily: String = "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,uv_index_max,precipitation_sum,precipitation_probability_max",
        @Query("timezone") timezone: String = "auto",
        @Query("forecast_days") forecastDays: Int = 7
    ): OpenMeteoResponseDto

    @GET("v1/marine")
    suspend fun getMarineForecast(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("hourly") hourly: String = "wave_height,wave_direction,wave_period,swell_wave_height,swell_wave_period,swell_wave_direction",
        @Query("timezone") timezone: String = "auto"
    ): OpenMeteoMarineResponseDto
}

