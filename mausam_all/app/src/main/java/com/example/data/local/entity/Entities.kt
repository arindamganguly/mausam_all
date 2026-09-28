package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Arindam Ganguly",
    val emailOrPhone: String = "arindamgangulyeducation@gmail.com",
    val occupation: String = "Student",
    val gender: String = "Male",
    val state: String = "West Bengal",
    val district: String = "Kolkata",
    val selectedPersonasJson: String = "TRAVELER,FITNESS",
    val appLanguageCode: String = "en",
    val isDarkMode: Boolean = false,
    val tempUnit: String = "°C",
    val windUnit: String = "km/h",
    val isOnboardingCompleted: Boolean = false,
    val photoUrl: String = "",
    val firebaseUid: String = "",
    val isGoogleSignedIn: Boolean = false,
    val isOtpVerified: Boolean = false
)

@Entity(tableName = "important_dates")
data class ImportantDateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val dateMillis: Long,
    val formattedDate: String,
    val category: String,
    val notes: String = "",
    val location: String = "Kolkata",
    val forecastTemp: Int = 31,
    val forecastRainProb: Int = 30,
    val forecastComfort: String = "Good"
)

@Entity(tableName = "saved_locations")
data class SavedLocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val state: String,
    val country: String = "India",
    val latitude: Double,
    val longitude: Double,
    val isDefault: Boolean = false,
    val lastKnownTemp: Int = 30,
    val condition: String = "Partly Cloudy",
    val visualState: String = "CLOUDY",
    val highTemp: Int = 33,
    val lowTemp: Int = 26
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val message: String,
    val timestampFormatted: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val severity: String = "LOW",
    val category: String = "General"
)

@Entity(tableName = "weather_reports")
data class WeatherReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val conditionType: String,
    val locationName: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val notes: String = "",
    val intensity: String = "Moderate"
)

@Entity(tableName = "cached_weather")
data class CachedWeatherEntity(
    @PrimaryKey val locationKey: String, // e.g. "22.57_88.36" or "Kolkata"
    val jsonPayload: String,
    val timestampMillis: Long
)
