package com.example.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WeatherbitCurrentResponseDto(
    @Json(name = "count") val count: Int? = 0,
    @Json(name = "data") val data: List<WeatherbitCurrentDto>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class WeatherbitCurrentDto(
    @Json(name = "temp") val temp: Double? = 0.0,
    @Json(name = "app_temp") val appTemp: Double? = 0.0,
    @Json(name = "city_name") val cityName: String? = "",
    @Json(name = "state_code") val stateCode: String? = "",
    @Json(name = "country_code") val countryCode: String? = "",
    @Json(name = "lat") val lat: Double? = 0.0,
    @Json(name = "lon") val lon: Double? = 0.0,
    @Json(name = "rh") val rh: Double? = 0.0,
    @Json(name = "pres") val pres: Double? = 0.0,
    @Json(name = "slp") val slp: Double? = 0.0,
    @Json(name = "wind_spd") val windSpd: Double? = 0.0,
    @Json(name = "wind_cdir_full") val windCdirFull: String? = "",
    @Json(name = "wind_dir") val windDir: Double? = 0.0,
    @Json(name = "clouds") val clouds: Double? = 0.0,
    @Json(name = "vis") val vis: Double? = 0.0,
    @Json(name = "uv") val uv: Double? = 0.0,
    @Json(name = "aqi") val aqi: Double? = 0.0,
    @Json(name = "pop") val pop: Double? = 0.0,
    @Json(name = "precip") val precip: Double? = 0.0,
    @Json(name = "snow") val snow: Double? = 0.0,
    @Json(name = "dewpt") val dewpt: Double? = 0.0,
    @Json(name = "weather") val weather: WeatherbitWeatherInfoDto? = null,
    @Json(name = "datetime") val datetime: String? = "",
    @Json(name = "ob_time") val obTime: String? = "",
    @Json(name = "sunrise") val sunrise: String? = "",
    @Json(name = "sunset") val sunset: String? = ""
)

@JsonClass(generateAdapter = true)
data class WeatherbitWeatherInfoDto(
    @Json(name = "icon") val icon: String? = "",
    @Json(name = "code") val code: Int? = 800,
    @Json(name = "description") val description: String? = ""
)

@JsonClass(generateAdapter = true)
data class WeatherbitForecastResponseDto(
    @Json(name = "city_name") val cityName: String? = "",
    @Json(name = "state_code") val stateCode: String? = "",
    @Json(name = "country_code") val countryCode: String? = "",
    @Json(name = "data") val data: List<WeatherbitDailyDto>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class WeatherbitDailyDto(
    @Json(name = "valid_date") val validDate: String? = "",
    @Json(name = "ts") val ts: Long? = 0L,
    @Json(name = "temp") val temp: Double? = 0.0,
    @Json(name = "max_temp") val maxTemp: Double? = 0.0,
    @Json(name = "min_temp") val minTemp: Double? = 0.0,
    @Json(name = "high_temp") val highTemp: Double? = 0.0,
    @Json(name = "low_temp") val lowTemp: Double? = 0.0,
    @Json(name = "pop") val pop: Double? = 0.0,
    @Json(name = "precip") val precip: Double? = 0.0,
    @Json(name = "snow") val snow: Double? = 0.0,
    @Json(name = "wind_spd") val windSpd: Double? = 0.0,
    @Json(name = "rh") val rh: Double? = 0.0,
    @Json(name = "uv") val uv: Double? = 0.0,
    @Json(name = "weather") val weather: WeatherbitWeatherInfoDto? = null
)

@JsonClass(generateAdapter = true)
data class WeatherbitHourlyResponseDto(
    @Json(name = "city_name") val cityName: String? = "",
    @Json(name = "data") val data: List<WeatherbitHourlyDto>? = emptyList()
)

@JsonClass(generateAdapter = true)
data class WeatherbitHourlyDto(
    @Json(name = "timestamp_local") val timestampLocal: String? = "",
    @Json(name = "datetime") val datetime: String? = "",
    @Json(name = "temp") val temp: Double? = 0.0,
    @Json(name = "app_temp") val appTemp: Double? = 0.0,
    @Json(name = "pop") val pop: Double? = 0.0,
    @Json(name = "precip") val precip: Double? = 0.0,
    @Json(name = "rh") val rh: Double? = 0.0,
    @Json(name = "uv") val uv: Double? = 0.0,
    @Json(name = "wind_spd") val windSpd: Double? = 0.0,
    @Json(name = "weather") val weather: WeatherbitWeatherInfoDto? = null
)
