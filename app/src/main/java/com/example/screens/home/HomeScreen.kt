package com.example.screens.home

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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.MausamHomeTopBar
import com.example.components.OfflineStatusBanner
import com.example.components.SunPathCard
import com.example.components.TodayTemperatureCurveCard
import com.example.components.ai.MausamAIFloatingButton
import com.example.components.ai.MausamAIHomeCard
import com.example.components.animated_weather.AnimatedWeatherBackground
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.PersonalizedRecommendation
import com.example.model.WeatherAlert
import com.example.model.WeatherData
import com.example.model.WeatherVisualState
import com.example.screens.onboarding.getPersonaIcon
import com.example.ui.theme.SemanticGreen
import com.example.ui.theme.SemanticOrange
import com.example.ui.theme.SemanticRed
import com.example.ui.theme.SemanticYellow
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyTertiary
import com.example.viewmodel.WeatherUiState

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
    modifier: Modifier = Modifier
) {
    val pullRefreshState = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = pullRefreshState,
        modifier = modifier.fillMaxSize()
    ) {
        when (weatherUiState) {
            is WeatherUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = SkyPrimary)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Updating Mausam forecast...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            is WeatherUiState.Success -> {
                val weather = weatherUiState.weather
                val isDay = weather.isDay

                Box(modifier = Modifier.fillMaxSize()) {
                    // Ambient radial glow from #4A4458 at top-center to transparent
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(420.dp)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.15f),
                                        Color.Transparent
                                    ),
                                    center = androidx.compose.ui.geometry.Offset(x = 500f, y = 350f),
                                    radius = 700f
                                )
                            )
                    )

                    // Dynamic live animated weather canvas behind the hero
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp)
                    ) {
                        AnimatedWeatherBackground(
                            visualState = weather.visualState,
                            isDay = isDay
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        // 1. Top Bar
                        item {
                            MausamHomeTopBar(
                                locationName = weather.locationName,
                                stateName = weather.state,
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

                        // 2. Weather Hero Section
                        item {
                            WeatherHeroSection(
                                weather = weather,
                                lastUpdatedText = weatherUiState.lastUpdatedString
                            )
                        }

                        // 3. Severe Alert Banner (if any)
                        if (weatherUiState.activeAlerts.isNotEmpty()) {
                            item {
                                WeatherAlertHeroBanner(
                                    alert = weatherUiState.activeAlerts.first(),
                                    onClick = onOpenAlerts,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }
                        }

                        // 3.5. MAUSAM AI Intelligent Assistant Card
                        item {
                            Spacer(modifier = Modifier.height(10.dp))
                            MausamAIHomeCard(
                                onOpenChat = onOpenChat,
                                onQuickPromptClick = { prompt ->
                                    onQuickPromptClick(prompt)
                                    onOpenChat()
                                },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // 4. Today For You - Intelligent Recommendations
                        if (weatherUiState.recommendations.isNotEmpty()) {
                            item {
                                SectionHeader(
                                    title = "Today For You",
                                    subtitle = "Weather insights personalized for your day",
                                    modifier = Modifier.padding(start = 20.dp, top = 16.dp, bottom = 8.dp)
                                )
                            }

                            item {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp)
                                ) {
                                    items(weatherUiState.recommendations, key = { it.id }) { rec ->
                                        PersonalizedRecommendationCard(recommendation = rec)
                                    }
                                }
                            }
                        }

                        // 5. Hourly Forecast
                        item {
                            SectionHeader(
                                title = "Hourly Forecast",
                                subtitle = "24-hour precipitation and temperature",
                                actionLabel = "Full View",
                                onActionClick = onOpenForecast,
                                modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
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

                        // 5.5. Today's Temperature Curve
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

                        // 6. 7-Day Forecast
                        item {
                            SectionHeader(
                                title = "7-Day Forecast",
                                subtitle = "Weekly outlook for ${weather.locationName}",
                                actionLabel = "Details",
                                onActionClick = onOpenForecast,
                                modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 20.dp, bottom = 8.dp)
                            )
                        }

                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(24.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    weatherUiState.dailyForecast.forEachIndexed { index, day ->
                                        DailyForecastRow(day = day)
                                        if (index < weatherUiState.dailyForecast.size - 1) {
                                            Spacer(modifier = Modifier.height(12.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // 7. Sunrise & Sunset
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

                        // 8. Air Quality Card
                        item {
                            Spacer(modifier = Modifier.height(16.dp))
                            AqiPreviewCard(
                                weather = weather,
                                onClick = onOpenAqi,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // 9. Additional Weather Details Grid
                        item {
                            SectionHeader(
                                title = "Weather Details",
                                subtitle = "Atmospheric conditions",
                                modifier = Modifier.padding(start = 20.dp, top = 20.dp, bottom = 8.dp)
                            )
                        }

                        item {
                            WeatherDetailsGrid(weather = weather, modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }

                    // Floating MAUSAM AI Action Button
                    MausamAIFloatingButton(
                        onClick = onOpenChat,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 18.dp, bottom = 92.dp)
                    )
                }
            }

            is WeatherUiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(
                            text = "Weather data couldn't be updated.",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            onClick = onRefresh,
                            shape = RoundedCornerShape(12.dp),
                            color = SkyPrimary
                        ) {
                            Text("Retry", color = Color.White, modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeatherHeroSection(
    weather: WeatherData,
    lastUpdatedText: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sophisticated Hero Weather Icon in #D0BCFF
        Icon(
            imageVector = when (weather.visualState) {
                WeatherVisualState.CLEAR -> Icons.Default.WbSunny
                WeatherVisualState.CLOUDY -> Icons.Default.Thermostat
                WeatherVisualState.RAIN, WeatherVisualState.THUNDERSTORM -> Icons.Default.WaterDrop
                else -> Icons.Default.Air
            },
            contentDescription = weather.condition,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(76.dp)
                .padding(bottom = 4.dp)
        )

        // Temperature & Degree Sign
        Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${weather.currentTemp}",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 92.sp,
                    lineHeight = 94.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = (-2).sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = "°",
                style = MaterialTheme.typography.displayMedium.copy(
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Light
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 10.dp)
            )
        }

        Text(
            text = weather.condition,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Normal,
                letterSpacing = 0.3.sp
            ),
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
        )

        Spacer(modifier = Modifier.height(4.dp))

        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Feels like ${weather.feelsLike}°",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
            Text(
                text = "   ",
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
            )
            Text(
                text = "H: ${weather.tempMax}°   L: ${weather.tempMin}°",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Updated $lastUpdatedText",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
fun PersonalizedRecommendationCard(
    recommendation: PersonalizedRecommendation,
    modifier: Modifier = Modifier
) {
    val icon = getPersonaIcon(recommendation.personaType)

    Card(
        modifier = modifier
            .width(280.dp)
            .height(160.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = SkyLight
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = recommendation.badgeLabel,
                            tint = SkyPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = recommendation.badgeLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SkyTertiary
                        )
                    }
                }

                if (recommendation.primaryMetric.isNotBlank()) {
                    Text(
                        text = recommendation.primaryMetric,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Column {
                Text(
                    text = recommendation.headline,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = recommendation.actionAdvice,
                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 15.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            if (recommendation.secondaryMetric.isNotBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = recommendation.secondaryLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = recommendation.secondaryMetric,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun HourlyForecastItemCard(
    item: HourlyForecast,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.width(72.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = item.timeFormatted,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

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

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${item.temp}°",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            if (item.rainProbability > 20) {
                Spacer(modifier = Modifier.height(4.dp))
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
            modifier = Modifier.width(60.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.width(100.dp)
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
            if (day.rainProbability > 20) {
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
            // Mini visual range bar
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(SkyPrimary.copy(alpha = 0.4f), Color(0xFFF59E0B))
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
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = aqiColor.copy(alpha = 0.2f)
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
                title = "Soil Moisture",
                value = "${weather.soilMoisturePercent}%",
                subtitle = "Agricultural index",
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
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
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
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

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
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFF2C1518),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF7F1D1D).copy(alpha = 0.8f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = SemanticRed.copy(alpha = 0.2f),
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
                    color = Color(0xFFFCA5A5)
                )
                Text(
                    text = alert.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFF87171).copy(alpha = 0.9f),
                    maxLines = 2
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "View Alert",
                tint = Color(0xFFFCA5A5),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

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
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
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
