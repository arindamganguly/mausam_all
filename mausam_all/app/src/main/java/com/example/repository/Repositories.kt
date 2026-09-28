package com.example.repository

import com.example.data.local.dao.ImportantDateDao
import com.example.data.local.dao.NotificationDao
import com.example.data.local.dao.SavedLocationDao
import com.example.data.local.dao.UserProfileDao
import com.example.data.local.dao.WeatherReportDao
import com.example.data.local.entity.ImportantDateEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.local.entity.SavedLocationEntity
import com.example.data.local.entity.UserProfileEntity
import com.example.data.local.entity.WeatherReportEntity
import com.example.data.preferences.UserPreferencesManager
import com.example.data.remote.ApiFactory
import com.example.data.remote.NominatimApiService
import com.example.data.remote.ZenApiService
import com.example.data.remote.createDefaultNominatimService
import com.example.model.AlertSeverity
import com.example.model.CrowdConditionType
import com.example.model.DateCategory
import com.example.model.ImportantDate
import com.example.model.NotificationItem
import com.example.model.PersonaType
import com.example.model.SavedLocation
import com.example.model.UserProfile
import com.example.model.WeatherReport
import com.example.model.WeatherVisualState
import com.example.utils.IndianLocations
import com.example.utils.LocationGeoItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ----------------------------------------------------
// USER REPOSITORY
// ----------------------------------------------------
interface UserRepository {
    val userProfile: Flow<UserProfile>
    val isOnboardingCompleted: Flow<Boolean>
    suspend fun updateProfile(profile: UserProfile)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun updateSelectedPersonas(personas: Set<PersonaType>)
    suspend fun updateLanguage(langCode: String)
}

class UserRepositoryImpl(
    private val userProfileDao: UserProfileDao,
    private val preferencesManager: UserPreferencesManager
) : UserRepository {

    override val userProfile: Flow<UserProfile> = userProfileDao.getUserProfile().map { entity ->
        if (entity != null) {
            val personas = entity.selectedPersonasJson.split(",")
                .mapNotNull { PersonaType.fromName(it.trim()) }
                .toSet()
            UserProfile(
                name = entity.name,
                emailOrPhone = entity.emailOrPhone,
                occupation = entity.occupation,
                gender = entity.gender,
                state = entity.state,
                district = entity.district,
                selectedPersonas = personas.ifEmpty { setOf(PersonaType.TRAVELER, PersonaType.FITNESS) },
                appLanguage = entity.appLanguageCode,
                isDarkMode = entity.isDarkMode,
                tempUnit = entity.tempUnit,
                windUnit = entity.windUnit,
                photoUrl = entity.photoUrl,
                firebaseUid = entity.firebaseUid,
                isGoogleSignedIn = entity.isGoogleSignedIn,
                isOtpVerified = entity.isOtpVerified
            )
        } else {
            // Default initial profile
            UserProfile()
        }
    }

    override val isOnboardingCompleted: Flow<Boolean> = preferencesManager.isOnboardingCompleted

    override suspend fun updateProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        val personasString = profile.selectedPersonas.joinToString(",") { it.name }
        val entity = UserProfileEntity(
            id = 1,
            name = profile.name,
            emailOrPhone = profile.emailOrPhone,
            occupation = profile.occupation,
            gender = profile.gender,
            state = profile.state,
            district = profile.district,
            selectedPersonasJson = personasString,
            appLanguageCode = profile.appLanguage,
            isDarkMode = profile.isDarkMode,
            tempUnit = profile.tempUnit,
            windUnit = profile.windUnit,
            isOnboardingCompleted = true,
            photoUrl = profile.photoUrl,
            firebaseUid = profile.firebaseUid,
            isGoogleSignedIn = profile.isGoogleSignedIn,
            isOtpVerified = profile.isOtpVerified
        )
        userProfileDao.insertOrUpdateProfile(entity)
        preferencesManager.setSelectedLanguage(profile.appLanguage)
        preferencesManager.setDarkMode(profile.isDarkMode)
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        preferencesManager.setOnboardingCompleted(completed)
    }

    override suspend fun updateSelectedPersonas(personas: Set<PersonaType>) = withContext(Dispatchers.IO) {
        val current = userProfileDao.getUserProfileOnce() ?: UserProfileEntity()
        val personasString = personas.joinToString(",") { it.name }
        userProfileDao.insertOrUpdateProfile(current.copy(selectedPersonasJson = personasString))
    }

    override suspend fun updateLanguage(langCode: String) = withContext(Dispatchers.IO) {
        preferencesManager.setSelectedLanguage(langCode)
        val current = userProfileDao.getUserProfileOnce() ?: UserProfileEntity()
        userProfileDao.insertOrUpdateProfile(current.copy(appLanguageCode = langCode))
    }
}

