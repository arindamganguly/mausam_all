package com.example.personalization

import com.example.model.AQICategory
import com.example.model.ImportantDate
import com.example.model.PersonaType
import com.example.model.PersonalizedRecommendation
import com.example.model.UserProfile
import com.example.model.WeatherData
import com.example.model.WeatherVisualState

object PersonalizationEngine {

    /**
     * Generates prioritized, highly actionable recommendations based on:
     * - Selected Personas (Traveler, Health, Fitness, Family, Agriculture, Commuter, Beach, Events)
     * - User Profile (Occupation, location)
     * - Current & Hourly Weather Metrics (Temp, rain prob, AQI, UV, wind, visibility, soil moisture, etc.)
     * - Important Dates
     */
    fun generateRecommendations(
        weather: WeatherData,
        userProfile: UserProfile,
        importantDates: List<ImportantDate> = emptyList()
    ): List<PersonalizedRecommendation> {
        val list = mutableListOf<PersonalizedRecommendation>()
        val selectedPersonas = if (userProfile.selectedPersonas.isNotEmpty()) {
            userProfile.selectedPersonas
        } else {
            setOf(PersonaType.FITNESS, PersonaType.TRAVELER)
        }

        // 1. Important Dates Priority Card (if any upcoming in next 7 days)
        val upcomingDate = importantDates.firstOrNull()
        if (upcomingDate != null) {
            list.add(
                PersonalizedRecommendation(
                    id = "date_${upcomingDate.id}",
                    personaType = PersonaType.EVENTS,
                    headline = "${upcomingDate.title} • ${upcomingDate.formattedDate}",
                    actionAdvice = "Forecast: ${upcomingDate.forecastTemp}°C, ${upcomingDate.forecastRainProb}% rain chance. Outdoor comfort: ${upcomingDate.forecastComfort}.",
                    primaryMetric = "${upcomingDate.forecastTemp}°C",
                    metricLabel = "Expected Temp",
                    secondaryMetric = "${upcomingDate.forecastRainProb}%",
                    secondaryLabel = "Rain Probability",
                    badgeLabel = "Important Date",
                    priority = 0
                )
            )
        }

        // 2. Persona Specific Cards
        for (persona in selectedPersonas) {
            when (persona) {
                PersonaType.FITNESS -> {
                    val (score, bestHours, advice) = calculateFitnessAdvice(weather)
                    list.add(
                        PersonalizedRecommendation(
                            id = "fitness_rec",
                            personaType = PersonaType.FITNESS,
                            headline = "Outdoor Activity Score: $score/100",
                            actionAdvice = advice,
                            primaryMetric = "$score/100",
                            metricLabel = "Comfort Score",
                            secondaryMetric = bestHours,
                            secondaryLabel = "Optimal Window",
                            badgeLabel = "Fitness",
                            priority = 1
                        )
                    )
                }

                PersonaType.TRAVELER -> {
                    val (headline, advice, rainChance) = calculateTravelerAdvice(weather)
                    list.add(
                        PersonalizedRecommendation(
                            id = "traveler_rec",
                            personaType = PersonaType.TRAVELER,
                            headline = headline,
                            actionAdvice = advice,
                            primaryMetric = "${weather.currentTemp}°C",
                            metricLabel = "Current Temp",
                            secondaryMetric = "$rainChance%",
                            secondaryLabel = "Rain Chance",
                            badgeLabel = "Traveler",
                            priority = 2
                        )
                    )
                }

                PersonaType.HEALTH -> {
                    val (headline, advice) = calculateHealthAdvice(weather)
                    list.add(
                        PersonalizedRecommendation(
                            id = "health_rec",
                            personaType = PersonaType.HEALTH,
                            headline = headline,
                            actionAdvice = advice,
                            primaryMetric = "${weather.aqi}",
                            metricLabel = "AQI (${weather.aqiCategory.label})",
                            secondaryMetric = "UV ${weather.uvIndex}",
                            secondaryLabel = if (weather.uvIndex >= 6) "High Risk" else "Moderate",
                            badgeLabel = "Health Advisory",
                            priority = 1
                        )
                    )
                }

                PersonaType.FAMILY -> {
                    val (headline, advice) = calculateFamilyAdvice(weather)
                    list.add(
                        PersonalizedRecommendation(
                            id = "family_rec",
                            personaType = PersonaType.FAMILY,
                            headline = headline,
                            actionAdvice = advice,
                            primaryMetric = if (weather.rainProbability > 40) "Rain Likely" else "Clear",
                            metricLabel = "School Commute",
                            secondaryMetric = "${weather.tempMax}° / ${weather.tempMin}°",
                            secondaryLabel = "Day Range",
                            badgeLabel = "Family",
                            priority = 3
                        )
                    )
                }

                PersonaType.AGRICULTURE -> {
                    val (headline, advice) = calculateAgricultureAdvice(weather)
                    list.add(
                        PersonalizedRecommendation(
                            id = "agri_rec",
                            personaType = PersonaType.AGRICULTURE,
                            headline = headline,
                            actionAdvice = advice,
                            primaryMetric = "${weather.rainfallMm} mm",
                            metricLabel = "Expected Rainfall",
                            secondaryMetric = "${weather.soilMoisturePercent}%",
                            secondaryLabel = "Soil Moisture",
                            badgeLabel = "Agriculture",
                            priority = 2
                        )
                    )
                }

                PersonaType.COMMUTER -> {
                    val (headline, advice) = calculateCommuterAdvice(weather)
                    list.add(
                        PersonalizedRecommendation(
                            id = "commuter_rec",
                            personaType = PersonaType.COMMUTER,
                            headline = headline,
                            actionAdvice = advice,
                            primaryMetric = "${weather.visibilityKm} km",
                            metricLabel = "Visibility",
                            secondaryMetric = "${weather.windSpeedKmH} km/h",
                            secondaryLabel = "Wind Speed",
                            badgeLabel = "Commute Alert",
                            priority = 2
                        )
                    )
                }

                PersonaType.BEACH -> {
                    val (headline, advice) = calculateBeachAdvice(weather)
                    list.add(
                        PersonalizedRecommendation(
                            id = "beach_rec",
                            personaType = PersonaType.BEACH,
                            headline = headline,
                            actionAdvice = advice,
                            primaryMetric = "${weather.waveHeightMeters} m",
                            metricLabel = "Wave Height",
                            secondaryMetric = "${weather.seaTempCelsius}°C",
                            secondaryLabel = "Sea Temp",
                            badgeLabel = "Coastal & Beach",
                            priority = 4
                        )
                    )
                }

                PersonaType.EVENTS -> {
                    val (headline, advice, comfortScore) = calculateEventAdvice(weather)
                    list.add(
                        PersonalizedRecommendation(
                            id = "event_rec",
                            personaType = PersonaType.EVENTS,
                            headline = headline,
                            actionAdvice = advice,
                            primaryMetric = "$comfortScore/100",
                            metricLabel = "Outdoor Comfort",
                            secondaryMetric = "${weather.rainProbability}%",
                            secondaryLabel = "Rain Risk",
                            badgeLabel = "Event Planning",
                            priority = 3
                        )
                    )
                }
            }
        }

        // Sort by priority
        return list.sortedBy { it.priority }
    }

