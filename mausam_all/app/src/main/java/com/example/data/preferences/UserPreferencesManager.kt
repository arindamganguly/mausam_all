package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "mausam_preferences")

class UserPreferencesManager(private val context: Context) {

    companion object {
        val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val KEY_SELECTED_LANGUAGE = stringPreferencesKey("selected_language")
        val KEY_LAST_LATITUDE = doublePreferencesKey("last_latitude")
        val KEY_LAST_LONGITUDE = doublePreferencesKey("last_longitude")
        val KEY_LAST_CITY_NAME = stringPreferencesKey("last_city_name")
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_TEMP_UNIT = stringPreferencesKey("temp_unit")
    }

    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val selectedLanguage: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_SELECTED_LANGUAGE] ?: "en"
    }

    val lastLocation: Flow<Triple<String, Double, Double>> = context.dataStore.data.map { preferences ->
        val city = preferences[KEY_LAST_CITY_NAME] ?: "Kolkata"
        val lat = preferences[KEY_LAST_LATITUDE] ?: 22.5726
        val lon = preferences[KEY_LAST_LONGITUDE] ?: 88.3639
        Triple(city, lat, lon)
    }

    val isDarkMode: Flow<Boolean?> = context.dataStore.data.map { preferences ->
        preferences[KEY_DARK_MODE]
    }

    val tempUnit: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_TEMP_UNIT] ?: "°C"
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setSelectedLanguage(langCode: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SELECTED_LANGUAGE] = langCode
        }
    }

    suspend fun setLastLocation(city: String, lat: Double, lon: Double) {
        context.dataStore.edit { preferences ->
            preferences[KEY_LAST_CITY_NAME] = city
            preferences[KEY_LAST_LATITUDE] = lat
            preferences[KEY_LAST_LONGITUDE] = lon
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_DARK_MODE] = enabled
        }
    }

    suspend fun setTempUnit(unit: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_TEMP_UNIT] = unit
        }
    }
}
