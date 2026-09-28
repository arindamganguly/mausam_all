package com.example.data.remote.mapper

import com.example.data.remote.dto.OpenMeteoDailyDto
import com.example.data.remote.dto.OpenMeteoHourlyDto
import com.example.data.remote.dto.OpenMeteoResponseDto
import com.example.model.AQICategory
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.WeatherData
import com.example.model.WeatherVisualState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.roundToInt

object OpenMeteoMapper {

    fun mapToWeatherData(
        dto: OpenMeteoResponseDto,
        locationName: String,
        stateName: String
    ): WeatherData {
        val curr = dto.current
        val daily = dto.daily

        val temp = curr?.temperature?.roundToInt() ?: 28
        val feelsLike = curr?.apparentTemperature?.roundToInt() ?: temp
        val code = curr?.weatherCode ?: 0
        val visualState = mapWmoCodeToVisualState(code)
        val condition = mapWmoCodeToDescription(code)

        val tempMax = daily?.tempMax?.firstOrNull()?.roundToInt() ?: (temp + 3)
        val tempMin = daily?.tempMin?.firstOrNull()?.roundToInt() ?: (temp - 4)

        val sunriseRaw = daily?.sunrise?.firstOrNull() ?: ""
        val sunsetRaw = daily?.sunset?.firstOrNull() ?: ""

        val sunriseFormatted = formatTimeIso(sunriseRaw, "06:00 AM")
        val sunsetFormatted = formatTimeIso(sunsetRaw, "06:15 PM")

        val windDirection = mapWindDegreesToCardinal(curr?.windDirection ?: 120.0)

        return WeatherData(
            locationName = locationName,
            state = stateName,
            country = "India",
            latitude = dto.latitude ?: 22.5726,
            longitude = dto.longitude ?: 88.3639,
            currentTemp = temp,
            condition = condition,
            conditionCode = code,
            feelsLike = feelsLike,
            tempMin = tempMin,
            tempMax = tempMax,
            humidity = (curr?.humidity ?: 65.0).roundToInt(),
            windSpeedKmH = (curr?.windSpeed ?: 5.0).roundToInt(),
            windDirection = windDirection,
            visibilityKm = 10.0,
            uvIndex = (daily?.uvMax?.firstOrNull() ?: 5.0).roundToInt(),
            pressureHpa = (curr?.surfacePressure ?: 1012.0).roundToInt(),
            dewPoint = temp - 6,
            rainProbability = (daily?.precipitationProbabilityMax?.firstOrNull() ?: 0.0).roundToInt(),
            rainfallMm = curr?.precipitation ?: 0.0,
            sunrise = sunriseFormatted,
            sunset = sunsetFormatted,
            aqi = 65,
            aqiCategory = AQICategory.MODERATE,
            pm25 = 25.0,
            pm10 = 50.0,
            isDay = (curr?.isDay ?: 1) == 1,
            visualState = visualState,
            lastUpdatedMillis = System.currentTimeMillis()
        )
    }

    fun mapToHourlyForecast(hourlyDto: OpenMeteoHourlyDto?): List<HourlyForecast> {
        if (hourlyDto == null) return emptyList()

        val times = hourlyDto.time ?: return emptyList()
        val temps = hourlyDto.temperature ?: emptyList()
        val pops = hourlyDto.precipitationProbability ?: emptyList()
        val codes = hourlyDto.weatherCode ?: emptyList()
        val winds = hourlyDto.windSpeed ?: emptyList()
        val uvs = hourlyDto.uvIndex ?: emptyList()

        // Find current hour index in the list
        val currentCalendar = Calendar.getInstance()
        val currentHour = currentCalendar.get(Calendar.HOUR_OF_DAY)
        val currentDay = currentCalendar.get(Calendar.DAY_OF_MONTH)

        // Try to match start from current hour, else start at index 0
        var startIndex = 0
        for (i in times.indices) {
            val tStr = times[i]
            // Format is "2026-09-11T15:00"
            val hourInt = tStr.substringAfter("T").substringBefore(":").toIntOrNull() ?: -1
            val dayInt = tStr.substringBefore("T").substringAfterLast("-").toIntOrNull() ?: -1
            if (dayInt == currentDay && hourInt >= currentHour) {
                startIndex = i
                break
            }
        }

        val result = mutableListOf<HourlyForecast>()
        val count = minOf(24, times.size - startIndex)

        for (i in 0 until count) {
            val idx = startIndex + i
            val timeStr = times[idx]
            val hour24 = timeStr.substringAfter("T").substringBefore(":").toIntOrNull() ?: (i % 24)
            val timeFormatted = if (i == 0) "Now" else {
                if (hour24 == 0) "12 AM"
                else if (hour24 == 12) "12 PM"
                else if (hour24 > 12) "${hour24 - 12} PM"
                else "$hour24 AM"
            }

            val temp = temps.getOrNull(idx)?.roundToInt() ?: 28
            val code = codes.getOrNull(idx) ?: 0
            val visualState = mapWmoCodeToVisualState(code)
            val condition = mapWmoCodeToDescription(code)
            val pop = pops.getOrNull(idx)?.roundToInt() ?: 0
            val wind = winds.getOrNull(idx)?.roundToInt() ?: 5
            val uv = uvs.getOrNull(idx)?.roundToInt() ?: 0

            result.add(
                HourlyForecast(
                    timeFormatted = timeFormatted,
                    hour24 = hour24,
                    temp = temp,
                    condition = condition,
                    conditionCode = code,
                    rainProbability = pop,
                    windSpeedKmH = wind,
                    visualState = visualState,
                    uvIndex = uv
                )
            )
        }

        return result
    }

