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
    AQI("Air Quality"),
    SOIL_MOISTURE("Soil Moisture"),
    TRAFFIC("Live Traffic Flow")
}

data class SoilMoistureData(
    val surfaceMoisturePercent: Int = 45,
    val deepMoisturePercent: Int = 58,
    val soilTemperatureCelsius: Double = 22.5,
    val evapotranspirationMm: Double = 3.2,
    val statusLabel: String = "Good - Ideal for crops",
    val primaryCrop: String = "Maize, Soybean",
    val seasonalPlantingAdvisory: String = "Soil temperature and rainfall are ideal for maize and soybean planting in your region.",
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

data class MarineSurfData(
    val waveHeightMeters: Double = 1.2,
    val swellHeightMeters: Double = 1.0,
    val swellPeriodSeconds: Int = 11,
    val swellDirection: String = "SE",
    val waterTemperatureCelsius: Int = 24,
    val lowTideTime: String = "08:14 AM",
    val lowTideHeightMeters: Double = 0.4,
    val highTideTime: String = "02:32 PM",
    val highTideHeightMeters: Double = 1.8,
    val surfCondition: String = "Calm (Great for surfing)",
    val bestSurfWindow: String = "9:00 AM – 12:00 PM",
    val beachSafetyLevel: String = "Low Risk",
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

data class OpenUvData(
    val uvIndex: Double = 8.0,
    val uvMax: Double = 9.4,
    val uvMaxTimeFormatted: String = "12:30 PM",
    val ozoneDu: Double = 285.0,
    val safeExposureTimeMinutesType1: Int = 18,
    val safeExposureTimeMinutesType2: Int = 25,
    val safeExposureTimeMinutesType3: Int = 40,
    val protectionAdvice: String = "SPF 30+ sunscreen, sunglasses and hat strongly advised during peak midday hours.",
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

data class TrafficData(
    val currentSpeedKmh: Int = 38,
    val freeFlowSpeedKmh: Int = 55,
    val currentTravelTimeSec: Int = 1140,
    val freeFlowTravelTimeSec: Int = 840,
    val delayMinutes: Int = 5,
    val congestionLevel: String = "Smooth",
    val roadClosureAlert: String? = null,
    val schoolCommuteAdvisory: String = "Light rain possible between 7:30 AM – 9:00 AM. Roads may be slightly slippery. Allow extra travel time.",
    val trafficUpdateNearSchool: String = "Smooth",
    val lastUpdatedMillis: Long = System.currentTimeMillis()
)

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

