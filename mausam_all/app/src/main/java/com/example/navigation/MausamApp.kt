package com.example.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.model.PersonaType
import com.example.screens.roles.RoleDetailScreen
import com.example.components.MausamBottomBar
import com.example.components.MausamDrawerContent
import com.example.screens.alerts.AlertsScreen
import com.example.screens.alerts.NotificationsScreen
import com.example.screens.aqi.AqiScreen
import com.example.screens.chat.MausamAIChatScreen
import com.example.screens.crowdsource.CrowdSourceScreen
import com.example.screens.forecast.ForecastScreen
import com.example.screens.home.HomeScreen
import com.example.screens.locations.SavedLocationsScreen
import com.example.screens.map.RadarScreen
import com.example.screens.map.WeatherMapScreen
import com.example.screens.onboarding.ImportantDatesScreen
import com.example.screens.onboarding.LanguageSelectionScreen
import com.example.screens.onboarding.LocationPickerScreen
import com.example.screens.onboarding.PersonalizationScreen
import com.example.screens.profile.BasicInfoScreen
import com.example.screens.profile.ProfileScreen
import com.example.screens.settings.SettingsScreen
import com.example.screens.splash.SplashScreen
import com.example.screens.welcome.WelcomeScreen
import com.example.utils.LocationGeoItem
import com.example.viewmodel.CalendarViewModel
import com.example.viewmodel.CrowdSourceViewModel
import com.example.viewmodel.MausamAIViewModel
import com.example.viewmodel.MausamAppContainer
import com.example.viewmodel.NotificationViewModel
import com.example.viewmodel.OnboardingViewModel
import com.example.viewmodel.SavedLocationsViewModel
import com.example.viewmodel.UserProfileViewModel
import com.example.viewmodel.ViewModelFactory
import com.example.viewmodel.WeatherUiState
import com.example.viewmodel.WeatherViewModel
import kotlinx.coroutines.launch

