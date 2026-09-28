package com.example.navigation

sealed class MausamScreen(val route: String) {
    object Splash : MausamScreen("splash")
    object Welcome : MausamScreen("welcome")
    object Personalization : MausamScreen("personalization")
    object ImportantDates : MausamScreen("important_dates")
    object Language : MausamScreen("language")
    object LocationPicker : MausamScreen("location_picker")
    object Home : MausamScreen("home")
    object Forecast : MausamScreen("forecast")
    object WeatherMap : MausamScreen("weather_map")
    object Radar : MausamScreen("radar")
    object Alerts : MausamScreen("alerts")
    object Notifications : MausamScreen("notifications")
    object BasicInfo : MausamScreen("basic_info")
    object Profile : MausamScreen("profile")
    object SavedLocations : MausamScreen("saved_locations")
    object CrowdSource : MausamScreen("crowd_source")
    object Aqi : MausamScreen("aqi")
    object Settings : MausamScreen("settings")
    object Chat : MausamScreen("chat")
    object RoleDetail : MausamScreen("role/{personaName}") {
        fun createRoute(persona: com.example.model.PersonaType): String = "role/${persona.name}"
    }
}