// ----------------------------------------------------
// CALENDAR REPOSITORY
// ----------------------------------------------------
interface CalendarRepository {
    val importantDates: Flow<List<ImportantDate>>
    suspend fun addDate(date: ImportantDate): Long
    suspend fun updateDate(date: ImportantDate)
    suspend fun deleteDate(id: Long)
    suspend fun seedSampleDatesIfEmpty()
}

class CalendarRepositoryImpl(
    private val importantDateDao: ImportantDateDao
) : CalendarRepository {

    override val importantDates: Flow<List<ImportantDate>> = importantDateDao.getAllDates().map { list ->
        list.map { entity ->
            val cat = try {
                DateCategory.valueOf(entity.category)
            } catch (e: Exception) {
                DateCategory.EVENT
            }
            ImportantDate(
                id = entity.id,
                title = entity.title,
                dateMillis = entity.dateMillis,
                formattedDate = entity.formattedDate,
                category = cat,
                notes = entity.notes,
                location = entity.location,
                forecastTemp = entity.forecastTemp,
                forecastRainProb = entity.forecastRainProb,
                forecastComfort = entity.forecastComfort
            )
        }
    }

    override suspend fun addDate(date: ImportantDate): Long = withContext(Dispatchers.IO) {
        importantDateDao.insertDate(
            ImportantDateEntity(
                id = date.id,
                title = date.title,
                dateMillis = date.dateMillis,
                formattedDate = date.formattedDate,
                category = date.category.name,
                notes = date.notes,
                location = date.location,
                forecastTemp = date.forecastTemp,
                forecastRainProb = date.forecastRainProb,
                forecastComfort = date.forecastComfort
            )
        )
    }

    override suspend fun updateDate(date: ImportantDate) = withContext(Dispatchers.IO) {
        importantDateDao.updateDate(
            ImportantDateEntity(
                id = date.id,
                title = date.title,
                dateMillis = date.dateMillis,
                formattedDate = date.formattedDate,
                category = date.category.name,
                notes = date.notes,
                location = date.location,
                forecastTemp = date.forecastTemp,
                forecastRainProb = date.forecastRainProb,
                forecastComfort = date.forecastComfort
            )
        )
    }

    override suspend fun deleteDate(id: Long) = withContext(Dispatchers.IO) {
        importantDateDao.deleteDateById(id)
    }

    override suspend fun seedSampleDatesIfEmpty() = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val dayMillis = 24 * 60 * 60 * 1000L
        val format = SimpleDateFormat("d MMMM", Locale.getDefault())

        val sample1 = ImportantDateEntity(
            title = "Wedding & Reception",
            dateMillis = now + 4 * dayMillis,
            formattedDate = format.format(Date(now + 4 * dayMillis)),
            category = DateCategory.EVENT.name,
            notes = "Evening banquet in outdoor garden lawn",
            location = "Kolkata",
            forecastTemp = 29,
            forecastRainProb = 35,
            forecastComfort = "Good"
        )
        val sample2 = ImportantDateEntity(
            title = "Cricket Tournament Match",
            dateMillis = now + 8 * dayMillis,
            formattedDate = format.format(Date(now + 8 * dayMillis)),
            category = DateCategory.SPORTS.name,
            notes = "Club league tournament at Eden Gardens ground",
            location = "Kolkata",
            forecastTemp = 32,
            forecastRainProb = 15,
            forecastComfort = "Excellent"
        )
        importantDateDao.insertDate(sample1)
        importantDateDao.insertDate(sample2)
        Unit
    }
}

