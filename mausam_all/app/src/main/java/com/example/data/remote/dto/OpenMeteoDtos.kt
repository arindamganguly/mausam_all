package com.example.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class OpenMeteoResponseDto(
    @Json(name = "latitude") val latitude: Double? = 0.0,
    @Json(name = "longitude") val longitude: Double? = 0.0,
    @Json(name = "timezone") val timezone: String? = "",
    @Json(name = "current") val current: OpenMeteoCurrentDto? = null,
    @Json(name = "hourly") val hourly: OpenMeteoHourlyDto? = null,
    @Json(name = "daily") val daily: OpenMeteoDailyDto? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoCurrentDto(
    @Json(name = "time") val time: String? = "",
    @Json(name = "temperature_2m") val temperature: Double? = 0.0,
    @Json(name = "relative_humidity_2m") val humidity: Double? = 0.0,
    @Json(name = "apparent_temperature") val apparentTemperature: Double? = 0.0,
    @Json(name = "is_day") val isDay: Int? = 1,
    @Json(name = "precipitation") val precipitation: Double? = 0.0,
    @Json(name = "rain") val rain: Double? = 0.0,
    @Json(name = "weather_code") val weatherCode: Int? = 0,
    @Json(name = "surface_pressure") val surfacePressure: Double? = 1013.0,
    @Json(name = "wind_speed_10m") val windSpeed: Double? = 0.0,
    @Json(name = "wind_direction_10m") val windDirection: Double? = 0.0
)

@JsonClass(generateAdapter = true)
data class OpenMeteoHourlyDto(
    @Json(name = "time") val time: List<String>? = emptyList(),
    @Json(name = "temperature_2m") val temperature: List<Double>? = emptyList(),
    @Json(name = "relative_humidity_2m") val humidity: List<Double>? = emptyList(),
    @Json(name = "precipitation_probability") val precipitationProbability: List<Double>? = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int>? = emptyList(),
    @Json(name = "wind_speed_10m") val windSpeed: List<Double>? = emptyList(),
    @Json(name = "uv_index") val uvIndex: List<Double>? = emptyList(),
    @Json(name = "soil_moisture_0_to_1cm") val soilMoisture0to1cm: List<Double>? = emptyList(),
    @Json(name = "soil_moisture_1_to_3cm") val soilMoisture1to3cm: List<Double>? = emptyList(),
    @Json(name = "soil_temperature_0_to_7cm") val soilTemp0to7cm: List<Double>? = emptyList(),
    @Json(name = "et0_fao_evapotranspiration") val evapotranspiration: List<Double>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class OpenMeteoDailyDto(
    @Json(name = "time") val time: List<String>? = emptyList(),
    @Json(name = "weather_code") val weatherCode: List<Int>? = emptyList(),
    @Json(name = "temperature_2m_max") val tempMax: List<Double>? = emptyList(),
    @Json(name = "temperature_2m_min") val tempMin: List<Double>? = emptyList(),
    @Json(name = "sunrise") val sunrise: List<String>? = emptyList(),
    @Json(name = "sunset") val sunset: List<String>? = emptyList(),
    @Json(name = "uv_index_max") val uvMax: List<Double>? = emptyList(),
    @Json(name = "precipitation_sum") val precipitationSum: List<Double>? = emptyList(),
    @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Double>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class OpenMeteoMarineResponseDto(
    @Json(name = "latitude") val latitude: Double? = 0.0,
    @Json(name = "longitude") val longitude: Double? = 0.0,
    @Json(name = "hourly") val hourly: OpenMeteoMarineHourlyDto? = null
)

@JsonClass(generateAdapter = true)
data class OpenMeteoMarineHourlyDto(
    @Json(name = "time") val time: List<String>? = emptyList(),
    @Json(name = "wave_height") val waveHeight: List<Double>? = emptyList(),
    @Json(name = "wave_direction") val waveDirection: List<Double>? = emptyList(),
    @Json(name = "wave_period") val wavePeriod: List<Double>? = emptyList(),
    @Json(name = "swell_wave_height") val swellWaveHeight: List<Double>? = emptyList(),
    @Json(name = "swell_wave_period") val swellWavePeriod: List<Double>? = emptyList(),
    @Json(name = "swell_wave_direction") val swellWaveDirection: List<Double>? = emptyList()
)