    private fun calculateFitnessAdvice(w: WeatherData): Triple<Int, String, String> {
        var score = 85
        if (w.currentTemp > 34) score -= 25
        else if (w.currentTemp > 30) score -= 10
        if (w.rainProbability > 50) score -= 20
        if (w.aqi > 150) score -= 25
        else if (w.aqi > 100) score -= 10
        if (w.uvIndex > 7) score -= 10
        score = score.coerceIn(20, 98)

        val bestWindow = if (w.currentTemp > 32) "6:00 AM – 8:00 AM" else "5:30 PM – 7:30 PM"
        val advice = when {
            w.currentTemp >= 35 -> "High heat risk. Consider outdoor running earlier before sunrise or switch to indoor workout."
            w.rainProbability >= 60 -> "Rain likely later today. Schedule your cardio sessions before evening showers."
            w.aqi > 150 -> "Elevated particulate matter. Wear an anti-pollution mask or exercise in shaded green spaces."
            else -> "Favorable conditions. Stay hydrated and take advantage of the morning breeze."
        }
        return Triple(score, bestWindow, advice)
    }

    private fun calculateTravelerAdvice(w: WeatherData): Triple<String, String, Int> {
        val rainChance = w.rainProbability
        val headline = if (w.rainProbability > 50) "Rain Protection Recommended" else "Good Journey Conditions"
        val advice = when {
            w.visualState == WeatherVisualState.THUNDERSTORM -> "Severe storm activity detected. Check flight/train status and delay transit if possible."
            w.rainProbability > 60 -> "Rain is likely around destination. Carry an umbrella or light raincoat."
            w.currentTemp > 36 -> "High ambient heat. Pack breathable cotton clothing and electrolyte fluids."
            w.visibilityKm < 2.0 -> "Low atmospheric visibility. Allow extra transit buffer for highway or airport travel."
            else -> "Smooth traveling weather. Comfortable temperatures expected along main transit corridors."
        }
        return Triple(headline, advice, rainChance)
    }

