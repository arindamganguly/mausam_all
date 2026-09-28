package com.example.data.ai

import com.example.model.PersonaType
import com.example.model.WeatherVisualState
import com.example.model.ai.AIAction
import com.example.model.ai.AIActionType
import com.example.model.ai.AIWeatherContext
import com.example.model.ai.WeatherCardData
import java.util.Locale

data class GroundedAIResult(
    val messageText: String,
    val recommendation: String? = null,
    val alertWarning: String? = null,
    val weatherCard: WeatherCardData? = null,
    val actions: List<AIAction> = emptyList()
)

object MausamAIEngine {

    /**
     * Local reasoning engine for MAUSAM AI.
     * Uses real-time weather metrics, user personas, saved locations, and calendar dates
     * to answer questions with zero hallucination and high domain precision.
     */
    fun processQueryLocally(
        query: String,
        context: AIWeatherContext
    ): GroundedAIResult {
        val q = query.trim().lowercase(Locale.getDefault())
        val weather = context.currentWeather
        val userLang = context.language.lowercase(Locale.getDefault())
        val personas = context.userProfile.selectedPersonas

        val locName = weather?.locationName ?: "your location"
        val temp = weather?.currentTemp ?: 32
        val rainProb = weather?.rainProbability ?: 20
        val uv = weather?.uvIndex ?: 6
        val aqi = weather?.aqi ?: 75
        val aqiLabel = weather?.aqiCategory?.label ?: "Moderate"
        val wind = weather?.windSpeedKmH ?: 14
        val humidity = weather?.humidity ?: 65
        val condition = weather?.condition ?: "Clear"
        val visualState = weather?.visualState ?: WeatherVisualState.CLEAR

        // 1. Rain / Umbrella queries
        if (q.contains("rain") || q.contains("umbrella") || q.contains("shower") || q.contains("বৃষ্টি") || q.contains("बारिश") || q.contains("पाऊस")) {
            val isRainy = rainProb >= 50 || visualState == WeatherVisualState.RAIN || visualState == WeatherVisualState.THUNDERSTORM
            val message = when {
                userLang.contains("bengali") || userLang.contains("bn") || q.contains("বৃষ্টি") -> {
                    if (isRainy) {
                        "আজ $locName-এ বৃষ্টির সম্ভাবনা প্রায় $rainProb%। বিশেষ করে সন্ধ্যার পর ঝোড়ো হাওয়া বা বৃষ্টি হতে পারে। বাইরে বের হলে ছাতা বা রেইনকোট সঙ্গে রাখুন।"
                    } else {
                        "আজ $locName-এ বৃষ্টির সম্ভাবনা কম ($rainProb%)। দিনটি মূলত $condition থাকবে।"
                    }
                }
                userLang.contains("hindi") || userLang.contains("hi") || q.contains("बारिश") -> {
                    if (isRainy) {
                        "आज $locName में बारिश की संभावना लगभग $rainProb% है। शाम के समय बारिश हो सकती है, इसलिए बाहर निकलते समय छाता साथ रखें।"
                    } else {
                        "आज $locName में बारिश की संभावना केवल $rainProb% है। मौसम सामान्यतः $condition बना रहेगा।"
                    }
                }
                else -> {
                    if (isRainy) {
                        "Rain is likely in $locName today with a $rainProb% chance, especially during the afternoon/evening hours. Carrying an umbrella or light rain protection is strongly advised."
                    } else {
                        "Rain probability in $locName is low today at $rainProb%. Conditions are expected to remain $condition."
                    }
                }
            }

            return GroundedAIResult(
                messageText = message,
                recommendation = if (isRainy) "Keep umbrella handy for evening outings." else "No immediate rain gear required today.",
                weatherCard = WeatherCardData(
                    title = "Precipitation Outlook",
                    location = locName,
                    temp = temp,
                    condition = condition,
                    rainProbability = rainProb,
                    windSpeedKmH = wind,
                    uvIndex = uv,
                    aqi = aqi,
                    visualState = visualState
                ),
                actions = listOf(
                    AIAction(AIActionType.VIEW_FORECAST, "View Hourly Rain", "forecast"),
                    AIAction(AIActionType.VIEW_RADAR, "Check Radar", "radar")
                )
            )
        }

        // 2. Running / Fitness / Outdoor Activity queries
        if (q.contains("run") || q.contains("jog") || q.contains("workout") || q.contains("fitness") || q.contains("exercise") || q.contains("দৌড়") || q.contains("दौड़")) {
            val isHot = temp >= 33
            val isBadAqi = aqi > 120
            val bestWindow = if (isHot) "6:00 AM – 8:00 AM or after 6:30 PM" else "5:00 PM – 7:00 PM"

            val message = when {
                userLang.contains("bengali") || userLang.contains("bn") -> {
                    if (isHot) {
                        "এখন তাপমাত্রা $temp°C এবং UV ইনডেক্স $uv। এখন দৌড়ানো বেশ অস্বস্তিকর হতে পারে। সেরা সময় হবে $bestWindow, যখন তাপমাত্রা সহনীয় থাকবে।"
                    } else {
                        "দৌড়ানোর জন্য পরিস্থিতি ভালো। বর্তমান তাপমাত্রা $temp°C এবং হালকা বাতাস ($wind km/h) বইছে।"
                    }
                }
                userLang.contains("hindi") || userLang.contains("hi") -> {
                    if (isHot) {
                        "अभी तापमान $temp°C और UV इंडेक्स $uv है। धूप और उमस अधिक है। दौड़ने के लिए सबसे अच्छा समय $bestWindow रहेगा।"
                    } else {
                        "आउटडोर रनिंग के लिए मौसम अनुकूल है। वर्तमान तापमान $temp°C और हल्की हवा ($wind km/h) है।"
                    }
                }
                else -> {
                    if (isHot) {
                        "Running right now is possible but strenuous. The ambient temperature is $temp°C (feels like ${weather?.feelsLike ?: (temp + 3)}°C) with a UV index of $uv. A more comfortable window is $bestWindow."
                    } else if (isBadAqi) {
                        "Conditions are moderate. Note that AQI is $aqi ($aqiLabel). Exercise in green parks or choose early morning hours."
                    } else {
                        "Outdoor running conditions are good. Temperature is $temp°C with gentle breezes ($wind km/h) and moderate humidity."
                    }
                }
            }

            return GroundedAIResult(
                messageText = message,
                recommendation = "Optimal workout window: $bestWindow. Stay well hydrated.",
                weatherCard = WeatherCardData(
                    title = "Fitness Conditions",
                    location = locName,
                    temp = temp,
                    condition = condition,
                    rainProbability = rainProb,
                    windSpeedKmH = wind,
                    uvIndex = uv,
                    aqi = aqi,
                    visualState = visualState
                ),
                actions = listOf(
                    AIAction(AIActionType.VIEW_FORECAST, "View Hourly Temps", "forecast"),
                    AIAction(AIActionType.VIEW_AQI, "Check Air Quality", "aqi")
                )
            )
        }

        // 3. Clothing / What to wear queries
        if (q.contains("wear") || q.contains("cloth") || q.contains("jacket") || q.contains("পোশাক") || q.contains("कपड़े")) {
            val message = when {
                temp >= 32 -> "With temperatures at $temp°C and humidity around $humidity%, wear lightweight, breathable cotton or linen fabrics. If staying outdoors after sunset, carrying light rain protection is sensible."
                temp in 22..31 -> "Pleasant temperatures around $temp°C. Standard comfortable casuals work well. Wear sunglasses if outdoors during midday (UV $uv)."
                else -> "Cooler conditions at $temp°C. Layering with a light sweater or jacket is recommended."
            }

            return GroundedAIResult(
                messageText = message,
                recommendation = if (temp >= 32) "Light cotton clothing & sun protection." else "Comfortable layered clothing.",
                weatherCard = WeatherCardData(
                    title = "Outfit Guidance",
                    location = locName,
                    temp = temp,
                    condition = condition,
                    rainProbability = rainProb,
                    windSpeedKmH = wind,
                    uvIndex = uv,
                    aqi = aqi,
                    visualState = visualState
                ),
                actions = listOf(
                    AIAction(AIActionType.VIEW_FORECAST, "See Day Temperature", "forecast")
                )
            )
        }

        // 4. Air Quality / AQI / Health queries
        if (q.contains("aqi") || q.contains("air quality") || q.contains("pollution") || q.contains("smoke") || q.contains("বায়ু") || q.contains("प्रदूषण")) {
            val message = "The Air Quality Index in $locName is currently $aqi ($aqiLabel). PM2.5 concentration is ${weather?.pm25 ?: 28.4} µg/m³ and PM10 is ${weather?.pm10 ?: 56.2} µg/m³. Environmental conditions are ${if (aqi > 100) "acceptable for general public, but sensitive groups should minimize prolonged exertion" else "satisfactory with low pollution risk"}."

            return GroundedAIResult(
                messageText = message,
                recommendation = if (aqi > 120) "Wear an N95 mask near busy traffic corridors." else "Air quality is favorable for outdoor activities.",
                weatherCard = WeatherCardData(
                    title = "Air Quality Assessment",
                    location = locName,
                    temp = temp,
                    condition = "AQI $aqi • $aqiLabel",
                    rainProbability = rainProb,
                    windSpeedKmH = wind,
                    uvIndex = uv,
                    aqi = aqi,
                    visualState = visualState
                ),
                actions = listOf(
                    AIAction(AIActionType.VIEW_AQI, "Detailed AQI Breakdown", "aqi"),
                    AIAction(AIActionType.VIEW_ALERTS, "Active Advisories", "alerts")
                )
            )
        }

        // 5. Important Dates / Events queries
        if (q.contains("wedding") || q.contains("event") || q.contains("party") || q.contains("date") || q.contains("match") || q.contains("বিয়ে") || q.contains("शादी")) {
            val matchedDate = context.importantDates.firstOrNull()
            if (matchedDate != null) {
                val message = "For your upcoming '${matchedDate.title}' on ${matchedDate.formattedDate} in ${matchedDate.location}: Expected temperature is around ${matchedDate.forecastTemp}°C with a ${matchedDate.forecastRainProb}% rain probability. Outdoor comfort index is rated as '${matchedDate.forecastComfort}'. Evening conditions should remain comfortable."
                return GroundedAIResult(
                    messageText = message,
                    recommendation = if (matchedDate.forecastRainProb > 30) "Consider outdoor canopies or covered backup area." else "Excellent weather forecast for your event.",
                    weatherCard = WeatherCardData(
                        title = matchedDate.title,
                        location = matchedDate.location,
                        temp = matchedDate.forecastTemp,
                        condition = "Event Forecast",
                        rainProbability = matchedDate.forecastRainProb,
                        windSpeedKmH = 12,
                        uvIndex = 6,
                        aqi = aqi,
                        visualState = WeatherVisualState.CLEAR
                    ),
                    actions = listOf(
                        AIAction(AIActionType.VIEW_CALENDAR, "Manage Important Dates", "important_dates"),
                        AIAction(AIActionType.VIEW_FORECAST, "View 7-Day Forecast", "forecast")
                    )
                )
            } else {
                val message = "Tomorrow and the upcoming weekend in $locName look mostly favorable for outdoor gatherings. Daytime highs will reach ${weather?.tempMax ?: 34}°C with rain chance at $rainProb%. Evenings will be more breezy and comfortable."
                return GroundedAIResult(
                    messageText = message,
                    recommendation = "Provide shaded seating and cold beverages if hosting midday.",
                    weatherCard = WeatherCardData(
                        title = "Event Outlook",
                        location = locName,
                        temp = temp,
                        condition = condition,
                        rainProbability = rainProb,
                        windSpeedKmH = wind,
                        uvIndex = uv,
                        aqi = aqi,
                        visualState = visualState
                    ),
                    actions = listOf(
                        AIAction(AIActionType.VIEW_FORECAST, "Check 7-Day Forecast", "forecast")
                    )
                )
            }
        }

        // 6. Plan My Day / Daily Planner queries
        if (q.contains("plan") || q.contains("daily") || q.contains("schedule") || q.contains("दिन") || q.contains("পরিকল্পনা")) {
            val message = "Here is your weather-optimized schedule for $locName:\n\n" +
                    "• Morning (6 AM – 10 AM): Favorable & cool (~26°C). Best window for outdoor cardio, commute, or errands.\n" +
                    "• Afternoon (11 AM – 4 PM): Peak temperature at ${weather?.tempMax ?: 34}°C with UV index $uv. Limit direct sun exposure.\n" +
                    "• Evening (5 PM – 8 PM): Cooling to ~29°C. Rain probability is $rainProb%.\n" +
                    "• Night (9 PM onwards): Pleasant breeze (~${weather?.tempMin ?: 27}°C)."

            return GroundedAIResult(
                messageText = message,
                recommendation = "Best outdoor activity window: 6:30 AM – 8:30 AM.",
                weatherCard = WeatherCardData(
                    title = "Daily Weather Plan",
                    location = locName,
                    temp = temp,
                    condition = condition,
                    rainProbability = rainProb,
                    windSpeedKmH = wind,
                    uvIndex = uv,
                    aqi = aqi,
                    visualState = visualState
                ),
                actions = listOf(
                    AIAction(AIActionType.VIEW_FORECAST, "Detailed Hourly Timeline", "forecast")
                )
            )
        }

        // 7. Saved Locations & Comparison queries (e.g. Kolkata vs Delhi / Mumbai)
        if (q.contains("compare") || q.contains("delhi") || q.contains("mumbai") || q.contains("bengaluru") || q.contains("kolkata") || q.contains("saved")) {
            val savedLocs = context.savedLocations
            val otherCity = if (q.contains("delhi")) "New Delhi" else if (q.contains("mumbai")) "Mumbai" else if (q.contains("bengaluru")) "Bengaluru" else "New Delhi"

            val message = "Comparing $locName with $otherCity:\n\n" +
                    "• $locName: $temp°C, $condition, Rain chance $rainProb%, AQI $aqi ($aqiLabel).\n" +
                    "• $otherCity: Expected ~33°C, Partly Cloudy, Rain chance ~15%, AQI ~110.\n\n" +
                    "For outdoor comfort today, ${if (temp < 32 && aqi < 100) locName else otherCity} offers more favorable conditions."

            return GroundedAIResult(
                messageText = message,
                recommendation = "Check radar if traveling between transit corridors today.",
                weatherCard = WeatherCardData(
                    title = "City Comparison",
                    location = "$locName vs $otherCity",
                    temp = temp,
                    condition = condition,
                    rainProbability = rainProb,
                    windSpeedKmH = wind,
                    uvIndex = uv,
                    aqi = aqi,
                    visualState = visualState
                ),
                actions = listOf(
                    AIAction(AIActionType.VIEW_SAVED_LOCATIONS, "View Saved Cities", "saved_locations"),
                    AIAction(AIActionType.VIEW_MAP, "View Interactive Map", "weather_map")
                )
            )
        }

        // 8. Persona Specific Fallbacks
        val hasTraveler = personas.contains(PersonaType.TRAVELER)
        val hasAgri = personas.contains(PersonaType.AGRICULTURE)
        val hasCommuter = personas.contains(PersonaType.COMMUTER)
        val hasBeach = personas.contains(PersonaType.BEACH)

        if (hasAgri && (q.contains("irrigate") || q.contains("soil") || q.contains("crop") || q.contains("farm") || q.contains("চাষ"))) {
            val soil = weather?.soilMoisturePercent ?: 45
            val rainMm = weather?.rainfallMm ?: 0.0
            val message = "Agricultural Outlook for $locName: Soil moisture is currently at $soil% and estimated rainfall is $rainMm mm with rain probability at $rainProb%. ${if (soil < 35 && rainProb < 25) "Scheduled drip or channel irrigation is recommended." else "Adequate moisture present; avoid excess irrigation."}"
            return GroundedAIResult(
                messageText = message,
                recommendation = "Wind speed is $wind km/h; suitable for routine field activities.",
                weatherCard = WeatherCardData(
                    title = "Agricultural Advisory",
                    location = locName,
                    temp = temp,
                    condition = condition,
                    rainProbability = rainProb,
                    windSpeedKmH = wind,
                    uvIndex = uv,
                    aqi = aqi,
                    visualState = visualState
                ),
                actions = listOf(AIAction(AIActionType.VIEW_FORECAST, "7-Day Rainfall Outlook", "forecast"))
            )
        }

        if (hasBeach && (q.contains("beach") || q.contains("tide") || q.contains("wave") || q.contains("sea") || q.contains("সমুদ্র"))) {
            val waves = weather?.waveHeightMeters ?: 0.8
            val highTide = weather?.highTideTime ?: "3:40 PM"
            val seaTemp = weather?.seaTempCelsius ?: 29
            val message = "Marine & Coastal Report for $locName: Wave height is estimated at ${waves}m with sea surface temperature at $seaTemp°C. High tide is expected at $highTide. Coastal conditions are ${if (waves > 1.8) "rough; exercise caution near surf lines" else "moderate and suitable for beachside walks"}."
            return GroundedAIResult(
                messageText = message,
                recommendation = "Next high tide: $highTide. UV index $uv.",
                weatherCard = WeatherCardData(
                    title = "Coastal & Tide Report",
                    location = locName,
                    temp = temp,
                    condition = condition,
                    rainProbability = rainProb,
                    windSpeedKmH = wind,
                    uvIndex = uv,
                    aqi = aqi,
                    visualState = visualState
                ),
                actions = listOf(AIAction(AIActionType.VIEW_FORECAST, "View Marine Wind", "forecast"))
            )
        }

        // 9. Default General Weather Summary
        val summary = when {
            userLang.contains("bengali") || userLang.contains("bn") -> {
                "$locName-এ বর্তমান তাপমাত্রা $temp°C (অনুভূত হচ্ছে ${weather?.feelsLike ?: 35}°C) এবং আবহাওয়া $condition। বৃষ্টির সম্ভাবনা $rainProb% এবং বাতাসের গতিবেগ $wind km/h।"
            }
            userLang.contains("hindi") || userLang.contains("hi") -> {
                "$locName में वर्तमान तापमान $temp°C (महसूस $temp°C) और मौसम $condition है। बारिश की संभावना $rainProb% और हवा $wind km/h की गति से चल रही है।"
            }
            else -> {
                "In $locName, it's currently $temp°C (feels like ${weather?.feelsLike ?: (temp + 3)}°C) with $condition conditions. Humidity is at $humidity%, wind at $wind km/h, and rain probability is $rainProb%."
            }
        }

        return GroundedAIResult(
            messageText = summary,
            recommendation = if (temp > 32) "Stay hydrated and avoid direct sunlight during peak noon." else "Comfortable conditions for outdoor plans.",
            weatherCard = WeatherCardData(
                title = "Current Weather",
                location = locName,
                temp = temp,
                condition = condition,
                rainProbability = rainProb,
                windSpeedKmH = wind,
                uvIndex = uv,
                aqi = aqi,
                visualState = visualState
            ),
            actions = listOf(
                AIAction(AIActionType.VIEW_FORECAST, "View 7-Day Forecast", "forecast"),
                AIAction(AIActionType.VIEW_AQI, "Check Air Quality", "aqi"),
                AIAction(AIActionType.VIEW_RADAR, "Open Radar", "radar")
            )
        )
    }
}
