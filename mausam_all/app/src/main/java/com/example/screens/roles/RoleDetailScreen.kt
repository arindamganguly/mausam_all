package com.example.screens.roles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.MapLayerType
import com.example.model.MarineSurfData
import com.example.model.OpenUvData
import com.example.model.PersonaType
import com.example.model.SoilMoistureData
import com.example.model.TrafficData
import com.example.model.WeatherData
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkNavBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.SkyPrimary
import com.example.viewmodel.WeatherUiState
import kotlinx.coroutines.launch

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleDetailScreen(
    persona: PersonaType,
    weatherUiState: WeatherUiState,
    soilMoistureData: SoilMoistureData = SoilMoistureData(),
    marineSurfData: MarineSurfData = MarineSurfData(),
    openUvData: OpenUvData = OpenUvData(),
    trafficData: TrafficData = TrafficData(),
    onBackToRoles: () -> Unit,
    onSwitchRole: (PersonaType) -> Unit,
    onNavigateToHome: () -> Unit,
    onOpenGisMap: (MapLayerType) -> Unit = {},
    onOpenSearchLocation: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showRoleSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()
    val scope = rememberCoroutineScope()

    // Resolve current weather or high-fidelity default
    val weatherData = when (weatherUiState) {
        is WeatherUiState.Success -> weatherUiState.weather
        else -> WeatherData(
            locationName = "Bengaluru",
            currentTemp = 24,
            feelsLike = 25,
            condition = "Partly Cloudy",
            humidity = 64,
            windSpeedKmH = 12,
            uvIndex = 5,
            aqi = 42,
            visibilityKm = 10.0,
            rainProbability = 15,
            pressureHpa = 1012
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Slim Top Bar with back arrow & role indicator
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkNavBackground,
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBackToRoles,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to Personas",
                            tint = DarkTextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(
                            text = persona.title,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = DarkTextPrimary
                        )
                        Text(
                            text = "Dedicated Role Experience",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = SkyPrimary
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = { showRoleSheet = true },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Switch Role",
                            tint = SkyPrimary
                        )
                    }
                    IconButton(
                        onClick = onNavigateToHome,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home",
                            tint = DarkTextSecondary
                        )
                    }
                }
            }
        }

        // Live Connected Weather API & Location Search Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = DarkSurface,
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Current Location",
                        tint = SkyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = weatherData.locationName.ifBlank { "Kolkata, India" },
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DarkTextPrimary
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SkyPrimary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "${weatherData.currentTemp}°C",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SkyPrimary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "${weatherData.condition} • Feels like ${weatherData.feelsLike}°C • Humidity ${weatherData.humidity}%",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            color = DarkTextSecondary
                        )
                    }
                }

                Button(
                    onClick = onOpenSearchLocation,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search Location",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Search Location",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.Black
                    )
                }
            }
        }

        // Active Role Content
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (persona) {
                PersonaType.AGRICULTURE -> {
                    AgriWeatherRoleView(
                        weather = weatherData,
                        soilMoistureData = soilMoistureData,
                        onSwitchRole = { showRoleSheet = true },
                        onViewGisMap = { onOpenGisMap(MapLayerType.SOIL_MOISTURE) }
                    )
                }
                PersonaType.BEACH -> {
                    BeachSurferRoleView(
                        weather = weatherData,
                        marineSurfData = marineSurfData,
                        onSwitchRole = { showRoleSheet = true },
                        onViewGisMap = { onOpenGisMap(MapLayerType.WIND) }
                    )
                }
                PersonaType.HEALTH -> {
                    HealthAirQualityRoleView(
                        weather = weatherData,
                        openUvData = openUvData,
                        onSwitchRole = { showRoleSheet = true },
                        onViewGisMap = { onOpenGisMap(MapLayerType.TEMPERATURE) }
                    )
                }
                PersonaType.EVENTS -> {
                    SkyPlanEventRoleView(
                        weather = weatherData,
                        onSwitchRole = { showRoleSheet = true }
                    )
                }
                PersonaType.FAMILY -> {
                    FamilyCommuteRoleView(
                        weather = weatherData,
                        trafficData = trafficData,
                        onSwitchRole = { showRoleSheet = true },
                        onViewGisMap = { onOpenGisMap(MapLayerType.TRAFFIC) }
                    )
                }
                PersonaType.TRAVELER -> {
                    TravelCompanionRoleView(
                        weather = weatherData,
                        onSwitchRole = { showRoleSheet = true }
                    )
                }
                PersonaType.COMMUTER -> {
                    CommuterTransitRoleView(
                        weather = weatherData,
                        trafficData = trafficData,
                        onSwitchRole = { showRoleSheet = true },
                        onViewGisMap = { onOpenGisMap(MapLayerType.TRAFFIC) }
                    )
                }
                PersonaType.FITNESS -> {
                    FitnessTrailRoleView(
                        weather = weatherData,
                        onSwitchRole = { showRoleSheet = true }
                    )
                }
            }
        }
    }

    // Modal Sheet to quick switch role
    if (showRoleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRoleSheet = false },
            sheetState = sheetState,
            containerColor = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Switch Role",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = DarkTextPrimary
                )
                Text(
                    text = "Select another role to change your weather experience:",
                    style = MaterialTheme.typography.bodySmall,
                    color = DarkTextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))

                PersonaType.entries.forEach { item ->
                    val isSelected = item == persona
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) SkyPrimary.copy(alpha = 0.2f) else DarkSurfaceVariant,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) SkyPrimary else DarkOutline
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        onClick = {
                            scope.launch {
                                sheetState.hide()
                                showRoleSheet = false
                                onSwitchRole(item)
                            }
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSelected) SkyPrimary else DarkTextPrimary
                                )
                                Text(
                                    text = item.description,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = DarkTextSecondary,
                                    maxLines = 1
                                )
                            }
                            if (isSelected) {
                                Surface(
                                    shape = CircleShape,
                                    color = SkyPrimary,
                                    modifier = Modifier.size(20.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "Active",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 8.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