@Composable
fun MausamApp(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val container = MausamAppContainer(context)
    val factory = ViewModelFactory(container)

    val weatherViewModel: WeatherViewModel = viewModel(factory = factory)
    val onboardingViewModel: OnboardingViewModel = viewModel(factory = factory)
    val userProfileViewModel: UserProfileViewModel = viewModel(factory = factory)
    val calendarViewModel: CalendarViewModel = viewModel(factory = factory)
    val savedLocationsViewModel: SavedLocationsViewModel = viewModel(factory = factory)
    val notificationViewModel: NotificationViewModel = viewModel(factory = factory)
    val crowdSourceViewModel: CrowdSourceViewModel = viewModel(factory = factory)
    val mausamAIViewModel: MausamAIViewModel = viewModel(factory = factory)

    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: MausamScreen.Splash.route

    val weatherUiState by weatherViewModel.weatherUiState.collectAsState()
    val isRefreshing by weatherViewModel.isRefreshing.collectAsState()
    val userProfile by userProfileViewModel.userProfile.collectAsState()
    val otpState by userProfileViewModel.otpState.collectAsState()
    val phoneAuthState by userProfileViewModel.phoneAuthState.collectAsState()
    val authLoading by userProfileViewModel.authLoading.collectAsState()
    val authMessage by userProfileViewModel.authMessage.collectAsState()
    val isOnboardingCompleted by onboardingViewModel.isOnboardingCompleted.collectAsState()
    val selectedPersonas by onboardingViewModel.selectedPersonas.collectAsState()
    val selectedLanguage by onboardingViewModel.selectedLanguageCode.collectAsState()
    val importantDates by calendarViewModel.importantDates.collectAsState()
    val savedLocations by savedLocationsViewModel.savedLocations.collectAsState()
    val notifications by notificationViewModel.notifications.collectAsState()
    val unreadCount by notificationViewModel.unreadCount.collectAsState()
    val crowdReports by crowdSourceViewModel.reports.collectAsState()
    val crowdReportSuccess by crowdSourceViewModel.submissionSuccess.collectAsState()

    val soilMoistureData by weatherViewModel.soilMoistureData.collectAsState()
    val marineSurfData by weatherViewModel.marineSurfData.collectAsState()
    val openUvData by weatherViewModel.openUvData.collectAsState()
    val trafficData by weatherViewModel.trafficData.collectAsState()
    val selectedMapLayer by weatherViewModel.selectedMapLayer.collectAsState()

    val currentCity = (weatherUiState as? WeatherUiState.Success)?.weather?.locationName ?: "Kolkata"
    val currentLat = (weatherUiState as? WeatherUiState.Success)?.weather?.latitude ?: 22.5726
    val currentLon = (weatherUiState as? WeatherUiState.Success)?.weather?.longitude ?: 88.3639

    val isTopLevelScreen = currentRoute == MausamScreen.Home.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = isTopLevelScreen,
        drawerContent = {
            MausamDrawerContent(
                currentRoute = currentRoute,
                currentLocationName = "$currentCity, India",
                unreadNotifications = unreadCount,
                onNavigateTo = { route ->
                    scope.launch {
                        drawerState.close()
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(MausamScreen.Home.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                }
            )
        }
    ) {
        Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
            NavHost(
                navController = navController,
                startDestination = MausamScreen.Splash.route,
                enterTransition = { fadeIn(animationSpec = tween(300)) },
                exitTransition = { fadeOut(animationSpec = tween(300)) }
            ) {
                // Splash
                composable(MausamScreen.Splash.route) {
                    SplashScreen(
                        isOnboardingCompleted = isOnboardingCompleted,
                        onNavigateNext = { completed ->
                            if (completed) {
                                navController.navigate(MausamScreen.Home.route) {
                                    popUpTo(MausamScreen.Splash.route) { inclusive = true }
                                }
                            } else {
                                navController.navigate(MausamScreen.Welcome.route) {
                                    popUpTo(MausamScreen.Splash.route) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                // Welcome
                composable(MausamScreen.Welcome.route) {
                    WelcomeScreen(
                        onGetStarted = { navController.navigate(MausamScreen.Personalization.route) },
                        onSkip = {
                            onboardingViewModel.completeOnboarding()
                            navController.navigate(MausamScreen.Home.route) {
                                popUpTo(MausamScreen.Welcome.route) { inclusive = true }
                            }
                        }
                    )
                }

                // Personalization / Persona Selection ("Weather for Your World")
                composable(MausamScreen.Personalization.route) {
                    PersonalizationScreen(
                        selectedPersonas = selectedPersonas,
                        onSelectRole = { persona ->
                            onboardingViewModel.selectSinglePersona(persona)
                            navController.navigate(MausamScreen.RoleDetail.createRoute(persona))
                        },
                        onContinue = {
                            val active = selectedPersonas.firstOrNull() ?: PersonaType.HEALTH
                            onboardingViewModel.selectSinglePersona(active)
                            navController.navigate(MausamScreen.RoleDetail.createRoute(active))
                        },
                        onBackClick = if (isOnboardingCompleted) {
                            { navController.popBackStack() }
                        } else null
                    )
                }

                // Important Dates
                composable(MausamScreen.ImportantDates.route) {
                    ImportantDatesScreen(
                        importantDates = importantDates,
                        onAddDate = { title, millis, cat, notes, loc ->
                            calendarViewModel.addDate(title, millis, cat, notes, loc)
                        },
                        onDeleteDate = { calendarViewModel.deleteDate(it) },
                        onContinue = {
                            if (isOnboardingCompleted) {
                                navController.popBackStack()
                            } else {
                                navController.navigate(MausamScreen.Language.route)
                            }
                        },
                        isOnboarding = !isOnboardingCompleted,
                        onBackClick = if (isOnboardingCompleted) {
                            { navController.popBackStack() }
                        } else null
                    )
                }

                // Language Selection
                composable(MausamScreen.Language.route) {
                    val translatedStrings by onboardingViewModel.translatedStrings.collectAsState()
                    LanguageSelectionScreen(
                        selectedLanguageCode = selectedLanguage,
                        translatedStrings = translatedStrings,
                        onSelectLanguage = {
                            onboardingViewModel.selectLanguage(it)
                            userProfileViewModel.updateLanguage(it)
                        },
                        onContinue = {
                            if (isOnboardingCompleted) {
                                navController.popBackStack()
                            } else {
                                navController.navigate(MausamScreen.LocationPicker.route)
                            }
                        },
                        isOnboarding = !isOnboardingCompleted,
                        onBackClick = if (isOnboardingCompleted) {
                            { navController.popBackStack() }
                        } else null
                    )
                }

                // Location Picker
                composable(MausamScreen.LocationPicker.route) {
                    LocationPickerScreen(
                        onLocationSelected = { city, state, lat, lon ->
                            if (!isOnboardingCompleted) {
                                onboardingViewModel.completeOnboarding(city, state, lat, lon)
                                navController.navigate(MausamScreen.Home.route) {
                                    popUpTo(MausamScreen.Welcome.route) { inclusive = true }
                                }
                            } else {
                                weatherViewModel.selectLocation(city, state, lat, lon)
                                navController.popBackStack()
                            }
                        },
                        onBackClick = if (isOnboardingCompleted) {
                            { navController.popBackStack() }
                        } else null
                    )
                }

                // Home
                composable(MausamScreen.Home.route) {
                    HomeScreen(
                        weatherUiState = weatherUiState,
                        unreadNotifications = unreadCount,
                        isRefreshing = isRefreshing,
                        onRefresh = { weatherViewModel.refreshWeather() },
                        onOpenMenu = { scope.launch { drawerState.open() } },
                        onOpenLocationPicker = { navController.navigate(MausamScreen.LocationPicker.route) },
                        onOpenSearch = { navController.navigate(MausamScreen.SavedLocations.route) },
                        onOpenNotifications = { navController.navigate(MausamScreen.Notifications.route) },
                        onOpenForecast = { navController.navigate(MausamScreen.Forecast.route) },
                        onOpenAqi = { navController.navigate(MausamScreen.Aqi.route) },
                        onOpenAlerts = { navController.navigate(MausamScreen.Alerts.route) },
                        onOpenChat = { navController.navigate(MausamScreen.Chat.route) },
                        onQuickPromptClick = { prompt ->
                            mausamAIViewModel.sendMessage(prompt)
                        },
                        userProfile = userProfile
                    )
                }

                // Forecast
                composable(MausamScreen.Forecast.route) {
                    val wData = (weatherUiState as? WeatherUiState.Success)?.weather
                    val hourly = (weatherUiState as? WeatherUiState.Success)?.hourlyForecast ?: emptyList()
                    val daily = (weatherUiState as? WeatherUiState.Success)?.dailyForecast ?: emptyList()
                    ForecastScreen(
                        weather = wData,
                        hourlyForecast = hourly,
                        dailyForecast = daily,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Weather Map
                composable(MausamScreen.WeatherMap.route) {
                    WeatherMapScreen(
                        currentCity = currentCity,
                        latitude = currentLat,
                        longitude = currentLon,
                        initialLayer = selectedMapLayer,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Radar
                composable(MausamScreen.Radar.route) {
                    RadarScreen(
                        currentCity = currentCity,
                        latitude = currentLat,
                        longitude = currentLon,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Alerts
                composable(MausamScreen.Alerts.route) {
                    val alerts = (weatherUiState as? WeatherUiState.Success)?.activeAlerts ?: emptyList()
                    AlertsScreen(
                        alerts = alerts,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Notifications
                composable(MausamScreen.Notifications.route) {
                    NotificationsScreen(
                        notifications = notifications,
                        onMarkAsRead = { notificationViewModel.markAsRead(it) },
                        onMarkAllAsRead = { notificationViewModel.markAllAsRead() },
                        onDeleteNotification = { notificationViewModel.deleteNotification(it) },
                        onClearAll = { notificationViewModel.clearAll() },
                        onBackClick = { navController.popBackStack() },
                        onRefreshZenAlerts = { notificationViewModel.fetchZenAlerts() }
                    )
                }

                // Basic Info
                composable(MausamScreen.BasicInfo.route) {
                    BasicInfoScreen(
                        profile = userProfile,
                        onSaveProfile = { name, email, occ, gen, st, dist ->
                            userProfileViewModel.updateBasicInfo(name, email, occ, gen, st, dist)
                        },
                        onBackClick = { navController.popBackStack() },
                        onGoogleSignIn = { userProfileViewModel.signInWithGoogle() },
                        otpState = otpState,
                        onSendOtp = { email, name, st, dist, sId, tId, pKey -> userProfileViewModel.sendEmailJsOtp(email, name, st, dist, sId, tId, pKey) },
                        onVerifyOtp = { userProfileViewModel.verifyEmailJsOtp(it) },
                        authLoading = authLoading,
                        authMessage = authMessage,
                        phoneAuthState = phoneAuthState,
                        onSendPhoneSmsOtp = { act, phone -> userProfileViewModel.sendPhoneSmsOtp(act, phone) },
                        onResendPhoneSmsOtp = { act -> userProfileViewModel.resendPhoneSmsOtp(act) },
                        onVerifyPhoneSmsOtp = { code -> userProfileViewModel.verifyPhoneSmsOtp(code) },
                        onSendFast2SmsOtp = { phone, key -> userProfileViewModel.sendFast2SmsOtp(phone, key) },
                        onVerifyFast2SmsOtp = { code -> userProfileViewModel.verifyFast2SmsOtp(code) }
                    )
                }

                // Profile & Overview
                composable(MausamScreen.Profile.route) {
                    ProfileScreen(
                        profile = userProfile,
                        onNavigateToBasicInfo = { navController.navigate(MausamScreen.BasicInfo.route) },
                        onNavigateToInterests = { navController.navigate(MausamScreen.Personalization.route) },
                        onNavigateToSavedLocations = { navController.navigate(MausamScreen.SavedLocations.route) },
                        onNavigateToImportantDates = { navController.navigate(MausamScreen.ImportantDates.route) },
                        onNavigateToLanguage = { navController.navigate(MausamScreen.Language.route) },
                        onNavigateToSettings = { navController.navigate(MausamScreen.Settings.route) },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Saved Locations
                composable(MausamScreen.SavedLocations.route) {
                    SavedLocationsScreen(
                        savedLocations = savedLocations,
                        onSelectLocation = { loc ->
                            weatherViewModel.selectLocation(loc.name, loc.state, loc.latitude, loc.longitude)
                            navController.popBackStack()
                        },
                        onSetDefaultLocation = { savedLocationsViewModel.setDefaultLocation(it) },
                        onDeleteLocation = { savedLocationsViewModel.deleteLocation(it) },
                        onAddLocation = { savedLocationsViewModel.addLocation(it) },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Crowd Source
                composable(MausamScreen.CrowdSource.route) {
                    CrowdSourceScreen(
                        currentLocation = currentCity,
                        recentReports = crowdReports,
                        isSuccess = crowdReportSuccess,
                        onSubmitReport = { cond, loc, notes, inten ->
                            crowdSourceViewModel.submitReport(cond, loc, notes, inten)
                        },
                        onResetStatus = { crowdSourceViewModel.resetSubmissionStatus() },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Air Quality
                composable(MausamScreen.Aqi.route) {
                    val wData = (weatherUiState as? WeatherUiState.Success)?.weather
                    AqiScreen(
                        weather = wData,
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // Settings
                composable(MausamScreen.Settings.route) {
                    SettingsScreen(
                        profile = userProfile,
                        onToggleDarkMode = { userProfileViewModel.toggleDarkMode(it) },
                        onBackClick = { navController.popBackStack() }
                    )
                }

                // MAUSAM AI Chatbot
                composable(MausamScreen.Chat.route) {
                    MausamAIChatScreen(
                        viewModel = mausamAIViewModel,
                        onNavigateBack = { navController.popBackStack() },
                        onNavigateToRoute = { targetRoute ->
                            navController.navigate(targetRoute)
                        }
                    )
                }

                // Dedicated Role Screen (AgriWeather, BeachSurfer, HealthAirQuality, etc.)
                composable(
                    route = MausamScreen.RoleDetail.route,
                    arguments = listOf(navArgument("personaName") { type = NavType.StringType })
                ) { backStackEntry ->
                    val personaName = backStackEntry.arguments?.getString("personaName") ?: PersonaType.HEALTH.name
                    val persona = PersonaType.fromName(personaName) ?: PersonaType.HEALTH
                    RoleDetailScreen(
                        persona = persona,
                        weatherUiState = weatherUiState,
                        soilMoistureData = soilMoistureData,
                        marineSurfData = marineSurfData,
                        openUvData = openUvData,
                        trafficData = trafficData,
                        onBackToRoles = {
                            navController.popBackStack()
                        },
                        onSwitchRole = { newPersona ->
                            onboardingViewModel.selectSinglePersona(newPersona)
                            navController.navigate(MausamScreen.RoleDetail.createRoute(newPersona)) {
                                popUpTo(MausamScreen.RoleDetail.route) { inclusive = true }
                            }
                        },
                        onNavigateToHome = {
                            if (!isOnboardingCompleted) {
                                onboardingViewModel.completeOnboarding()
                            }
                            navController.navigate(MausamScreen.Home.route) {
                                popUpTo(MausamScreen.Home.route) { inclusive = true }
                            }
                        },
                        onOpenGisMap = { layerType ->
                            weatherViewModel.setSelectedMapLayer(layerType)
                            navController.navigate(MausamScreen.WeatherMap.route)
                        },
                        onOpenSearchLocation = {
                            navController.navigate(MausamScreen.LocationPicker.route)
                        }
                    )
                }
            }

            // Bottom Navigation Bar for primary top-level tabs
            val showBottomNav = currentRoute in listOf(
                MausamScreen.Home.route,
                MausamScreen.Forecast.route,
                MausamScreen.WeatherMap.route,
                MausamScreen.Alerts.route,
                MausamScreen.Profile.route
            )

            if (showBottomNav) {
                MausamBottomBar(
                    currentRoute = currentRoute,
                    onNavigateTo = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(MausamScreen.Home.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter)
                )
            }
        }
    }
}