    private fun calculateHealthAdvice(w: WeatherData): Pair<String, String> {
        val headline = "Air Quality: ${w.aqiCategory.label} (${w.aqi})"
        val advice = when {
            w.aqi > 200 -> "Hazardous particulate levels. Sensitive groups should avoid outdoor exertion; keep indoor air filtered."
            w.aqi > 120 -> "Moderate-to-high AQI. Wear an N95 mask near high-traffic corridors."
            w.uvIndex >= 8 -> "Very high UV radiation index (${w.uvIndex}). Apply broad-spectrum SPF sunscreen and wear sunglasses."
            w.humidity > 80 && w.currentTemp > 32 -> "High mugginess index. Drink plenty of water to prevent heat exhaustion."
            else -> "Air quality and UV levels are within standard safe recreational limits today."
        }
        return Pair(headline, advice)
    }

    private fun calculateFamilyAdvice(w: WeatherData): Pair<String, String> {
        val headline = "Family & School Commute Advisory"
        val advice = when {
            w.rainProbability > 60 -> "Evening return commute may face waterlogging or heavy showers. Keep rain gear in school bags."
            w.currentTemp > 35 -> "Afternoon heat peak. Ensure children carry adequate water and stay in shaded playgrounds."
            w.visualState == WeatherVisualState.THUNDERSTORM -> "Thunderstorms forecast. Plan indoor family recreation and keep devices charged."
            else -> "Pleasant commute conditions for morning drop-offs and after-school sports activities."
        }
        return Pair(headline, advice)
    }

    private fun calculateAgricultureAdvice(w: WeatherData): Pair<String, String> {
        val headline = "Soil & Crop Advisory"
        val advice = when {
            w.rainfallMm > 15.0 -> "Moderate-to-heavy rainfall (${w.rainfallMm} mm). Irrigation is unnecessary today; check drainage."
            w.soilMoisturePercent < 35 && w.rainProbability < 20 -> "Soil moisture is low (${w.soilMoisturePercent}%). Scheduled drip or channel irrigation is recommended."
            w.windSpeedKmH > 28 -> "High wind velocity (${w.windSpeedKmH} km/h). Delay foliar pesticide spraying to prevent drift."
            else -> "Stable microclimate. Ideal for field inspection, harvesting, and routine fertilization."
        }
        return Pair(headline, advice)
    }

    private fun calculateCommuterAdvice(w: WeatherData): Pair<String, String> {
        val headline = "Road & Transit Visibility"
        val advice = when {
            w.visibilityKm < 1.5 -> "Dense fog/haze (${w.visibilityKm} km visibility). Drive with low beams and allow extra stopping distance."
            w.rainProbability > 70 -> "High probability of rain showers. Expect slow moving traffic on arterial roads after 6 PM."
            w.windSpeedKmH > 35 -> "Strong crosswinds. Exercise caution on elevated flyovers and coastal bridges."
            else -> "Clear transit visibility. Normal travel times expected across city expressways."
        }
        return Pair(headline, advice)
    }

    private fun calculateBeachAdvice(w: WeatherData): Pair<String, String> {
        val headline = "Marine & Coastal Conditions"
        val advice = when {
            w.waveHeightMeters > 2.0 -> "Rough sea conditions with waves reaching ${w.waveHeightMeters}m. Swimming and small craft outings restricted."
            w.visualState == WeatherVisualState.THUNDERSTORM -> "Squally weather near coastline. Avoid open beaches."
            else -> "Calm tide conditions (${w.waveHeightMeters}m waves). Next high tide expected at ${w.highTideTime}."
        }
        return Pair(headline, advice)
    }

    private fun calculateEventAdvice(w: WeatherData): Triple<String, String, Int> {
        var comfort = 90
        if (w.rainProbability > 40) comfort -= 30
        if (w.currentTemp > 34 || w.currentTemp < 15) comfort -= 20
        if (w.windSpeedKmH > 25) comfort -= 15
        comfort = comfort.coerceIn(25, 95)

        val headline = "Event Planning Comfort: $comfort/100"
        val advice = when {
            w.rainProbability > 60 -> "Rain probability is elevated (${w.rainProbability}%). Provide waterproof canopies for outdoor venues."
            w.currentTemp > 33 -> "Warm afternoon anticipated. Ensure ample shaded seating, fans, and cold refreshments."
            else -> "Excellent outdoor event conditions before sunset with gentle breezes and mild cloud cover."
        }
        return Triple(headline, advice, comfort)
    }
}
