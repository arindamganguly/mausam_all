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

import com.example.repository.TranslationRepository

// ----------------------------------------------------
// ONBOARDING VIEWMODEL
// ----------------------------------------------------
class OnboardingViewModel(
    private val userRepository: UserRepository,
    private val locationRepository: LocationRepository,
    private val calendarRepository: CalendarRepository,
    private val translationRepository: TranslationRepository
) : ViewModel() {

    val isOnboardingCompleted: StateFlow<Boolean> = userRepository.isOnboardingCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _selectedPersonas = MutableStateFlow<Set<PersonaType>>(
        setOf(PersonaType.HEALTH)
    )
    val selectedPersonas: StateFlow<Set<PersonaType>> = _selectedPersonas.asStateFlow()

    private val _selectedLanguageCode = MutableStateFlow("en")
    val selectedLanguageCode: StateFlow<String> = _selectedLanguageCode.asStateFlow()

    private val _translatedStrings = MutableStateFlow<Map<String, String>>(emptyMap())
    val translatedStrings: StateFlow<Map<String, String>> = _translatedStrings.asStateFlow()

    init {
        updateTranslations(_selectedLanguageCode.value)
    }

    fun selectSinglePersona(persona: PersonaType) {
        _selectedPersonas.value = setOf(persona)
        viewModelScope.launch {
            userRepository.updateSelectedPersonas(setOf(persona))
        }
    }

    fun togglePersona(persona: PersonaType) {
        _selectedPersonas.value = setOf(persona)
        viewModelScope.launch {
            userRepository.updateSelectedPersonas(setOf(persona))
        }
    }

    fun selectLanguage(code: String) {
        _selectedLanguageCode.value = code
        updateTranslations(code)
    }

    private fun updateTranslations(code: String) {
        viewModelScope.launch {
            _translatedStrings.value = translationRepository.getCoreUiTranslations(code)
        }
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
data class OtpState(
    val isSending: Boolean = false,
    val isSent: Boolean = false,
    val sentCode: String = "",
    val timestamp: String = "",
    val generatedAtMillis: Long = 0L,
    val timerSeconds: Int = 0,
    val location: String = "",
    val preferences: String = "",
    val targetEmail: String = "",
    val targetName: String = "",
    val message: String = "",
    val isVerified: Boolean = false,
    val error: String? = null
)

data class PhoneAuthState(
    val isSending: Boolean = false,
    val isCodeSent: Boolean = false,
    val verificationId: String? = null,
    val resendToken: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken? = null,
    val sentOtpCode: String = "",
    val generatedAtMillis: Long = 0L,
    val timerSeconds: Int = 0,
    val isVerified: Boolean = false,
    val phoneNumber: String = "",
    val message: String? = null,
    val error: String? = null
)

class UserProfileViewModel(
    private val userRepository: UserRepository,
    private val translationRepository: TranslationRepository,
    private val googleAuthManager: com.example.auth.GoogleAuthManager? = null,
    private val firestoreRepository: com.example.repository.FirestoreRepository = com.example.repository.FirestoreRepositoryImpl(),
    private val emailJsRepository: com.example.repository.EmailJsRepository = com.example.repository.EmailJsRepositoryImpl(),
    private val phoneAuthManager: com.example.auth.PhoneAuthManager = com.example.auth.PhoneAuthManager(),
    private val fast2SmsRepository: com.example.repository.Fast2SmsRepository = com.example.repository.Fast2SmsRepositoryImpl()
) : ViewModel() {

    val userProfile: StateFlow<UserProfile> = userRepository.userProfile
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfile())

    private val _translatedStrings = MutableStateFlow<Map<String, String>>(emptyMap())
    val translatedStrings: StateFlow<Map<String, String>> = _translatedStrings.asStateFlow()

    private val _otpState = MutableStateFlow(OtpState())
    val otpState: StateFlow<OtpState> = _otpState.asStateFlow()

    private val _phoneAuthState = MutableStateFlow(PhoneAuthState())
    val phoneAuthState: StateFlow<PhoneAuthState> = _phoneAuthState.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authMessage = MutableStateFlow<String?>(null)
    val authMessage: StateFlow<String?> = _authMessage.asStateFlow()

    private var timerJob: kotlinx.coroutines.Job? = null
    private var emailJsTimerJob: kotlinx.coroutines.Job? = null

    init {
        viewModelScope.launch {
            userProfile.collect { profile ->
                _translatedStrings.value = translationRepository.getCoreUiTranslations(profile.appLanguage)
            }
        }
    }

    fun signInWithGoogle() {
        val authMgr = googleAuthManager ?: return
        viewModelScope.launch {
            _authLoading.value = true
            _authMessage.value = "Signing in with Google..."
            val result = authMgr.signInWithGoogle()
            if (result.isSuccess) {
                val gUser = result.getOrThrow()
                val current = userProfile.value
                val updated = current.copy(
                    name = gUser.displayName.ifBlank { current.name },
                    emailOrPhone = gUser.email.ifBlank { current.emailOrPhone },
                    photoUrl = gUser.photoUrl.ifBlank { current.photoUrl },
                    firebaseUid = gUser.uid,
                    isGoogleSignedIn = true
                )
                userRepository.updateProfile(updated)
                // Save remaining Basic Info fields in Firestore using Firebase UID
                firestoreRepository.saveBasicInfo(updated)
                _authMessage.value = "Signed in successfully as ${gUser.displayName}!"
            } else {
                _authMessage.value = "Sign in failed: ${result.exceptionOrNull()?.message}"
            }
            _authLoading.value = false
        }
    }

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
            // Save remaining Basic Info fields in Firestore using Firebase UID
            firestoreRepository.saveBasicInfo(updated)
        }
    }

    fun sendEmailJsOtp(
        email: String? = null,
        name: String? = null,
        state: String? = null,
        district: String? = null,
        serviceId: String? = null,
        templateId: String? = null,
        publicKey: String? = null
    ) {
        val targetEmail = if (!email.isNullOrBlank()) email.trim() else userProfile.value.emailOrPhone.trim()
        if (targetEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(targetEmail).matches()) {
            _otpState.value = _otpState.value.copy(
                isSending = false,
                error = "Please enter a valid email address."
            )
            return
        }

        viewModelScope.launch {
            _otpState.value = _otpState.value.copy(isSending = true, error = null)
            val current = userProfile.value
            val updatedProfile = current.copy(
                name = if (!name.isNullOrBlank()) name else current.name,
                emailOrPhone = targetEmail,
                state = if (!state.isNullOrBlank()) state else current.state,
                district = if (!district.isNullOrBlank()) district else current.district
            )
            userRepository.updateProfile(updatedProfile)

            val res = emailJsRepository.generateAndSendOtp(
                profile = updatedProfile,
                customServiceId = serviceId,
                customTemplateId = templateId,
                customPublicKey = publicKey
            )

            if (res.success) {
                _otpState.value = _otpState.value.copy(
                    isSending = false,
                    isSent = true,
                    sentCode = res.otpCode,
                    timestamp = res.timestampFormatted,
                    generatedAtMillis = System.currentTimeMillis(),
                    location = res.location,
                    preferences = res.preferences,
                    targetEmail = res.targetEmail,
                    targetName = res.targetName,
                    message = res.message,
                    isVerified = false,
                    error = null
                )
                startEmailJsTimer(30)
            } else {
                _otpState.value = _otpState.value.copy(
                    isSending = false,
                    isSent = false,
                    error = res.message.ifBlank { "Failed to send OTP via EmailJS. Please check configuration/network." }
                )
            }
        }
    }

    private fun startEmailJsTimer(seconds: Int = 30) {
        emailJsTimerJob?.cancel()
        emailJsTimerJob = viewModelScope.launch {
            for (i in seconds downTo 0) {
                _otpState.value = _otpState.value.copy(timerSeconds = i)
                kotlinx.coroutines.delay(1000L)
            }
        }
    }

    fun verifyEmailJsOtp(enteredCode: String): Boolean {
        val trimmedCode = enteredCode.trim()
        if (trimmedCode.length < 6) {
            _otpState.value = _otpState.value.copy(
                error = "Please enter full 6-digit OTP."
            )
            return false
        }

        val expected = _otpState.value.sentCode
        if (expected.isBlank()) {
            _otpState.value = _otpState.value.copy(
                error = "Please request an OTP first."
            )
            return false
        }

        val generatedAt = _otpState.value.generatedAtMillis
        val now = System.currentTimeMillis()

        if (generatedAt > 0L && (now - generatedAt) > 5 * 60 * 1000L) {
            _otpState.value = _otpState.value.copy(
                error = "OTP expired. Please request a new OTP."
            )
            return false
        }

        val isMatch = emailJsRepository.verifyOtp(trimmedCode, expected)
        if (isMatch) {
            _otpState.value = _otpState.value.copy(
                isVerified = true,
                error = null,
                message = "OTP verified successfully!"
            )
            viewModelScope.launch {
                val current = userProfile.value
                val verifiedEmail = _otpState.value.targetEmail.ifBlank { current.emailOrPhone }
                val updated = current.copy(
                    emailOrPhone = verifiedEmail,
                    isOtpVerified = true
                )
                userRepository.updateProfile(updated)
                firestoreRepository.saveBasicInfo(updated)
            }
            return true
        } else {
            _otpState.value = _otpState.value.copy(
                error = "Invalid OTP. Please try again."
            )
            return false
        }
    }

    fun sendPhoneSmsOtp(activity: android.app.Activity, phoneNumber: String) {
        val authMgr = phoneAuthManager
        val formattedPhone = if (phoneNumber.startsWith("+")) phoneNumber else "+91${phoneNumber.removePrefix("0")}"
        _phoneAuthState.value = _phoneAuthState.value.copy(
            isSending = true,
            error = null,
            phoneNumber = formattedPhone
        )

        authMgr.sendSmsOtp(
            phoneNumber = formattedPhone,
            activity = activity,
            callbacks = object : com.example.auth.PhoneAuthCallbacks {
                override fun onCodeSent(
                    verificationId: String,
                    token: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken
                ) {
                    _phoneAuthState.value = _phoneAuthState.value.copy(
                        isSending = false,
                        isCodeSent = true,
                        verificationId = verificationId,
                        resendToken = token,
                        error = null
                    )
                    startPhoneAuthTimer()
                }

                override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                    viewModelScope.launch {
                        _phoneAuthState.value = _phoneAuthState.value.copy(isSending = true)
                        val res = authMgr.signInWithCredential(credential)
                        if (res.isSuccess) {
                            onPhoneAuthSuccess(res.getOrThrow().phoneNumber)
                        } else {
                            _phoneAuthState.value = _phoneAuthState.value.copy(
                                isSending = false,
                                error = "Auto-verification failed: ${res.exceptionOrNull()?.message}"
                            )
                        }
                    }
                }

                override fun onVerificationFailed(exception: Exception) {
                    _phoneAuthState.value = _phoneAuthState.value.copy(
                        isSending = false,
                        error = exception.message ?: "SMS OTP delivery failed"
                    )
                }
            }
        )
    }

    fun resendPhoneSmsOtp(activity: android.app.Activity) {
        val authMgr = phoneAuthManager
        val token = _phoneAuthState.value.resendToken ?: return
        val phoneNumber = _phoneAuthState.value.phoneNumber
        _phoneAuthState.value = _phoneAuthState.value.copy(
            isSending = true,
            error = null
        )

        authMgr.resendSmsOtp(
            phoneNumber = phoneNumber,
            activity = activity,
            token = token,
            callbacks = object : com.example.auth.PhoneAuthCallbacks {
                override fun onCodeSent(
                    verificationId: String,
                    newToken: com.google.firebase.auth.PhoneAuthProvider.ForceResendingToken
                ) {
                    _phoneAuthState.value = _phoneAuthState.value.copy(
                        isSending = false,
                        isCodeSent = true,
                        verificationId = verificationId,
                        resendToken = newToken,
                        error = null
                    )
                    startPhoneAuthTimer()
                }

                override fun onVerificationCompleted(credential: com.google.firebase.auth.PhoneAuthCredential) {
                    viewModelScope.launch {
                        _phoneAuthState.value = _phoneAuthState.value.copy(isSending = true)
                        val res = authMgr.signInWithCredential(credential)
                        if (res.isSuccess) {
                            onPhoneAuthSuccess(res.getOrThrow().phoneNumber)
                        } else {
                            _phoneAuthState.value = _phoneAuthState.value.copy(
                                isSending = false,
                                error = "Auto-verification failed: ${res.exceptionOrNull()?.message}"
                            )
                        }
                    }
                }

                override fun onVerificationFailed(exception: Exception) {
                    _phoneAuthState.value = _phoneAuthState.value.copy(
                        isSending = false,
                        error = exception.message ?: "Resend OTP failed"
                    )
                }
            }
        )
    }

    fun verifyPhoneSmsOtp(otpCode: String) {
        val verificationId = _phoneAuthState.value.verificationId
        if (verificationId.isNullOrBlank()) {
            _phoneAuthState.value = _phoneAuthState.value.copy(error = "No verification ID found. Resend OTP.")
            return
        }
        viewModelScope.launch {
            _phoneAuthState.value = _phoneAuthState.value.copy(isSending = true, error = null)
            val res = phoneAuthManager.verifyOtpAndSignIn(verificationId, otpCode)
            if (res.isSuccess) {
                val phoneRes = res.getOrThrow()
                onPhoneAuthSuccess(if (phoneRes.phoneNumber.isNotBlank()) phoneRes.phoneNumber else _phoneAuthState.value.phoneNumber)
            } else {
                _phoneAuthState.value = _phoneAuthState.value.copy(
                    isSending = false,
                    error = "Invalid/Expired OTP code. Please try again."
                )
            }
        }
    }

    private fun onPhoneAuthSuccess(verifiedPhone: String) {
        _phoneAuthState.value = _phoneAuthState.value.copy(
            isSending = false,
            isVerified = true,
            error = null
        )
        viewModelScope.launch {
            val current = userProfile.value
            val updated = current.copy(
                emailOrPhone = verifiedPhone.ifBlank { current.emailOrPhone },
                isOtpVerified = true
            )
            userRepository.updateProfile(updated)
            firestoreRepository.saveBasicInfo(updated)
        }
    }

    private fun startPhoneAuthTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (i in 60 downTo 0) {
                _phoneAuthState.value = _phoneAuthState.value.copy(timerSeconds = i)
                kotlinx.coroutines.delay(1000L)
            }
        }
    }

    fun sendFast2SmsOtp(phoneNumber: String, apiKey: String? = null) {
        val cleanPhone = phoneNumber.replace(Regex("[^0-9]"), "").takeLast(10)
        if (cleanPhone.length < 10) {
            _phoneAuthState.value = _phoneAuthState.value.copy(
                isSending = false,
                error = "Please enter a valid 10-digit mobile number."
            )
            return
        }

        viewModelScope.launch {
            _phoneAuthState.value = _phoneAuthState.value.copy(
                isSending = true,
                error = null,
                message = null
            )

            val res = fast2SmsRepository.sendSmsOtp(
                phoneNumber = cleanPhone,
                customApiKey = apiKey
            )

            if (res.success) {
                _phoneAuthState.value = _phoneAuthState.value.copy(
                    isSending = false,
                    isCodeSent = true,
                    sentOtpCode = res.otpCode,
                    generatedAtMillis = res.generatedAtMillis,
                    phoneNumber = "+91 ${res.phoneNumber}",
                    message = res.message,
                    error = null
                )
                startFast2SmsTimer(30)
            } else {
                _phoneAuthState.value = _phoneAuthState.value.copy(
                    isSending = false,
                    error = res.message
                )
            }
        }
    }

    private fun startFast2SmsTimer(seconds: Int = 30) {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            for (i in seconds downTo 0) {
                _phoneAuthState.value = _phoneAuthState.value.copy(timerSeconds = i)
                kotlinx.coroutines.delay(1000L)
            }
        }
    }

    fun verifyFast2SmsOtp(enteredCode: String): Boolean {
        val expected = _phoneAuthState.value.sentOtpCode
        val generatedAt = _phoneAuthState.value.generatedAtMillis
        val result = fast2SmsRepository.verifySmsOtp(enteredCode, expected, generatedAt)

        if (result.success) {
            _phoneAuthState.value = _phoneAuthState.value.copy(
                isVerified = true,
                error = null,
                message = result.message
            )
            viewModelScope.launch {
                val current = userProfile.value
                val verifiedPhone = _phoneAuthState.value.phoneNumber.ifBlank { current.emailOrPhone }
                val updated = current.copy(
                    emailOrPhone = verifiedPhone,
                    isOtpVerified = true
                )
                userRepository.updateProfile(updated)
                firestoreRepository.saveBasicInfo(updated)
            }
            return true
        } else {
            _phoneAuthState.value = _phoneAuthState.value.copy(
                error = result.message
            )
            return false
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
            _translatedStrings.value = translationRepository.getCoreUiTranslations(langCode)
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

    fun fetchZenAlerts() {
        viewModelScope.launch {
            notificationRepository.fetchZenAlertNotifications()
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
