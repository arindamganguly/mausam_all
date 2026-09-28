package com.example.repository

import android.util.Log
import com.example.BuildConfig
import com.example.data.ai.GeminiContent
import com.example.data.ai.GeminiGenerateRequest
import com.example.data.ai.GeminiGenerationConfig
import com.example.data.ai.GeminiPart
import com.example.data.ai.GeminiRetrofitClient
import com.example.data.ai.MausamAIEngine
import com.example.model.PersonaType
import com.example.model.ai.AIAction
import com.example.model.ai.AIActionType
import com.example.model.ai.AIWeatherContext
import com.example.model.ai.ChatMessage
import com.example.model.ai.ChatRole
import com.example.model.ai.WeatherCardData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

interface MausamAIRepository {
    suspend fun sendMessage(
        prompt: String,
        context: AIWeatherContext,
        history: List<ChatMessage>
    ): ChatMessage

    fun getInitialGreeting(context: AIWeatherContext): ChatMessage

    fun getQuickPrompts(context: AIWeatherContext): List<String>
}

class MausamAIRepositoryImpl : MausamAIRepository {

    private val tag = "MausamAIRepository"

    override suspend fun sendMessage(
        prompt: String,
        context: AIWeatherContext,
        history: List<ChatMessage>
    ): ChatMessage = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        // Check if real API key is configured
        val hasRealApiKey = apiKey.isNotBlank() && apiKey != "MY_GEMINI_API_KEY"

