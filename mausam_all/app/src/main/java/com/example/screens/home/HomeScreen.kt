package com.example.screens.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.CrossCheckNotificationPopupDialog
import com.example.components.CrossCheckNotificationPopUpBanner
import com.example.components.MausamHomeTopBar
import com.example.components.OfflineStatusBanner
import com.example.components.SunPathCard
import com.example.components.TodayTemperatureCurveCard
import com.example.components.ai.MausamAIFloatingButton
import com.example.components.ai.MausamAIHomeCard
import com.example.components.animated_weather.WeatherVisualEnvironment
import androidx.compose.foundation.Image
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.components.animated_weather.AnimatedWeatherBackground
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.PersonaType
import com.example.model.UserProfile
import com.example.model.WeatherAlert
import com.example.model.WeatherData
import com.example.model.WeatherVisualState
import com.example.ui.theme.DeepBlue
import com.example.ui.theme.SemanticGreen
import com.example.ui.theme.SemanticOrange
import com.example.ui.theme.SemanticRed
import com.example.ui.theme.SemanticYellow
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.viewmodel.WeatherUiState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    weatherUiState: WeatherUiState,
    unreadNotifications: Int,
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenForecast: () -> Unit,
    onOpenAqi: () -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenChat: () -> Unit = {},
    onQuickPromptClick: (String) -> Unit = {},
    userProfile: UserProfile = UserProfile(),
    modifier: Modifier = Modifier
) {
    val pullRefreshState = rememberPullToRefreshState()
    val todayDateFormatted = remember {
        SimpleDateFormat("EEEE, d MMMM", Locale.ENGLISH).format(Date())
    }

    var showCrossCheckDialog by remember { mutableStateOf(false) }
    var selectedCrossCheckAlert by remember { mutableStateOf<WeatherAlert?>(null) }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = pullRefreshState,
        modifier = modifier.fillMaxSize()
    ) {
        when (weatherUiState) {
            is WeatherUiState.Loading -> {
                WeatherSkeletonLoadingView(modifier = Modifier.fillMaxSize())
            }

            is WeatherUiState.Success -> {
                val weather = weatherUiState.weather
                val isDay = weather.isDay

                Box(modifier = Modifier.fillMaxSize()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        // 1. TOP BAR
                        item {
                            MausamHomeTopBar(
                                locationName = weather.locationName,
                                stateName = weather.state,
                                currentDateFormatted = todayDateFormatted,
                                lastUpdatedText = weatherUiState.lastUpdatedString,
                                unreadNotifications = unreadNotifications,
                                onMenuClick = onOpenMenu,
                                onLocationClick = onOpenLocationPicker,
                                onSearchClick = onOpenSearch,
                                onNotificationClick = onOpenNotifications
                            )
                        }

                        // Offline Banner if applicable
                        if (weatherUiState.isOffline) {
                            item {
                                OfflineStatusBanner(
                                    lastUpdatedText = "Last updated ${weatherUiState.lastUpdatedString}",
                                    onRetryClick = onRefresh
                                )
                            }
                        }

                        // 2. SCENIC WEATHER HERO CARD (Screen 1 Master Visual Design)
                        item {
                            ScenicWeatherHeroCard(
                                weather = weather,
                                onAdvisoryClick = onOpenForecast
                            )
                        }

                        // 3. SEVERE ALERT HERO BANNER (if any active alerts)
                        if (weatherUiState.activeAlerts.isNotEmpty()) {
                            item {
                                WeatherAlertHeroBanner(
                                    alert = weatherUiState.activeAlerts.first(),
                                    onClick = {
                                        selectedCrossCheckAlert = weatherUiState.activeAlerts.first()
                                        showCrossCheckDialog = true
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }

                        // 4. TODAY FOR YOU METRICS (Screen 1 3-Tile Row: UV Index, Air Quality, Rain Chance)
                        item {
                            Spacer(modifier = Modifier.height(14.dp))
                            TodayForYouMetricsSection(
                                weather = weather,
                                onSeeAllClick = onOpenForecast,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // 5. INTELLIGENT RECOMMENDATION INSIGHT
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            TodayForYouInsightCard(
                                weather = weather,
                                selectedPersonas = userProfile.selectedPersonas,
                                onExploreClick = onOpenChat,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // 6. DYNAMIC PERSONALIZED INTEREST MODULES
                        // Prioritized according to user's selected interests
                        val activePersonas = if (userProfile.selectedPersonas.isNotEmpty()) {
                            userProfile.selectedPersonas.toList()
                        } else {
                            listOf(PersonaType.TRAVELER, PersonaType.FITNESS)
                        }

                        activePersonas.forEach { persona ->
                            item(key = "persona_${persona.name}") {
                                Spacer(modifier = Modifier.height(14.dp))
                                when (persona) {
                                    PersonaType.TRAVELER -> {
                                        TravelerModuleCard(
                                            destinationName = "London",
                                            destinationTemp = 17,
                                            destinationCondition = "Rain expected",
                                            rainProbability = 75,
                                            windSpeed = 18,
                                            onViewDestination = onOpenSearch,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                    PersonaType.FITNESS -> {
                                        FitnessModuleCard(
                                            weather = weather,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                    PersonaType.HEALTH -> {
                                        HealthModuleCard(
                                            weather = weather,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                    PersonaType.FAMILY -> {
                                        FamilyModuleCard(
                                            weather = weather,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                    PersonaType.AGRICULTURE -> {
                                        AgricultureModuleCard(
                                            weather = weather,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                    PersonaType.COMMUTER -> {
                                        CommuterModuleCard(
                                            weather = weather,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                    PersonaType.BEACH -> {
                                        BeachModuleCard(
                                            weather = weather,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                    PersonaType.EVENTS -> {
                                        EventsModuleCard(
                                            weather = weather,
                                            modifier = Modifier.padding(horizontal = 16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        // 6. 24-HOUR HOURLY FORECAST
                        item {
                            SectionHeader(
                                title = "Hourly Forecast",
                                subtitle = "24-hour temperature and precipitation",
                                actionLabel = "Full View",
                                onActionClick = onOpenForecast,
                                modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 22.dp, bottom = 10.dp)
                            )
                        }

                        item {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                items(weatherUiState.hourlyForecast) { item ->
                                    HourlyForecastItemCard(item = item)
                                }
                            }
                        }

                        // 6.5. TODAY'S TEMPERATURE CURVE
                        if (weatherUiState.hourlyForecast.isNotEmpty()) {
                            item {
                                Spacer(modifier = Modifier.height(14.dp))
                                TodayTemperatureCurveCard(
                                    hourly = weatherUiState.hourlyForecast,
                                    currentTemp = weather.currentTemp,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }

                        // 7. 7-DAY FORECAST
                        item {
                            SectionHeader(
                                title = "7-Day Forecast",
                                subtitle = "Weekly outlook for ${weather.locationName}",
                                actionLabel = "Details",
                                onActionClick = onOpenForecast,
                                modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 22.dp, bottom = 10.dp)
                            )
                        }

                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    weatherUiState.dailyForecast.forEachIndexed { index, day ->
                                        DailyForecastRow(day = day)
                                        if (index < weatherUiState.dailyForecast.size - 1) {
                                            Spacer(modifier = Modifier.height(14.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // 8. SUNRISE & SUNSET
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            SunPathCard(
                                sunrise = weather.sunrise,
                                sunset = weather.sunset,
                                dayLength = weather.dayLength,
                                sunProgress = weather.sunProgressPercent,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // 9. AIR QUALITY CARD
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            AqiPreviewCard(
                                weather = weather,
                                onClick = onOpenAqi,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // 10. ADDITIONAL WEATHER DETAILS GRID
                        item {
                            SectionHeader(
                                title = "Weather Details",
                                subtitle = "Atmospheric conditions",
                                modifier = Modifier.padding(start = 20.dp, top = 22.dp, bottom = 10.dp)
                            )
                        }

                        item {
                            WeatherDetailsGrid(weather = weather, modifier = Modifier.padding(horizontal = 16.dp))
                        }

                        // 11. MAUSAM AI ASSISTANT CARD
                        item {
                            Spacer(modifier = Modifier.height(18.dp))
                            MausamAIHomeCard(
                                onOpenChat = onOpenChat,
                                onQuickPromptClick = { prompt ->
                                    onQuickPromptClick(prompt)
                                    onOpenChat()
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Floating MAUSAM AI Action Button
                    MausamAIFloatingButton(
                        onClick = onOpenChat,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 18.dp, bottom = 84.dp)
                    )

                    // Cross-Check Notification Alert Pop-Up Dialog
                    if (showCrossCheckDialog && selectedCrossCheckAlert != null) {
                        CrossCheckNotificationPopupDialog(
                            alert = selectedCrossCheckAlert!!,
                            onDismiss = { showCrossCheckDialog = false },
                            onAcknowledge = { showCrossCheckDialog = false },
                            onReportGroundTruth = {
                                showCrossCheckDialog = false
                                onOpenAlerts()
                            }
                        )
                    }
                }
            }

            is WeatherUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(28.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SemanticRed.copy(alpha = 0.12f),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Warning,
                                    contentDescription = "Error",
                                    tint = SemanticRed,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Weather data couldn't be updated.",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Check your internet connection or use cached data.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = onRefresh,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Text("Retry", color = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ============================================================
// SCENIC WEATHER HERO CARD (Screen 1 Master Visual Design)
// ============================================================
@Composable
fun ScenicWeatherHeroCard(
    weather: WeatherData,
    onAdvisoryClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val drawableRes = when (weather.visualState) {
        WeatherVisualState.CLEAR -> if (weather.isDay) R.drawable.weather_clear_sky else R.drawable.weather_sunset
        WeatherVisualState.CLOUDY -> R.drawable.weather_cloudy
        WeatherVisualState.RAIN -> R.drawable.weather_rain
        WeatherVisualState.THUNDERSTORM -> R.drawable.weather_thunderstorm
        WeatherVisualState.FOG, WeatherVisualState.SNOW -> R.drawable.weather_fog
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp),
            shape = RoundedCornerShape(28.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // 1. Photographic Landscape Background
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = weather.condition,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // 2. Subtle Atmospheric Canvas Animation
                AnimatedWeatherBackground(
                    visualState = weather.visualState,
                    isDay = weather.isDay,
                    modifier = Modifier.fillMaxSize()
                )

                // 3. Subtle Gradient scrim to ensure text legibility
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.25f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.45f)
                                )
                            )
                        )
                )

                // 4. Glowing Sun (Top-Right)
                if (weather.isDay && (weather.visualState == WeatherVisualState.CLEAR || weather.visualState == WeatherVisualState.CLOUDY)) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 26.dp, end = 28.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0x55FDE047),
                            modifier = Modifier.size(54.dp)
                        ) {}
                        Icon(
                            imageVector = Icons.Default.WbSunny,
                            contentDescription = "Sun",
                            tint = Color(0xFFFDE047),
                            modifier = Modifier
                                .size(42.dp)
                                .align(Alignment.Center)
                        )
                    }
                }

                // 5. Hero Temperature & Condition Info (Top-Left)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 22.dp, top = 22.dp)
                ) {
                    Text(
                        text = "${weather.currentTemp}°C",
                        style = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 46.sp,
                            letterSpacing = (-1).sp
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = weather.condition,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Feels like ${weather.feelsLike}°C",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${weather.tempMin}° / ${weather.tempMax}°",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }

                // 6. Floating Pill Advisory Card (Bottom)
                OutdoorActivityAdvisoryPill(
                    weather = weather,
                    onClick = onAdvisoryClick,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3 Carousel Indicator Dots • ◦ ◦
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant, CircleShape)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant, CircleShape)
            )
        }
    }
}

@Composable
fun OutdoorActivityAdvisoryPill(
    weather: WeatherData,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isGood = weather.rainProbability < 40 && weather.aqi <= 100 && weather.currentTemp in 18..35
    val title = if (isGood) "Good day for outdoor activities" else if (weather.rainProbability >= 60) "High rain probability today" else "Challenging outdoor weather"
    val subtitle = if (isGood) "Clear skies and low chance of rain." else if (weather.rainProbability >= 60) "Keep an umbrella handy and plan errands early." else "Check local advisory before outdoor exertion."

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isGood) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isGood) Icons.Default.HealthAndSafety else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (isGood) Color(0xFF16A34A) else Color(0xFFD97706),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

// ============================================================
// HOURLY FORECAST CARD
// ============================================================
@Composable
fun HourlyForecastItemCard(
    item: HourlyForecast,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(74.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = item.timeFormatted,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Icon(
                imageVector = when (item.visualState) {
                    WeatherVisualState.CLEAR -> Icons.Default.WbSunny
                    WeatherVisualState.CLOUDY -> Icons.Default.Thermostat
                    WeatherVisualState.RAIN, WeatherVisualState.THUNDERSTORM -> Icons.Default.WaterDrop
                    else -> Icons.Default.Air
                },
                contentDescription = item.condition,
                tint = if (item.visualState == WeatherVisualState.CLEAR) Color(0xFFF59E0B) else SkyPrimary,
                modifier = Modifier.size(24.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "${item.temp}°",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (item.rainProbability > 15) {
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WaterDrop,
                        contentDescription = "Rain chance",
                        tint = SkyPrimary,
                        modifier = Modifier.size(10.dp)
                    )
                    Text(
                        text = "${item.rainProbability}%",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                        color = SkyPrimary
                    )
                }
            }
        }
    }
}

// ============================================================
// 7-DAY FORECAST ROW
// ============================================================
@Composable
fun DailyForecastRow(
    day: DailyForecast,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = day.dayName,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(64.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(90.dp)
        ) {
            Icon(
                imageVector = when (day.visualState) {
                    WeatherVisualState.CLEAR -> Icons.Default.WbSunny
                    WeatherVisualState.CLOUDY -> Icons.Default.Thermostat
                    WeatherVisualState.RAIN, WeatherVisualState.THUNDERSTORM -> Icons.Default.WaterDrop
                    else -> Icons.Default.Air
                },
                contentDescription = day.condition,
                tint = if (day.visualState == WeatherVisualState.CLEAR) Color(0xFFF59E0B) else SkyPrimary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            if (day.rainProbability > 15) {
                Text(
                    text = "${day.rainProbability}%",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = SkyPrimary
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = "${day.tempMin}°",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(12.dp))
            // Visual range bar
            Box(
                modifier = Modifier
                    .width(76.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(SkyPrimary.copy(alpha = 0.35f), Color(0xFFF59E0B))
                        )
                    )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "${day.tempMax}°",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// ============================================================
// AQI PREVIEW CARD
// ============================================================
@Composable
fun AqiPreviewCard(
    weather: WeatherData,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val aqiColor = when {
        weather.aqi <= 50 -> SemanticGreen
        weather.aqi <= 100 -> SemanticYellow
        weather.aqi <= 150 -> SemanticOrange
        else -> SemanticRed
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = aqiColor.copy(alpha = 0.15f),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Air,
                            contentDescription = "AQI",
                            tint = aqiColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "AQI ${weather.aqi}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = aqiColor.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = weather.aqiCategory.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = aqiColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "PM2.5: ${weather.pm25} µg/m³ • PM10: ${weather.pm10} µg/m³",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "View AQI Details",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ============================================================
// WEATHER DETAILS GRID
// ============================================================
@Composable
fun WeatherDetailsGrid(
    weather: WeatherData,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailGridItem(
                title = "Humidity",
                value = "${weather.humidity}%",
                subtitle = "Dew point ${weather.dewPoint}°",
                icon = Icons.Default.Opacity,
                modifier = Modifier.weight(1f)
            )
            DetailGridItem(
                title = "Wind",
                value = "${weather.windSpeedKmH} km/h",
                subtitle = "Direction ${weather.windDirection}",
                icon = Icons.Default.Speed,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailGridItem(
                title = "UV Index",
                value = "${weather.uvIndex}",
                subtitle = if (weather.uvIndex >= 6) "High risk" else "Moderate",
                icon = Icons.Default.WbSunny,
                modifier = Modifier.weight(1f)
            )
            DetailGridItem(
                title = "Visibility",
                value = "${weather.visibilityKm} km",
                subtitle = if (weather.visibilityKm < 2) "Hazy / Fog" else "Clear horizon",
                icon = Icons.Default.Visibility,
                modifier = Modifier.weight(1f)
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DetailGridItem(
                title = "Pressure",
                value = "${weather.pressureHpa} hPa",
                subtitle = "Barometric",
                icon = Icons.Default.Compress,
                modifier = Modifier.weight(1f)
            )
            DetailGridItem(
                title = "Rainfall",
                value = "${weather.rainfallMm} mm",
                subtitle = "Expected today",
                icon = Icons.Default.WaterDrop,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun DetailGridItem(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.1.sp
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// ============================================================
// WEATHER ALERT HERO BANNER
// ============================================================
@Composable
fun WeatherAlertHeroBanner(
    alert: WeatherAlert,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFFFEF2F2),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = SemanticRed.copy(alpha = 0.15f),
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Alert",
                        tint = SemanticRed,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color(0xFF991B1B)
                )
                Text(
                    text = alert.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFB91C1C),
                    maxLines = 2
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "View Alert",
                tint = Color(0xFF991B1B),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// ============================================================
// SECTION HEADER COMPONENT
// ============================================================
@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp
                ),
                color = MaterialTheme.colorScheme.primary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable { onActionClick() }
            )
        }
    }
}

// ============================================================
// ELEGANT SKELETON LOADING VIEW
// ============================================================
@Composable
fun WeatherSkeletonLoadingView(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "skeleton")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeleton_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(48.dp))
        // Hero skeleton
        Box(
            modifier = Modifier
                .width(160.dp)
                .height(24.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
        )
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .width(120.dp)
                .height(16.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
        )
        Spacer(modifier = Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .width(100.dp)
                .height(84.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
        )
        Spacer(modifier = Modifier.height(36.dp))
        // Card skeleton
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
        )
        Spacer(modifier = Modifier.height(18.dp))
        // Hourly row skeleton
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(4) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(96.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = alpha))
                )
            }
        }
    }
}