    fun mapToDailyForecast(dailyDto: OpenMeteoDailyDto?): List<DailyForecast> {
        if (dailyDto == null) return emptyList()

        val times = dailyDto.time ?: return emptyList()
        val codes = dailyDto.weatherCode ?: emptyList()
        val maxTemps = dailyDto.tempMax ?: emptyList()
        val minTemps = dailyDto.tempMin ?: emptyList()
        val uvs = dailyDto.uvMax ?: emptyList()
        val pops = dailyDto.precipitationProbabilityMax ?: emptyList()

        val dayFormat = SimpleDateFormat("EEE, d MMM", Locale.getDefault())
        val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        val result = mutableListOf<DailyForecast>()
        val count = minOf(7, times.size)

        for (i in 0 until count) {
            val dateStr = times[i]
            val dayName = if (i == 0) "Today" else {
                try {
                    val date = isoFormat.parse(dateStr)
                    if (date != null) dayFormat.format(date) else dateStr
                } catch (e: Exception) {
                    dateStr
                }
            }

            val code = codes.getOrNull(i) ?: 0
            val visualState = mapWmoCodeToVisualState(code)
            val condition = mapWmoCodeToDescription(code)

            val minT = minTemps.getOrNull(i)?.roundToInt() ?: 24
            val maxT = maxTemps.getOrNull(i)?.roundToInt() ?: 32
            val pop = pops.getOrNull(i)?.roundToInt() ?: 0
            val uv = uvs.getOrNull(i)?.roundToInt() ?: 6

            result.add(
                DailyForecast(
                    dayName = dayName,
                    dateFormatted = dateStr,
                    tempMin = minT,
                    tempMax = maxT,
                    condition = condition,
                    conditionCode = code,
                    rainProbability = pop,
                    visualState = visualState,
                    uvMax = uv,
                    humidityAvg = 65,
                    windMaxKmH = 15
                )
            )
        }

        return result
    }

    fun mapWmoCodeToVisualState(code: Int): WeatherVisualState {
        return when (code) {
            0, 1 -> WeatherVisualState.CLEAR
            2, 3 -> WeatherVisualState.CLOUDY
            45, 48 -> WeatherVisualState.FOG
            51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherVisualState.RAIN
            71, 73, 75, 77, 85, 86 -> WeatherVisualState.SNOW
            95, 96, 99 -> WeatherVisualState.THUNDERSTORM
            else -> WeatherVisualState.CLEAR
        }
    }

    fun mapWmoCodeToDescription(code: Int): String {
        return when (code) {
            0 -> "Clear sky"
            1 -> "Mainly clear"
            2 -> "Partly cloudy"
            3 -> "Overcast"
            45 -> "Foggy"
            48 -> "Depositing rime fog"
            51 -> "Light drizzle"
            53 -> "Moderate drizzle"
            55 -> "Dense drizzle"
            61 -> "Slight rain"
            63 -> "Moderate rain"
            65 -> "Heavy rain"
            80, 81, 82 -> "Rain showers"
            71, 73, 75 -> "Snow fall"
            95 -> "Thunderstorms"
            96, 99 -> "Severe thunderstorm"
            else -> "Clear"
        }
    }

    private fun formatTimeIso(isoString: String, fallback: String): String {
        if (isoString.isBlank()) return fallback
        return try {
            val timePart = isoString.substringAfter("T")
            val parts = timePart.split(":")
            val h = parts[0].toInt()
            val m = parts[1]
            val amPm = if (h < 12) "AM" else "PM"
            val h12 = if (h == 0) 12 else if (h > 12) h - 12 else h
            "$h12:$m $amPm"
        } catch (e: Exception) {
            fallback
        }
    }

    private fun mapWindDegreesToCardinal(deg: Double): String {
        val directions = listOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        val idx = (((deg + 22.5) % 360) / 45).toInt()
        return directions[idx % 8]
    }
}
