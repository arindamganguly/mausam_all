package com.example.model

enum class DateCategory(val label: String) {
    TRAVEL("Travel"),
    EVENT("Event"),
    SPORTS("Sports"),
    FAMILY("Family"),
    IMPORTANT_DAY("Important Day"),
    AGRICULTURE("Agriculture")
}

data class ImportantDate(
    val id: Long = 0,
    val title: String,
    val dateMillis: Long,
    val formattedDate: String,
    val category: DateCategory,
    val notes: String = "",
    val location: String = "Kolkata",
    val forecastTemp: Int = 31,
    val forecastRainProb: Int = 30,
    val forecastComfort: String = "Good"
)
