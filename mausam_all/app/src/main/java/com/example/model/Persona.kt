package com.example.model

enum class PersonaType(
    val title: String,
    val description: String
) {
    TRAVELER(
        title = "Traveler",
        description = "Weather for journeys, destinations and travel planning."
    ),
    HEALTH(
        title = "Health",
        description = "AQI, UV, humidity and pollen."
    ),
    FITNESS(
        title = "Fitness",
        description = "Find the best time for outdoor activities."
    ),
    FAMILY(
        title = "Family",
        description = "School commute and daily weather alerts."
    ),
    AGRICULTURE(
        title = "Agriculture",
        description = "Rainfall, soil conditions and agricultural weather."
    ),
    COMMUTER(
        title = "Commuter",
        description = "Visibility, rain and travel conditions."
    ),
    BEACH(
        title = "Beach",
        description = "Tides, waves and sea conditions."
    ),
    EVENTS(
        title = "Events",
        description = "Outdoor comfort and rain probability."
    );

    companion object {
        fun fromName(name: String): PersonaType? {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }
    }
}
