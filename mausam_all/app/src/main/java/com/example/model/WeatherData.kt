package com.example.model

enum class WeatherVisualState {
    CLEAR,
    CLOUDY,
    RAIN,
    THUNDERSTORM,
    SNOW,
    FOG
}

enum class AlertSeverity {
    LOW,
    MODERATE,
    HIGH,
    EXTREME
}

enum class AlertCategory {
    ALL,
    SEVERE,
    RAIN,
    HEAT,
    STORM,
    FOG,
    AIR_QUALITY,
    ZEN
}

enum class AQICategory(val label: String, val advisory: String) {
    GOOD("Good", "Air quality is satisfactory and poses little or no risk."),
    MODERATE("Moderate", "Acceptable air quality; sensitive individuals may experience minor irritation."),
    UNHEALTHY_SENSITIVE("Unhealthy for Sensitive Groups", "General public not likely affected; active children and adults with respiratory issues should limit outdoor exertion."),
    UNHEALTHY("Unhealthy", "Everyone may begin to experience health effects; sensitive groups may experience more serious health effects."),
    VERY_UNHEALTHY("Very Unhealthy", "Health alert: The risk of health effects is increased for everyone."),
    HAZARDOUS("Hazardous", "Health warning of emergency conditions: Everyone is more likely to be affected.")
}

data class WeatherData(
    val locationName: String,
    val state: String = "West Bengal",
    val country: String = "India",
    val latitude: Double = 22.5726,
    val longitude: Double = 88.3639,
    val currentTemp: Int = 32,
    val condition: String = "Sunny",
    val conditionCode: Int = 0,
    val feelsLike: Int = 35,
    val tempMin: Int = 27,
    val tempMax: Int = 34,
    val humidity: Int = 68,
    val windSpeedKmH: Int = 14,
    val windDirection: String = "SE",
    val visibilityKm: Double = 6.5,
    val uvIndex: Int = 8,
    val pressureHpa: Int = 1008,
    val dewPoint: Int = 24,
    val rainProbability: Int = 20,
    val rainfallMm: Double = 0.0,
    val soilMoisturePercent: Int = 45,
    val waveHeightMeters: Double = 0.8,
    val seaTempCelsius: Int = 29,
    val highTideTime: String = "3:40 PM",
    val lowTideTime: String = "9:15 AM",
    val sunrise: String = "5:42 AM",
    val sunset: String = "6:18 PM",
    val dayLength: String = "12h 36m",
    val sunProgressPercent: Float = 0.65f,
    val aqi: Int = 82,
    val aqiCategory: AQICategory = AQICategory.MODERATE,
    val pm25: Double = 28.4,
    val pm10: Double = 56.2,
    val o3: Double = 34.0,
    val no2: Double = 22.1,
    val so2: Double = 8.5,
    val co: Double = 0.6,
    val isDay: Boolean = true,
    val visualState: WeatherVisualState = WeatherVisualState.CLEAR,
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

data class HourlyForecast(
    val timeFormatted: String,
    val hour24: Int,
    val temp: Int,
    val condition: String,
    val conditionCode: Int,
    val rainProbability: Int,
    val windSpeedKmH: Int,
    val visualState: WeatherVisualState,
    val uvIndex: Int = 3
)

data class DailyForecast(
    val dayName: String,
    val dateFormatted: String,
    val tempMin: Int,
    val tempMax: Int,
    val condition: String,
    val conditionCode: Int,
    val rainProbability: Int,
    val visualState: WeatherVisualState,
    val uvMax: Int = 7,
    val humidityAvg: Int = 65,
    val windMaxKmH: Int = 18
)

data class WeatherAlert(
    val id: String,
    val title: String,
    val severity: AlertSeverity,
    val category: AlertCategory,
    val timeIssued: String,
    val description: String,
    val recommendedAction: String,
    val isActive: Boolean = true
)
