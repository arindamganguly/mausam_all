package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.ImportantDate
import com.example.model.SavedLocation
import com.example.model.UserProfile
import com.example.model.WeatherAlert
import com.example.model.WeatherData
import com.example.model.ai.AIWeatherContext
import com.example.model.ai.ChatMessage
import com.example.model.ai.ChatRole
import com.example.repository.CalendarRepository
import com.example.repository.LocationRepository
import com.example.repository.MausamAIRepository
import com.example.repository.UserRepository
import com.example.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

private data class AIContextAggregate(
    val weather: WeatherData?,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val alerts: List<WeatherAlert>,
    val profile: UserProfile,
    val dates: List<ImportantDate>,
    val locations: List<SavedLocation>
)

class MausamAIViewModel(
    private val aiRepository: MausamAIRepository,
    private val weatherRepository: WeatherRepository,
    private val userRepository: UserRepository,
    private val calendarRepository: CalendarRepository,
    private val locationRepository: LocationRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _quickPrompts = MutableStateFlow<List<String>>(emptyList())
    val quickPrompts: StateFlow<List<String>> = _quickPrompts.asStateFlow()

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow()

    private val aiContextFlow = combine(
        weatherRepository.currentWeather,
        weatherRepository.hourlyForecast,
        weatherRepository.dailyForecast,
        weatherRepository.activeAlerts
    ) { weather, hourly, daily, alerts ->
        Tuple4(weather, hourly, daily, alerts)
    }.combine(userRepository.userProfile) { (weather, hourly, daily, alerts), profile ->
        Tuple5(weather, hourly, daily, alerts, profile)
    }.combine(calendarRepository.importantDates) { (weather, hourly, daily, alerts, profile), dates ->
        Tuple6(weather, hourly, daily, alerts, profile, dates)
    }.combine(locationRepository.savedLocations) { (weather, hourly, daily, alerts, profile, dates), locations ->
        AIContextAggregate(weather, hourly, daily, alerts, profile, dates, locations)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    init {
        viewModelScope.launch {
            aiContextFlow.collect { aggregate ->
                if (aggregate != null) {
                    val context = buildAIContext(aggregate)
                    _quickPrompts.value = aiRepository.getQuickPrompts(context)
                    if (_messages.value.isEmpty()) {
                        val greeting = aiRepository.getInitialGreeting(context)
                        _messages.value = listOf(greeting)
                    }
                }
            }
        }
    }

    fun updateInputText(newText: String) {
        _inputText.value = newText
    }

    fun sendMessage(customPrompt: String? = null) {
        val query = (customPrompt ?: _inputText.value).trim()
        if (query.isBlank() || _isLoading.value) return

        _inputText.value = ""
        _errorState.value = null

        val userMessage = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.USER,
            text = query
        )

        _messages.value = _messages.value + userMessage
        _isLoading.value = true

        viewModelScope.launch {
            try {
                val aggregate = aiContextFlow.value
                val context = if (aggregate != null) {
                    buildAIContext(aggregate)
                } else {
                    AIWeatherContext(
                        currentWeather = null,
                        hourly = emptyList(),
                        daily = emptyList(),
                        activeAlerts = emptyList(),
                        savedLocations = emptyList(),
                        importantDates = emptyList(),
                        userProfile = UserProfile(),
                        language = "English"
                    )
                }

                val aiResponse = aiRepository.sendMessage(query, context, _messages.value)
                _messages.value = _messages.value + aiResponse
            } catch (e: Exception) {
                _errorState.value = "MAUSAM AI is temporarily unavailable. Tap to retry."
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun onQuickPromptSelected(prompt: String) {
        sendMessage(prompt)
    }

    fun clearConversation() {
        val aggregate = aiContextFlow.value
        val greeting = if (aggregate != null) {
            aiRepository.getInitialGreeting(buildAIContext(aggregate))
        } else {
            ChatMessage(
                id = "greeting_cleared",
                role = ChatRole.ASSISTANT,
                text = "Conversation cleared. How can I assist you with today's weather?"
            )
        }
        _messages.value = listOf(greeting)
        _errorState.value = null
    }

    private fun buildAIContext(aggregate: AIContextAggregate): AIWeatherContext {
        return AIWeatherContext(
            currentWeather = aggregate.weather,
            hourly = aggregate.hourly,
            daily = aggregate.daily,
            activeAlerts = aggregate.alerts,
            savedLocations = aggregate.locations,
            importantDates = aggregate.dates,
            userProfile = aggregate.profile,
            language = aggregate.profile.appLanguage
        )
    }

    private data class Tuple4<A, B, C, D>(val a: A, val b: B, val c: C, val d: D)
    private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)
    private data class Tuple6<A, B, C, D, E, F>(val a: A, val b: B, val c: C, val d: D, val e: E, val f: F)
}
