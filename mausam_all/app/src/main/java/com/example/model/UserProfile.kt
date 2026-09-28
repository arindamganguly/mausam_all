package com.example.model

data class UserProfile(
    val name: String = "Arindam Ganguly",
    val emailOrPhone: String = "arindamgangulyeducation@gmail.com",
    val occupation: String = "Student",
    val gender: String = "Male",
    val state: String = "West Bengal",
    val district: String = "Kolkata",
    val selectedPersonas: Set<PersonaType> = setOf(PersonaType.TRAVELER, PersonaType.FITNESS),
    val appLanguage: String = "English",
    val isDarkMode: Boolean = false,
    val tempUnit: String = "°C",
    val windUnit: String = "km/h",
    val photoUrl: String = "",
    val firebaseUid: String = "",
    val isGoogleSignedIn: Boolean = false,
    val isOtpVerified: Boolean = false
)

val OCCUPATIONS_LIST = listOf(
    "Student",
    "Teacher",
    "Government Employee",
    "Private Employee",
    "Business Owner",
    "Farmer",
    "Healthcare Worker",
    "Engineer",
    "Homemaker",
    "Retired",
    "Other"
)

val GENDERS_LIST = listOf(
    "Male",
    "Female",
    "Other",
    "Prefer not to say"
)