        if (hasRealApiKey) {
            try {
                val systemPrompt = buildSystemInstruction(context)
                val contentsList = mutableListOf<GeminiContent>()

                // Add recent history context (up to 4 previous turns)
                history.takeLast(4).forEach { msg ->
                    val role = if (msg.role == ChatRole.USER) "user" else "model"
                    contentsList.add(GeminiContent(role = role, parts = listOf(GeminiPart(text = msg.text))))
                }

                // Add current prompt
                contentsList.add(GeminiContent(role = roleUser, parts = listOf(GeminiPart(text = prompt))))

                val request = GeminiGenerateRequest(
                    contents = contentsList,
                    systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt))),
                    generationConfig = GeminiGenerationConfig(
                        temperature = 0.6f,
                        topP = 0.9f,
                        maxOutputTokens = 600
                    )
                )

                val response = GeminiRetrofitClient.service.generateContent(apiKey, request)
                val responseText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text

                if (!responseText.isNullOrBlank()) {
                    val localResult = MausamAIEngine.processQueryLocally(prompt, context)
                    return@withContext ChatMessage(
                        id = UUID.randomUUID().toString(),
                        role = ChatRole.ASSISTANT,
                        text = responseText.trim(),
                        recommendation = localResult.recommendation,
                        weatherCard = localResult.weatherCard,
                        actions = localResult.actions
                    )
                }
            } catch (e: Exception) {
                Log.w(tag, "Gemini API call failed or timed out, falling back to local engine: ${e.message}")
            }
        }

        // Seamless local grounding engine fallback
        val localResult = MausamAIEngine.processQueryLocally(prompt, context)
        ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.ASSISTANT,
            text = localResult.messageText,
            recommendation = localResult.recommendation,
            weatherCard = localResult.weatherCard,
            actions = localResult.actions
        )
    }

    override fun getInitialGreeting(context: AIWeatherContext): ChatMessage {
        val weather = context.currentWeather
        val loc = weather?.locationName ?: "your city"
        val temp = weather?.currentTemp ?: 32
        val cond = weather?.condition ?: "Clear"
        val userLang = context.language.lowercase()

        val text = when {
            userLang.contains("bengali") || userLang.contains("bn") -> {
                "নমস্কার! আমি মৌসম AI — আপনার ব্যক্তিগত আবহাওয়া সহকারী। $loc-এ বর্তমান তাপমাত্রা $temp°C এবং আবহাওয়া $cond। আজকের দিনটি কীভাবে পরিকল্পনা করবেন বা আবহাওয়া সম্পর্কে যেকোনো প্রশ্ন করতে পারেন।"
            }
            userLang.contains("hindi") || userLang.contains("hi") -> {
                "नमस्ते! मैं मौसम AI हूँ — आपका व्यक्तिगत मौसम सहायक। $loc में वर्तमान तापमान $temp°C और मौसम $cond है। अपने दिन की योजना या मौसम से जुड़े किसी भी सवाल के लिए पूछ सकते हैं।"
            }
            else -> {
                "Hello! I am MAUSAM AI, your personal weather assistant. Conditions in $loc are currently $temp°C with $cond. How can I help you plan your day around the weather?"
            }
        }

        val localResult = MausamAIEngine.processQueryLocally("plan my day", context)

        return ChatMessage(
            id = "greeting_initial",
            role = ChatRole.ASSISTANT,
            text = text,
            weatherCard = localResult.weatherCard,
            recommendation = "Ask me about rain, running times, outfits, air quality, or saved dates.",
            actions = listOf(
                AIAction(AIActionType.VIEW_FORECAST, "View Forecast", "forecast"),
                AIAction(AIActionType.VIEW_AQI, "Check AQI", "aqi")
            )
        )
    }

    override fun getQuickPrompts(context: AIWeatherContext): List<String> {
        val list = mutableListOf<String>()
        val personas = context.userProfile.selectedPersonas

        if (personas.contains(PersonaType.TRAVELER)) {
            list.add("What should I pack?")
            list.add("Destination weather")
        }
        if (personas.contains(PersonaType.FITNESS)) {
            list.add("Can I go running now?")
            list.add("Best outdoor time")
        }
        if (personas.contains(PersonaType.HEALTH)) {
            list.add("Is the air quality safe?")
            list.add("UV index advisory")
        }
        if (personas.contains(PersonaType.FAMILY)) {
            list.add("School commute weather")
            list.add("Evening family forecast")
        }
        if (personas.contains(PersonaType.AGRICULTURE)) {
            list.add("Rainfall & irrigation advice")
            list.add("Soil & farm outlook")
        }
        if (personas.contains(PersonaType.COMMUTER)) {
            list.add("How will my commute be?")
            list.add("Visibility & fog alert")
        }
        if (personas.contains(PersonaType.BEACH)) {
            list.add("Beach & wave condition")
            list.add("Tide timings today")
        }
        if (personas.contains(PersonaType.EVENTS)) {
            list.add("Weather for outdoor event")
            list.add("Check rain probability")
        }

        // Add standard core actions
        list.add("Will it rain today?")
        list.add("What should I wear?")
        list.add("Plan my day")
        list.add("Compare Kolkata and Delhi")

        return list.distinct().take(8)
    }

    private fun buildSystemInstruction(context: AIWeatherContext): String {
        val w = context.currentWeather
        val user = context.userProfile
        val personas = user.selectedPersonas.joinToString(", ") { it.name }
        val dates = context.importantDates.joinToString("; ") { "${it.title} on ${it.formattedDate} in ${it.location}" }
        val saved = context.savedLocations.joinToString(", ") { it.name }

        return """
            You are "MAUSAM AI" - Your Personal Weather Assistant, built inside the MAUSAM weather app.
            Your role is to answer: "What does the weather mean for ME?"
            Interpret weather data to give actionable, empathetic, practical, and concise recommendations.
            
            Current Weather Context:
            - Location: ${w?.locationName ?: "Kolkata"}, ${w?.state ?: "West Bengal"}, ${w?.country ?: "India"}
            - Temperature: ${w?.currentTemp ?: 32}°C (Feels like ${w?.feelsLike ?: 35}°C)
            - Condition: ${w?.condition ?: "Clear"}
            - Rain Probability: ${w?.rainProbability ?: 20}%
            - Rainfall: ${w?.rainfallMm ?: 0.0} mm
            - Humidity: ${w?.humidity ?: 65}%
            - Wind: ${w?.windSpeedKmH ?: 14} km/h (${w?.windDirection ?: "SE"})
            - UV Index: ${w?.uvIndex ?: 6}
            - AQI: ${w?.aqi ?: 75} (${w?.aqiCategory?.label ?: "Moderate"})
            - Visibility: ${w?.visibilityKm ?: 7.5} km
            - Sunrise / Sunset: ${w?.sunrise ?: "5:42 AM"} / ${w?.sunset ?: "6:18 PM"}
            - Wave Height: ${w?.waveHeightMeters ?: 0.8}m, Sea Temp: ${w?.seaTempCelsius ?: 29}°C
            - Soil Moisture: ${w?.soilMoisturePercent ?: 45}%
            
            User Profile:
            - Name: ${user.name}
            - Occupation: ${user.occupation}
            - Selected Personas: $personas
            - Saved Locations: $saved
            - Saved Important Dates: $dates
            - Language: ${context.language}
            
            Rules:
            1. DO NOT invent fake weather. Use only the provided context.
            2. Never use emojis in responses.
            3. Keep responses concise, clear, and focused on real-world actions.
            4. If health-related, provide environmental data (AQI/UV) and recommend consulting doctors for medical conditions.
            5. Respond in the user's requested language (${context.language}).
            6. Tone: Calm, professional, friendly, helpful.
        """.trimIndent()
    }

    companion object {
        private const val roleUser = "user"
    }
}
