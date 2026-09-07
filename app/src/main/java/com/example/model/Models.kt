package com.example.model

data class SavedLocation(
    val id: Long = 0,
    val name: String,
    val state: String,
    val country: String = "India",
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean = false,
    val currentTemp: Int = 30,
    val condition: String = "Partly Cloudy",
    val visualState: WeatherVisualState = WeatherVisualState.CLOUDY,
    val highTemp: Int = 33,
    val lowTemp: Int = 26
)

data class NotificationItem(
    val id: Long = 0,
    val title: String,
    val message: String,
    val timestampFormatted: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val severity: AlertSeverity = AlertSeverity.LOW,
    val category: String = "General"
)

enum class CrowdConditionType(val title: String) {
    RAIN("Rain"),
    HEAVY_RAIN("Heavy Rain"),
    FLOODING("Flooding"),
    THUNDERSTORM("Thunderstorm"),
    HAIL("Hail"),
    STRONG_WIND("Strong Wind"),
    FOG("Fog"),
    LIGHTNING("Lightning")
}

enum class MapLayerType(val label: String) {
    RADAR("Doppler Radar"),
    RAIN("Precipitation"),
    TEMPERATURE("Temperature"),
    WIND("Wind Streams"),
    CLOUDS("Satellite Clouds"),
    AQI("Air Quality")
}

data class WeatherReport(
    val id: Long = 0,
    val conditionType: CrowdConditionType,
    val locationName: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val notes: String = "",
    val intensity: String = "Moderate"
)

data class PersonalizedRecommendation(
    val id: String,
    val personaType: PersonaType,
    val headline: String,
    val actionAdvice: String,
    val primaryMetric: String = "",
    val metricLabel: String = "",
    val secondaryMetric: String = "",
    val secondaryLabel: String = "",
    val badgeLabel: String = "Recommended",
    val priority: Int = 1
)