// ----------------------------------------------------
// LOCATION REPOSITORY
// ----------------------------------------------------
interface LocationRepository {
    val savedLocations: Flow<List<SavedLocation>>
    val currentSelectedLocation: Flow<Triple<String, Double, Double>>
    suspend fun saveLocation(location: SavedLocation): Long
    suspend fun deleteLocation(id: Long)
    suspend fun setDefaultLocation(id: Long)
    suspend fun selectActiveLocation(city: String, lat: Double, lon: Double)
    suspend fun searchLocations(query: String): List<LocationGeoItem>
    suspend fun seedDefaultLocationsIfEmpty()
}

class LocationRepositoryImpl(
    private val savedLocationDao: SavedLocationDao,
    private val preferencesManager: UserPreferencesManager,
    private val nominatimService: NominatimApiService = createDefaultNominatimService()
) : LocationRepository {

    override val savedLocations: Flow<List<SavedLocation>> = savedLocationDao.getAllLocations().map { list ->
        list.map { entity ->
            val vState = try {
                WeatherVisualState.valueOf(entity.visualState)
            } catch (e: Exception) {
                WeatherVisualState.CLOUDY
            }
            SavedLocation(
                id = entity.id,
                name = entity.name,
                state = entity.state,
                country = entity.country,
                latitude = entity.latitude,
                longitude = entity.longitude,
                isDefault = entity.isDefault,
                currentTemp = entity.lastKnownTemp,
                condition = entity.condition,
                visualState = vState,
                highTemp = entity.highTemp,
                lowTemp = entity.lowTemp
            )
        }
    }

    override val currentSelectedLocation: Flow<Triple<String, Double, Double>> = preferencesManager.lastLocation

    override suspend fun saveLocation(location: SavedLocation): Long = withContext(Dispatchers.IO) {
        savedLocationDao.insertLocation(
            SavedLocationEntity(
                id = location.id,
                name = location.name,
                state = location.state,
                country = location.country,
                latitude = location.latitude,
                longitude = location.longitude,
                isDefault = location.isDefault,
                lastKnownTemp = location.currentTemp,
                condition = location.condition,
                visualState = location.visualState.name,
                highTemp = location.highTemp,
                lowTemp = location.lowTemp
            )
        )
    }

    override suspend fun deleteLocation(id: Long) = withContext(Dispatchers.IO) {
        savedLocationDao.deleteLocationById(id)
    }

    override suspend fun setDefaultLocation(id: Long) = withContext(Dispatchers.IO) {
        savedLocationDao.clearDefaultFlags()
        savedLocationDao.setDefaultLocation(id)
    }

    override suspend fun selectActiveLocation(city: String, lat: Double, lon: Double) {
        preferencesManager.setLastLocation(city, lat, lon)
    }

    override suspend fun searchLocations(query: String): List<LocationGeoItem> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return@withContext IndianLocations.searchLocations("")
        }

        try {
            val remoteResults = nominatimService.searchLocations(trimmed, limit = 10)
            if (remoteResults.isNotEmpty()) {
                val mapped = remoteResults.mapNotNull { dto ->
                    val lat = dto.lat?.toDoubleOrNull() ?: return@mapNotNull null
                    val lon = dto.lon?.toDoubleOrNull() ?: return@mapNotNull null
                    val addr = dto.address
                    val city = addr?.city
                        ?: addr?.town
                        ?: addr?.village
                        ?: addr?.municipality
                        ?: addr?.suburb
                        ?: dto.name?.ifBlank { trimmed }
                        ?: trimmed
                    val state = addr?.state ?: addr?.stateDistrict ?: addr?.country ?: "India"
                    val district = addr?.suburb ?: addr?.neighbourhood ?: addr?.stateDistrict ?: addr?.county ?: ""
                    val country = addr?.country ?: "India"

                    LocationGeoItem(
                        city = city,
                        district = district,
                        state = state,
                        country = country,
                        latitude = lat,
                        longitude = lon,
                        defaultTemp = 30,
                        condition = "Pleasant"
                    )
                }.distinctBy { "${it.city}_${it.state}_${it.latitude}_${it.longitude}" }

                if (mapped.isNotEmpty()) mapped else IndianLocations.searchLocations(trimmed)
            } else {
                IndianLocations.searchLocations(trimmed)
            }
        } catch (e: Exception) {
            IndianLocations.searchLocations(trimmed)
        }
    }

    override suspend fun seedDefaultLocationsIfEmpty() = withContext(Dispatchers.IO) {
        val locs = listOf(
            SavedLocationEntity(
                name = "Kolkata",
                state = "West Bengal",
                latitude = 22.5726,
                longitude = 88.3639,
                isDefault = true,
                lastKnownTemp = 32,
                condition = "Sunny",
                visualState = "CLEAR",
                highTemp = 34,
                lowTemp = 27
            ),
            SavedLocationEntity(
                name = "Bengaluru",
                state = "Karnataka",
                latitude = 12.9716,
                longitude = 77.5946,
                isDefault = false,
                lastKnownTemp = 26,
                condition = "Pleasant Breeze",
                visualState = "CLOUDY",
                highTemp = 29,
                lowTemp = 20
            ),
            SavedLocationEntity(
                name = "Mumbai",
                state = "Maharashtra",
                latitude = 19.0760,
                longitude = 72.8777,
                isDefault = false,
                lastKnownTemp = 30,
                condition = "Scattered Clouds",
                visualState = "CLOUDY",
                highTemp = 33,
                lowTemp = 26
            ),
            SavedLocationEntity(
                name = "New Delhi",
                state = "Delhi",
                latitude = 28.6139,
                longitude = 77.2090,
                isDefault = false,
                lastKnownTemp = 34,
                condition = "Hazy Sunshine",
                visualState = "FOG",
                highTemp = 36,
                lowTemp = 25
            )
        )
        for (loc in locs) {
            savedLocationDao.insertLocation(loc)
        }
    }
}

