package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.CrowdConditionType
import com.example.model.DateCategory
import com.example.model.ImportantDate
import com.example.model.NotificationItem
import com.example.model.PersonaType
import com.example.model.SavedLocation
import com.example.model.UserProfile
import com.example.model.WeatherReport
import com.example.repository.CalendarRepository
import com.example.repository.CrowdSourceRepository
import com.example.repository.LocationRepository
import com.example.repository.NotificationRepository
import com.example.repository.UserRepository
import com.example.repository.WeatherRepository
import com.example.utils.IndianLocations
import com.example.utils.LocationGeoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ----------------------------------------------------
// ONBOARDING VIEWMODEL
// ----------------------------------------------------
class OnboardingViewModel(
    private val userRepository: UserRepository,
    private val locationRepository: LocationRepository,
    private val calendarRepository: CalendarRepository
) : ViewModel() {

    val isOnboardingCompleted: StateFlow<Boolean> = userRepository.isOnboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _selectedPersonas = MutableStateFlow<Set<PersonaType>>(
        setOf(PersonaType.TRAVELER, PersonaType.FITNESS)
    )
    val selectedPersonas: StateFlow<Set<PersonaType>> = _selectedPersonas.asStateFlow()

    private val _selectedLanguageCode = MutableStateFlow("en")
    val selectedLanguageCode: StateFlow<String> = _selectedLanguageCode.asStateFlow()

    fun togglePersona(persona: PersonaType) {
        val current = _selectedPersonas.value.toMutableSet()
        if (current.contains(persona)) {
            if (current.size > 1) current.remove(persona) // keep at least 1
        } else {
            current.add(persona)
        }
        _selectedPersonas.value = current
    }

    fun selectLanguage(code: String) {
        _selectedLanguageCode.value = code
    }

    fun completeOnboarding(selectedCity: String = "Kolkata", state: String = "West Bengal", lat: Double = 22.5726, lon: Double = 88.3639) {
        viewModelScope.launch {
            userRepository.updateSelectedPersonas(_selectedPersonas.value)
            userRepository.updateLanguage(_selectedLanguageCode.value)
            locationRepository.selectActiveLocation(selectedCity, lat, lon)
            userRepository.setOnboardingCompleted(true)
        }
    }
}

// ----------------------------------------------------
// USER PROFILE & BASIC INFO VIEWMODEL
// ----------------------------------------------------
class UserProfileViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = userRepository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    fun updateBasicInfo(
        name: String,
        emailOrPhone: String,
        occupation: String,
        gender: String,
        state: String,
        district: String
    ) {
        viewModelScope.launch {
            val current = userProfile.value
            val updated = current.copy(
                name = name.ifBlank { current.name },
                emailOrPhone = emailOrPhone.ifBlank { current.emailOrPhone },
                occupation = occupation,
                gender = gender,
                state = state,
                district = district
            )
            userRepository.updateProfile(updated)
        }
    }

    fun updatePersonas(personas: Set<PersonaType>) {
        viewModelScope.launch {
            userRepository.updateSelectedPersonas(personas)
        }
    }

    fun updateLanguage(langCode: String) {
        viewModelScope.launch {
            userRepository.updateLanguage(langCode)
        }
    }

    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            val current = userProfile.value
            userRepository.updateProfile(current.copy(isDarkMode = enabled))
        }
    }
}

// ----------------------------------------------------
// CALENDAR VIEWMODEL
// ----------------------------------------------------
class CalendarViewModel(
    private val calendarRepository: CalendarRepository
) : ViewModel() {

    val importantDates: StateFlow<List<ImportantDate>> = calendarRepository.importantDates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addDate(
        title: String,
        dateMillis: Long,
        category: DateCategory,
        notes: String,
        location: String
    ) {
        viewModelScope.launch {
            val formatted = SimpleDateFormat("d MMMM", Locale.getDefault()).format(Date(dateMillis))
            val newDate = ImportantDate(
                title = title,
                dateMillis = dateMillis,
                formattedDate = formatted,
                category = category,
                notes = notes,
                location = location,
                forecastTemp = 31,
                forecastRainProb = 25,
                forecastComfort = "Good"
            )
            calendarRepository.addDate(newDate)
        }
    }

    fun deleteDate(id: Long) {
        viewModelScope.launch {
            calendarRepository.deleteDate(id)
        }
    }
}

// ----------------------------------------------------
// SAVED LOCATIONS & SEARCH VIEWMODEL
// ----------------------------------------------------
class SavedLocationsViewModel(
    private val locationRepository: LocationRepository
) : ViewModel() {

    val savedLocations: StateFlow<List<SavedLocation>> = locationRepository.savedLocations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _searchResults = MutableStateFlow<List<LocationGeoItem>>(IndianLocations.POPULAR_LOCATIONS.take(6))
    val searchResults: StateFlow<List<LocationGeoItem>> = _searchResults.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _searchResults.value = locationRepository.searchLocations(query)
        }
    }

    fun addLocation(item: LocationGeoItem) {
        viewModelScope.launch {
            val loc = SavedLocation(
                name = item.city,
                state = item.state,
                country = item.country,
                latitude = item.latitude,
                longitude = item.longitude,
                isDefault = false,
                currentTemp = item.defaultTemp,
                condition = item.condition
            )
            locationRepository.saveLocation(loc)
        }
    }

    fun deleteLocation(id: Long) {
        viewModelScope.launch {
            locationRepository.deleteLocation(id)
        }
    }

    fun setDefaultLocation(id: Long) {
        viewModelScope.launch {
            locationRepository.setDefaultLocation(id)
        }
    }
}

// ----------------------------------------------------
// NOTIFICATIONS VIEWMODEL
// ----------------------------------------------------
class NotificationViewModel(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    val notifications: StateFlow<List<NotificationItem>> = notificationRepository.notifications
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadCount: StateFlow<Int> = notificationRepository.unreadCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun markAsRead(id: Long) {
        viewModelScope.launch {
            notificationRepository.markAsRead(id)
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            notificationRepository.markAllAsRead()
        }
    }

    fun deleteNotification(id: Long) {
        viewModelScope.launch {
            notificationRepository.deleteNotification(id)
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            notificationRepository.clearAll()
        }
    }
}

// ----------------------------------------------------
// CROWD SOURCE VIEWMODEL
// ----------------------------------------------------
class CrowdSourceViewModel(
    private val crowdSourceRepository: CrowdSourceRepository
) : ViewModel() {

    val reports: StateFlow<List<WeatherReport>> = crowdSourceRepository.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _submissionSuccess = MutableStateFlow(false)
    val submissionSuccess: StateFlow<Boolean> = _submissionSuccess.asStateFlow()

    fun submitReport(
        condition: CrowdConditionType,
        location: String,
        notes: String,
        intensity: String
    ) {
        viewModelScope.launch {
            val report = WeatherReport(
                conditionType = condition,
                locationName = location,
                notes = notes,
                intensity = intensity,
                timestampMillis = System.currentTimeMillis()
            )
            crowdSourceRepository.submitReport(report)
            _submissionSuccess.value = true
        }
    }

    fun resetSubmissionStatus() {
        _submissionSuccess.value = false
    }
}
