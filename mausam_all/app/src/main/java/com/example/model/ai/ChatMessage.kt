package com.example.model.ai

import com.example.model.ImportantDate
import com.example.model.SavedLocation
import com.example.model.UserProfile
import com.example.model.WeatherAlert
import com.example.model.WeatherData
import com.example.model.WeatherVisualState

enum class ChatRole {
    USER,
    ASSISTANT
}

enum class AIActionType {
    VIEW_FORECAST,
    VIEW_MAP,
    VIEW_RADAR,
    VIEW_AQI,
    VIEW_ALERTS,
    VIEW_SAVED_LOCATIONS,
    VIEW_CALENDAR,
    PLAN_ACTIVITY,
    REFRESH_WEATHER
}

data class AIAction(
    val type: AIActionType,
    val label: String,
    val route: String
)

data class WeatherCardData(
    val title: String,
    val location: String,
    val temp: Int,
    val condition: String,
    val rainProbability: Int,
    val windSpeedKmH: Int,
    val uvIndex: Int = 5,
    val aqi: Int = 80,
    val visualState: WeatherVisualState = WeatherVisualState.CLEAR
)

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val role: ChatRole,
    val text: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val weatherCard: WeatherCardData? = null,
    val recommendation: String? = null,
    val alertWarning: String? = null,
    val actions: List<AIAction> = emptyList(),
    val isTyping: Boolean = false,
    val isError: Boolean = false
)

data class AIWeatherContext(
    val currentWeather: WeatherData?,
    val hourly: List<com.example.model.HourlyForecast>,
    val daily: List<com.example.model.DailyForecast>,
    val activeAlerts: List<WeatherAlert>,
    val savedLocations: List<SavedLocation>,
    val importantDates: List<ImportantDate>,
    val userProfile: UserProfile,
    val language: String
)
