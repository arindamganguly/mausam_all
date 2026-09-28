package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.ImportantDate
import com.example.model.MapLayerType
import com.example.model.PersonalizedRecommendation
import com.example.model.UserProfile
import com.example.model.WeatherAlert
import com.example.model.WeatherData
import com.example.personalization.PersonalizationEngine
import com.example.repository.CalendarRepository
import com.example.repository.LocationRepository
import com.example.repository.NotificationRepository
import com.example.repository.UserRepository
import com.example.repository.WeatherRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface WeatherUiState {
    object Loading : WeatherUiState
    data class Success(
        val weather: WeatherData,
        val hourlyForecast: List<HourlyForecast>,
        val dailyForecast: List<DailyForecast>,
        val activeAlerts: List<WeatherAlert>,
        val recommendations: List<PersonalizedRecommendation>,
        val isOffline: Boolean,
        val lastUpdatedString: String
    ) : WeatherUiState
    data class Error(val message: String, val cachedData: WeatherData? = null) : WeatherUiState
}

private data class WeatherCoreBundle(
    val weather: WeatherData?,
    val hourly: List<HourlyForecast>,
    val daily: List<DailyForecast>,
    val alerts: List<WeatherAlert>,
    val isOffline: Boolean
)

class WeatherViewModel(
    private val weatherRepository: WeatherRepository,
    private val userRepository: UserRepository,
    private val calendarRepository: CalendarRepository,
    private val locationRepository: LocationRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    val userProfile: StateFlow<UserProfile> = userRepository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    val importantDates: StateFlow<List<ImportantDate>> = calendarRepository.importantDates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotificationsCount: StateFlow<Int> = notificationRepository.unreadCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val soilMoistureData: StateFlow<com.example.model.SoilMoistureData> = weatherRepository.soilMoistureData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.model.SoilMoistureData())

    val marineSurfData: StateFlow<com.example.model.MarineSurfData> = weatherRepository.marineSurfData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.model.MarineSurfData())

    val openUvData: StateFlow<com.example.model.OpenUvData> = weatherRepository.openUvData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.model.OpenUvData())

    val trafficData: StateFlow<com.example.model.TrafficData> = weatherRepository.trafficData
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), com.example.model.TrafficData())

    private val _selectedMapLayer = MutableStateFlow(MapLayerType.RADAR)
    val selectedMapLayer: StateFlow<MapLayerType> = _selectedMapLayer.asStateFlow()

    fun setSelectedMapLayer(layer: MapLayerType) {
        _selectedMapLayer.value = layer
    }


    val weatherUiState: StateFlow<WeatherUiState> = combine(
        weatherRepository.currentWeather,
        weatherRepository.hourlyForecast,
        weatherRepository.dailyForecast,
        weatherRepository.activeAlerts,
        weatherRepository.isOffline
    ) { weather, hourly, daily, alerts, isOffline ->
        WeatherCoreBundle(weather, hourly, daily, alerts, isOffline)
    }.combine(userRepository.userProfile) { bundle, profile ->
        Pair(bundle, profile)
    }.combine(calendarRepository.importantDates) { (bundle, profile), dates ->
        val weather = bundle.weather
        if (weather != null) {
            val recs = PersonalizationEngine.generateRecommendations(weather, profile, dates)
            val timeDiffMinutes = ((System.currentTimeMillis() - weather.lastUpdatedMillis) / (60 * 1000)).coerceAtLeast(0)
            val updatedString = if (timeDiffMinutes < 1) "Just now" else "$timeDiffMinutes minutes ago"

            WeatherUiState.Success(
                weather = weather,
                hourlyForecast = bundle.hourly,
                dailyForecast = bundle.daily,
                activeAlerts = bundle.alerts,
                recommendations = recs,
                isOffline = bundle.isOffline,
                lastUpdatedString = updatedString
            )
        } else {
            WeatherUiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WeatherUiState.Loading
    )

    init {
        viewModelScope.launch {
            // Seed initial data if empty
            calendarRepository.seedSampleDatesIfEmpty()
            locationRepository.seedDefaultLocationsIfEmpty()
            notificationRepository.seedInitialNotificationsIfEmpty()

            // Observe current selected location and fetch weather
            locationRepository.currentSelectedLocation.collect { (city, lat, lon) ->
                loadWeatherForLocation(city, "India", lat, lon)
            }
        }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _isRefreshing.value = true
            val (city, lat, lon) = (weatherUiState.value as? WeatherUiState.Success)?.weather?.let {
                Triple(it.locationName, it.latitude, it.longitude)
            } ?: Triple("Kolkata", 22.5726, 88.3639)

            weatherRepository.fetchWeather(city, "India", lat, lon, forceRefresh = true)
            _isRefreshing.value = false
        }
    }

    fun loadWeatherForLocation(city: String, state: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            weatherRepository.fetchWeather(city, state, lat, lon)
        }
    }

    fun selectLocation(city: String, state: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            locationRepository.selectActiveLocation(city, lat, lon)
            weatherRepository.fetchWeather(city, state, lat, lon)
        }
    }
}
