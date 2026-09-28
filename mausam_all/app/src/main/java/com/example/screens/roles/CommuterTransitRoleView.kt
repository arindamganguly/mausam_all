package com.example.screens.roles

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Opacity
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Traffic
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.WeatherData
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.SemanticGreen
import com.example.ui.theme.SemanticOrange
import com.example.ui.theme.SemanticYellow
import com.example.ui.theme.SkyPrimary

import androidx.compose.foundation.clickable
import com.example.model.TrafficData

@Composable
fun CommuterTransitRoleView(
    weather: WeatherData,
    trafficData: TrafficData = TrafficData(),
    onSwitchRole: () -> Unit,
    onViewGisMap: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Milan Commute
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Good Morning, Milan",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        ),
                        color = DarkTextPrimary
                    )
                    Text(
                        text = "Your weather, traffic & commute — all in one place.",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        color = DarkTextSecondary
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = DarkSurfaceVariant,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = SkyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Hero Commuter Banner with Train & Expressway
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, DarkOutline)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.persona_commuter),
                            contentDescription = "Expressway and Metro Transit",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            DarkSurface.copy(alpha = 0.2f),
                                            DarkSurface.copy(alpha = 0.6f),
                                            DarkSurface
                                        )
                                    )
                                )
                        )

                        // Weather Badge Overlay
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${weather.currentTemp}°C",
                                    style = MaterialTheme.typography.headlineLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 32.sp
                                    ),
                                    color = DarkTextPrimary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = weather.condition,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = DarkTextPrimary
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = "Location",
                                            tint = SkyPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Text(
                                            text = "${weather.locationName.ifBlank { "Kolkata" }}, India",
                                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                            color = DarkTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4 Commuter Metrics
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        SurferStatPill(label = "AQI", value = "42 (Good)", icon = Icons.Default.HealthAndSafety)
                        SurferStatPill(label = "Humidity", value = "68%", icon = Icons.Default.WaterDrop)
                        SurferStatPill(label = "Wind", value = "12 km/h", icon = Icons.Default.Air)
                        SurferStatPill(label = "UV Index", value = "3 (Low)", icon = Icons.Default.WbSunny)
                    }
                }
            }
        }

        // Your Commute Card (TomTom Traffic APIs + Route Preview)
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewGisMap() },
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, DarkOutline)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = "Commute",
                                tint = SkyPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Your Commute (TomTom Traffic)",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = DarkTextPrimary
                                )
                                Text(
                                    text = "Live flow: ${trafficData.currentSpeedKmh} km/h (Free flow: ${trafficData.freeFlowSpeedKmh} km/h)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = DarkTextSecondary
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "View GIS Map",
                            tint = SkyPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Route Nodes
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "Home", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = DarkTextSecondary)
                                Text(text = "Koramangala", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DarkTextPrimary)
                            }
                        }

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "To",
                            tint = SkyPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp).size(20.dp)
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(text = "Office", style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp), color = DarkTextSecondary)
                                Text(text = "MG Road", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = DarkTextPrimary)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Duration and Mini Route Canvas Preview
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "${trafficData.currentTravelTimeSec / 60} min",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp
                                    ),
                                    color = DarkTextPrimary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(if (trafficData.delayMinutes > 5) SemanticOrange else SemanticGreen, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = trafficData.congestionLevel,
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                    color = if (trafficData.delayMinutes > 5) SemanticOrange else SemanticGreen
                                )
                            }
                            Text(
                                text = "4.2 km via Outer Ring Rd • Delay +${trafficData.delayMinutes}m",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = DarkTextSecondary
                            )
                        }

                        // Mini Map Preview Route Canvas
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurfaceVariant,
                            modifier = Modifier
                                .width(110.dp)
                                .height(60.dp)
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val path = Path().apply {
                                    moveTo(12f, h * 0.75f)
                                    cubicTo(w * 0.35f, h * 0.8f, w * 0.5f, h * 0.25f, w - 16f, h * 0.3f)
                                }
                                drawPath(
                                    path = path,
                                    color = Color(0xFF0284C7),
                                    style = Stroke(width = 8f, cap = StrokeCap.Round)
                                )
                                // start point
                                drawCircle(color = Color(0xFF38BDF8), radius = 6f, center = Offset(12f, h * 0.75f))
                                // end point
                                drawCircle(color = Color(0xFF22C55E), radius = 6f, center = Offset(w - 16f, h * 0.3f))
                            }
                        }
                    }
                }
            }
        }

        // GIS Traffic & Road Heatmap Action Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onViewGisMap() },
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurfaceVariant),
                border = BorderStroke(1.dp, DarkOutline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SkyPrimary.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.DirectionsCar,
                                    contentDescription = "GIS Traffic",
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "OpenStreetMap Live Traffic & Radar",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = DarkTextPrimary
                            )
                            Text(
                                text = "Inspect TomTom traffic congestion flow & rain delays",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                color = DarkTextSecondary
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open GIS Map",
                        tint = SkyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Next Hours Forecast
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, DarkOutline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Next Hours",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = DarkTextPrimary
                        )
                        Text(
                            text = "See full forecast >",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SkyPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AgriDayForecastCol(day = "10 AM", temp = "23°", icon = Icons.Default.WbSunny, tint = SemanticOrange)
                        AgriDayForecastCol(day = "11 AM", temp = "25°", icon = Icons.Default.WbSunny, tint = SemanticOrange)
                        AgriDayForecastCol(day = "12 PM", temp = "26°", icon = Icons.Default.WbSunny, tint = SemanticOrange)
                        AgriDayForecastCol(day = "1 PM", temp = "27°", icon = Icons.Default.WbSunny, tint = SemanticOrange)
                        AgriDayForecastCol(day = "2 PM", temp = "26°", icon = Icons.Default.WbSunny, tint = SemanticOrange)
                        AgriDayForecastCol(day = "3 PM", temp = "25°", icon = Icons.Default.WaterDrop, tint = SkyPrimary)
                    }
                }
            }
        }

        // Rain Alert Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = SemanticOrange.copy(alpha = 0.12f)),
                border = BorderStroke(1.dp, SemanticOrange.copy(alpha = 0.35f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SemanticOrange.copy(alpha = 0.2f),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Alert",
                                tint = SemanticOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Rain Alert",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SemanticOrange
                                )
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Details",
                                tint = SemanticOrange,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Light rain expected around 4 PM. Keep an umbrella handy.",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                            color = DarkTextPrimary
                        )
                    }
                }
            }
        }

        // Commute Quick Tools Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BeachToolCard(label = "Rain Forecast", sublabel = "Hourly", icon = Icons.Default.Opacity, modifier = Modifier.weight(1f))
                BeachToolCard(label = "Traffic Updates", sublabel = "Live Feed", icon = Icons.Default.Traffic, modifier = Modifier.weight(1f))
                BeachToolCard(label = "Visibility", sublabel = "Good (10km)", icon = Icons.Default.Visibility, modifier = Modifier.weight(1f))
                BeachToolCard(label = "Severe Alerts", sublabel = "None Active", icon = Icons.Default.Warning, modifier = Modifier.weight(1f))
            }
        }

        // Switch Role Action
        item {
            RoleSwitchActionCard(
                currentRoleTitle = "Commuters",
                onSwitchRole = onSwitchRole
            )
        }

        item {
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
