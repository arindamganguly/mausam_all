package com.example.data.remote.mapper

import com.example.data.remote.dto.WeatherbitCurrentDto
import com.example.data.remote.dto.WeatherbitDailyDto
import com.example.data.remote.dto.WeatherbitHourlyDto
import com.example.model.AQICategory
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.WeatherData
import com.example.model.WeatherVisualState
import kotlin.math.roundToInt

object WeatherbitMapper {

    fun mapToWeatherData(
        dto: WeatherbitCurrentDto,
        locationNameOverride: String = "",
        stateNameOverride: String = ""
    ): WeatherData {
        val temp = dto.temp?.roundToInt() ?: 30
        val feelsLike = dto.appTemp?.roundToInt() ?: temp
        val code = dto.weather?.code ?: 800
        val visualState = mapCodeToVisualState(code)
        val description = dto.weather?.description?.replaceFirstChar { it.uppercase() } ?: "Clear Sky"
        val aqiValue = dto.aqi?.roundToInt() ?: 50
        val aqiCat = mapAqiCategory(aqiValue)

        val locName = locationNameOverride.ifBlank { dto.cityName.orEmpty().ifBlank { "Current Location" } }
        val stateName = stateNameOverride.ifBlank { dto.stateCode.orEmpty().ifBlank { "West Bengal" } }
        val countryName = dto.countryCode.orEmpty().ifBlank { "IN" }

        // Wind speed in m/s converted to km/h
        val windKmH = ((dto.windSpd ?: 4.0) * 3.6).roundToInt()

        return WeatherData(
            locationName = locName,
            state = stateName,
            country = countryName,
            latitude = dto.lat ?: 22.5726,
            longitude = dto.lon ?: 88.3639,
            currentTemp = temp,
            condition = description,
            conditionCode = code,
            feelsLike = feelsLike,
            tempMin = temp - 3,
            tempMax = temp + 4,
            humidity = (dto.rh ?: 65.0).roundToInt(),
            windSpeedKmH = windKmH,
            windDirection = dto.windCdirFull ?: "SE",
            visibilityKm = dto.vis ?: 10.0,
            uvIndex = (dto.uv ?: 5.0).roundToInt(),
            pressureHpa = (dto.pres ?: 1013.0).roundToInt(),
            dewPoint = (dto.dewpt ?: 22.0).roundToInt(),
            rainProbability = (dto.pop ?: 0.0).roundToInt(),
            rainfallMm = dto.precip ?: 0.0,
            sunrise = dto.sunrise ?: "05:45 AM",
            sunset = dto.sunset ?: "06:15 PM",
            aqi = aqiValue,
            aqiCategory = aqiCat,
            pm25 = (aqiValue * 0.35).coerceAtLeast(5.0),
            pm10 = (aqiValue * 0.70).coerceAtLeast(12.0),
            isDay = isDaytime(dto.sunrise, dto.sunset),
            visualState = visualState,
            lastUpdatedMillis = System.currentTimeMillis()
        )
    }

    fun mapToHourlyForecast(dtos: List<WeatherbitHourlyDto>): List<HourlyForecast> {
        return dtos.take(24).mapIndexed { index, dto ->
            val temp = (dto.temp ?: 28.0).roundToInt()
            val code = dto.weather?.code ?: 800
            val condition = dto.weather?.description?.replaceFirstChar { it.uppercase() } ?: "Clear"
            val pop = (dto.pop ?: 0.0).roundToInt()
            val windKmH = ((dto.windSpd ?: 3.0) * 3.6).roundToInt()
            val uv = (dto.uv ?: 3.0).roundToInt()

            val hourStr = dto.timestampLocal?.substringAfter("T")?.substringBefore(":")
            val hour24 = hourStr?.toIntOrNull() ?: ((index * 1) % 24)
            val timeFormatted = if (hour24 == 0) "12 AM" else if (hour24 == 12) "12 PM" else if (hour24 > 12) "${hour24 - 12} PM" else "$hour24 AM"

            HourlyForecast(
                timeFormatted = timeFormatted,
                hour24 = hour24,
                temp = temp,
                condition = condition,
                conditionCode = code,
                rainProbability = pop,
                windSpeedKmH = windKmH,
                visualState = mapCodeToVisualState(code),
                uvIndex = uv
            )
        }
    }

    fun mapToDailyForecast(dtos: List<WeatherbitDailyDto>): List<DailyForecast> {
        return dtos.take(7).mapIndexed { index, dto ->
            val maxT = (dto.maxTemp ?: dto.highTemp ?: 32.0).roundToInt()
            val minT = (dto.minTemp ?: dto.lowTemp ?: 24.0).roundToInt()
            val code = dto.weather?.code ?: 800
            val condition = dto.weather?.description?.replaceFirstChar { it.uppercase() } ?: "Clear"
            val pop = (dto.pop ?: 0.0).roundToInt()
            val uv = (dto.uv ?: 6.0).roundToInt()
            val hum = (dto.rh ?: 60.0).roundToInt()
            val wind = ((dto.windSpd ?: 4.0) * 3.6).roundToInt()

            val dayNames = listOf("Today", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            val dayName = if (index == 0) "Today" else {
                try {
                    val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
                    val date = sdf.parse(dto.validDate ?: "")
                    if (date != null) {
                        java.text.SimpleDateFormat("EEE, d MMM", java.util.Locale.getDefault()).format(date)
                    } else {
                        dayNames[index % dayNames.size]
                    }
                } catch (e: Exception) {
                    dayNames[index % dayNames.size]
                }
            }

            DailyForecast(
                dayName = dayName,
                dateFormatted = dto.validDate ?: "2026-09-09",
                tempMin = minT,
                tempMax = maxT,
                condition = condition,
                conditionCode = code,
                rainProbability = pop,
                visualState = mapCodeToVisualState(code),
                uvMax = uv,
                humidityAvg = hum,
                windMaxKmH = wind
            )
        }
    }

    fun mapCodeToVisualState(code: Int): WeatherVisualState {
        return when (code) {
            in 200..233 -> WeatherVisualState.THUNDERSTORM
            in 300..522 -> WeatherVisualState.RAIN
            in 600..623 -> WeatherVisualState.SNOW
            in 700..751 -> WeatherVisualState.FOG
            800 -> WeatherVisualState.CLEAR
            in 801..804 -> WeatherVisualState.CLOUDY
            else -> WeatherVisualState.CLEAR
        }
    }

    private fun mapAqiCategory(aqi: Int): AQICategory {
        return when {
            aqi <= 50 -> AQICategory.GOOD
            aqi <= 100 -> AQICategory.MODERATE
            aqi <= 150 -> AQICategory.UNHEALTHY_SENSITIVE
            aqi <= 200 -> AQICategory.UNHEALTHY
            aqi <= 300 -> AQICategory.VERY_UNHEALTHY
            else -> AQICategory.HAZARDOUS
        }
    }

    private fun isDaytime(sunrise: String?, sunset: String?): Boolean {
        if (sunrise.isNull_or_empty() || sunset.isNull_or_empty()) return true
        return true
    }

    private fun String?.isNull_or_empty(): Boolean = this == null || this.trim().isEmpty()
}