// ----------------------------------------------------
// NOTIFICATION REPOSITORY
// ----------------------------------------------------
interface NotificationRepository {
    val notifications: Flow<List<NotificationItem>>
    val unreadCount: Flow<Int>
    suspend fun markAsRead(id: Long)
    suspend fun markAllAsRead()
    suspend fun deleteNotification(id: Long)
    suspend fun clearAll()
    suspend fun seedInitialNotificationsIfEmpty()
    suspend fun fetchZenAlertNotifications()
}

class NotificationRepositoryImpl(
    private val notificationDao: NotificationDao,
    private val zenApiService: ZenApiService = ApiFactory.createZenService()
) : NotificationRepository {

    override val notifications: Flow<List<NotificationItem>> = notificationDao.getAllNotifications().map { list ->
        list.map { entity ->
            val sev = try {
                AlertSeverity.valueOf(entity.severity)
            } catch (e: Exception) {
                AlertSeverity.LOW
            }
            NotificationItem(
                id = entity.id,
                title = entity.title,
                message = entity.message,
                timestampFormatted = entity.timestampFormatted,
                timestampMillis = entity.timestampMillis,
                isRead = entity.isRead,
                severity = sev,
                category = entity.category
            )
        }
    }

    override val unreadCount: Flow<Int> = notificationDao.getUnreadCount()

    override suspend fun markAsRead(id: Long) = withContext(Dispatchers.IO) {
        notificationDao.markAsRead(id)
    }

    override suspend fun markAllAsRead() = withContext(Dispatchers.IO) {
        notificationDao.markAllAsRead()
    }

    override suspend fun deleteNotification(id: Long) = withContext(Dispatchers.IO) {
        notificationDao.deleteNotificationById(id)
    }

    override suspend fun clearAll() = withContext(Dispatchers.IO) {
        notificationDao.clearAllNotifications()
    }

    override suspend fun fetchZenAlertNotifications() {
        withContext(Dispatchers.IO) {
            try {
                val zenQuotes = zenApiService.getDailyZenQuote()
                val quoteItem = zenQuotes.firstOrNull()
                if (quoteItem != null && !quoteItem.quote.isNullOrBlank()) {
                    val entity = NotificationEntity(
                        title = "Zen Daily Mindfulness Alert",
                        message = "\"${quoteItem.quote}\" — ${quoteItem.author ?: "Zen Wisdom"}",
                        timestampFormatted = "Just now",
                        timestampMillis = System.currentTimeMillis(),
                        isRead = false,
                        severity = "LOW",
                        category = "Zen & Mindful"
                    )
                    notificationDao.insertNotification(entity)
                }
            } catch (e: Exception) {
                android.util.Log.d("NotificationRepository", "Zen API fetch fallback: ${e.message}")
                val fallbackEntity = NotificationEntity(
                    title = "Zen Mindful Weather Advisory",
                    message = "\"Peace comes from within. Do not seek it without.\" — Observe calm weather transitions.",
                    timestampFormatted = "Just now",
                    timestampMillis = System.currentTimeMillis(),
                    isRead = false,
                    severity = "LOW",
                    category = "Zen & Mindful"
                )
                notificationDao.insertNotification(fallbackEntity)
            }
        }
    }

    override suspend fun seedInitialNotificationsIfEmpty() {
        withContext(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val list = listOf(
                NotificationEntity(
                    title = "Rain Shower Alert",
                    message = "Light to moderate rain expected around 7:15 PM in your neighborhood.",
                    timestampFormatted = "10 mins ago",
                    timestampMillis = now - 10 * 60 * 1000L,
                    isRead = false,
                    severity = "MODERATE",
                    category = "Precipitation"
                ),
                NotificationEntity(
                    title = "Daily Fitness Window",
                    message = "Best running conditions between 6:00 AM – 8:00 AM tomorrow (26°C, mild breeze).",
                    timestampFormatted = "1 hour ago",
                    timestampMillis = now - 60 * 60 * 1000L,
                    isRead = false,
                    severity = "LOW",
                    category = "Fitness"
                ),
                NotificationEntity(
                    title = "High UV Index Advisory",
                    message = "UV Index will peak at 8 (Very High) between 12:00 PM and 2:30 PM. Sun protection recommended.",
                    timestampFormatted = "3 hours ago",
                    timestampMillis = now - 3 * 3600 * 1000L,
                    isRead = true,
                    severity = "MODERATE",
                    category = "Health"
                )
            )
            notificationDao.insertNotifications(list)
            fetchZenAlertNotifications()
        }
    }
}

// ----------------------------------------------------
// CROWD SOURCE REPOSITORY
// ----------------------------------------------------
interface CrowdSourceRepository {
    val reports: Flow<List<WeatherReport>>
    suspend fun submitReport(report: WeatherReport): Long
}

class CrowdSourceRepositoryImpl(
    private val weatherReportDao: WeatherReportDao
) : CrowdSourceRepository {

    override val reports: Flow<List<WeatherReport>> = weatherReportDao.getAllReports().map { list ->
        list.map { entity ->
            val type = try {
                CrowdConditionType.valueOf(entity.conditionType)
            } catch (e: Exception) {
                CrowdConditionType.RAIN
            }
            WeatherReport(
                id = entity.id,
                conditionType = type,
                locationName = entity.locationName,
                timestampMillis = entity.timestampMillis,
                notes = entity.notes,
                intensity = entity.intensity
            )
        }
    }

    override suspend fun submitReport(report: WeatherReport): Long = withContext(Dispatchers.IO) {
        weatherReportDao.insertReport(
            WeatherReportEntity(
                conditionType = report.conditionType.name,
                locationName = report.locationName,
                timestampMillis = report.timestampMillis,
                notes = report.notes,
                intensity = report.intensity
            )
        )
    }
}
