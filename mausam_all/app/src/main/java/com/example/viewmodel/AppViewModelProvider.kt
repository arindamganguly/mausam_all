package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.local.MausamDatabase
import com.example.data.preferences.UserPreferencesManager
import com.example.auth.GoogleAuthManager
import com.example.repository.CalendarRepositoryImpl
import com.example.repository.CrowdSourceRepositoryImpl
import com.example.repository.EmailJsRepositoryImpl
import com.example.repository.FirestoreRepositoryImpl
import com.example.repository.LocationRepositoryImpl
import com.example.repository.MausamAIRepositoryImpl
import com.example.repository.NotificationRepositoryImpl
import com.example.repository.TranslationRepositoryImpl
import com.example.repository.UserRepositoryImpl
import com.example.repository.WeatherRepositoryImpl

class MausamAppContainer(context: Context) {
    val database = MausamDatabase.getDatabase(context)
    val preferencesManager = UserPreferencesManager(context)

    val weatherRepository = WeatherRepositoryImpl(database.cachedWeatherDao())
    val userRepository = UserRepositoryImpl(database.userProfileDao(), preferencesManager)
    val calendarRepository = CalendarRepositoryImpl(database.importantDateDao())
    val locationRepository = LocationRepositoryImpl(database.savedLocationDao(), preferencesManager)
    val notificationRepository = NotificationRepositoryImpl(database.notificationDao())
    val crowdSourceRepository = CrowdSourceRepositoryImpl(database.weatherReportDao())
    val aiRepository = MausamAIRepositoryImpl()
    val translationRepository = TranslationRepositoryImpl()

    val googleAuthManager = GoogleAuthManager(context)
    val phoneAuthManager = com.example.auth.PhoneAuthManager()
    val firestoreRepository = FirestoreRepositoryImpl()
    val emailJsRepository = EmailJsRepositoryImpl()
}

class ViewModelFactory(private val container: MausamAppContainer) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(WeatherViewModel::class.java) -> {
                WeatherViewModel(
                    container.weatherRepository,
                    container.userRepository,
                    container.calendarRepository,
                    container.locationRepository,
                    container.notificationRepository
                ) as T
            }
            modelClass.isAssignableFrom(MausamAIViewModel::class.java) -> {
                MausamAIViewModel(
                    container.aiRepository,
                    container.weatherRepository,
                    container.userRepository,
                    container.calendarRepository,
                    container.locationRepository
                ) as T
            }
            modelClass.isAssignableFrom(OnboardingViewModel::class.java) -> {
                OnboardingViewModel(
                    container.userRepository,
                    container.locationRepository,
                    container.calendarRepository,
                    container.translationRepository
                ) as T
            }
            modelClass.isAssignableFrom(UserProfileViewModel::class.java) -> {
                UserProfileViewModel(
                    container.userRepository,
                    container.translationRepository,
                    container.googleAuthManager,
                    container.firestoreRepository,
                    container.emailJsRepository,
                    container.phoneAuthManager
                ) as T
            }
            modelClass.isAssignableFrom(CalendarViewModel::class.java) -> {
                CalendarViewModel(container.calendarRepository) as T
            }
            modelClass.isAssignableFrom(SavedLocationsViewModel::class.java) -> {
                SavedLocationsViewModel(container.locationRepository) as T
            }
            modelClass.isAssignableFrom(NotificationViewModel::class.java) -> {
                NotificationViewModel(container.notificationRepository) as T
            }
            modelClass.isAssignableFrom(CrowdSourceViewModel::class.java) -> {
                CrowdSourceViewModel(container.crowdSourceRepository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
