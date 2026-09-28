package com.example.screens.map

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Agriculture
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.MausamScreenTopBar
import com.example.model.MapLayerType
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyTertiary
import kotlinx.coroutines.delay

@Composable
fun WeatherMapScreen(
    currentCity: String,
    latitude: Double = 22.5726,
    longitude: Double = 88.3639,
    initialLayer: MapLayerType = MapLayerType.RADAR,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedLayer by remember(initialLayer) { mutableStateOf(initialLayer) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        MausamScreenTopBar(
            title = "Interactive Weather Map",
            onBackClick = onBackClick
        )

        // Layer selection chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(MapLayerType.entries) { layer ->
                val isSelected = selectedLayer == layer
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedLayer = layer },
                    label = { Text(layer.label) },
                    leadingIcon = {
                        Icon(
                            imageVector = getLayerIcon(layer),
                            contentDescription = layer.label,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = SkyPrimary,
                        selectedLabelColor = Color.White,
                        selectedLeadingIconColor = Color.White
                    )
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            // Live Interactive OpenStreetMap + Radar View
            OpenStreetMapRadarView(
                latitude = latitude,
                longitude = longitude,
                cityName = currentCity,
                layerType = selectedLayer,
                isPlaying = true,
                timelineProgress = 0.7f
            )

            // Current Location Pin Overlay
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF0F172A).copy(alpha = 0.88f),
                shadowElevation = 4.dp,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Pin",
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "OpenStreetMap: $currentCity (${selectedLayer.label})",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }

            // Legend Card
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, bottom = 16.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "${selectedLayer.label} Intensity Scale",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .background(
                                brush = Brush.horizontalGradient(getLayerColors(selectedLayer)),
                                shape = RoundedCornerShape(5.dp)
                            )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Low", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "Moderate", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(text = "High / Severe", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun RadarScreen(
    currentCity: String,
    latitude: Double = 22.5726,
    longitude: Double = 88.3639,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(true) }
    var timelineProgress by remember { mutableFloatStateOf(0.5f) }

    LaunchedEffect(isPlaying) {
        while (isPlaying) {
            delay(400)
            timelineProgress = (timelineProgress + 0.08f)
            if (timelineProgress > 1.0f) timelineProgress = 0.0f
        }
    }

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        MausamScreenTopBar(
            title = "Doppler Radar (OpenStreetMap)",
            onBackClick = onBackClick
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f)
        ) {
            // Live Interactive OpenStreetMap + RainViewer Doppler Radar
            OpenStreetMapRadarView(
                latitude = latitude,
                longitude = longitude,
                cityName = currentCity,
                layerType = MapLayerType.RADAR,
                isPlaying = isPlaying,
                timelineProgress = timelineProgress
            )

            // Timeline Controls (padded above bottom navigation bar)
            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 100.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = SkyPrimary,
                                modifier = Modifier.size(44.dp)
                            ) {
                                IconButton(onClick = { isPlaying = !isPlaying }) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause" else "Play",
                                        tint = Color.White
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = if (isPlaying) "Playing Doppler Radar" else "Paused",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "OpenStreetMap • Past 2 hrs to Live",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SkyLight
                        ) {
                            val timeStr = if (timelineProgress > 0.85f) "Live" else "-${((1.0f - timelineProgress) * 90).toInt()}m"
                            Text(
                                text = timeStr,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SkyPrimary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Timeline Slider
                    Slider(
                        value = timelineProgress,
                        onValueChange = {
                            timelineProgress = it
                            isPlaying = false
                        },
                        valueRange = 0f..1f,
                        colors = SliderDefaults.colors(
                            thumbColor = SkyPrimary,
                            activeTrackColor = SkyPrimary,
                            inactiveTrackColor = SkyPrimary.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "-90 mins",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "-45 mins",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Now (Live)",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = SkyPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MapSimulationCanvas(currentCity: String, layer: MapLayerType) {
    val infiniteTransition = rememberInfiniteTransition(label = "map_anim")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_wave"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        // Base terrain background
        drawRect(color = Color(0xFFE2E8F0))

        // Simulated landmass / river grid
        val center = Offset(size.width / 2f, size.height / 2f)

        // Grid lines
        for (x in 0..size.width.toInt() step 80) {
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(x.toFloat(), 0f),
                end = Offset(x.toFloat(), size.height),
                strokeWidth = 1f
            )
        }
        for (y in 0..size.height.toInt() step 80) {
            drawLine(
                color = Color(0xFFCBD5E1),
                start = Offset(0f, y.toFloat()),
                end = Offset(size.width, y.toFloat()),
                strokeWidth = 1f
            )
        }

        // Layer overlay blobs
        val colors = getLayerColors(layer)
        drawCircle(
            brush = Brush.radialGradient(
                colors = colors,
                center = Offset(center.x - 80f, center.y - 120f),
                radius = 180f
            ),
            radius = 180f,
            center = Offset(center.x - 80f, center.y - 120f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = colors,
                center = Offset(center.x + 100f, center.y + 80f),
                radius = 150f
            ),
            radius = 150f,
            center = Offset(center.x + 100f, center.y + 80f)
        )

        // Radar sweep circle
        if (layer == MapLayerType.RADAR) {
            drawCircle(
                color = SkyPrimary.copy(alpha = 0.15f),
                radius = size.width * 0.4f * waveOffset,
                center = center,
                style = Stroke(width = 2.5f)
            )
        }

        // Center Location Pin
        drawCircle(
            color = Color(0x660284C7),
            radius = 24f,
            center = center
        )
        drawCircle(
            color = Color(0xFF0284C7),
            radius = 10f,
            center = center
        )
        drawCircle(
            color = Color.White,
            radius = 4f,
            center = center
        )
    }
}

@Composable
private fun RadarSimulationCanvas(currentCity: String, progress: Float) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_sweep")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep"
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        val center = Offset(size.width / 2f, size.height * 0.42f)
        val maxRadius = size.width * 0.45f

        // Dark radar background
        drawRect(color = Color(0xFF0B192C))

        // Concentric range circles
        for (i in 1..4) {
            val r = maxRadius * (i / 4f)
            drawCircle(
                color = Color(0x4438BDF8),
                radius = r,
                center = center,
                style = Stroke(width = 1.5f)
            )
        }

        // Crosshairs
        drawLine(
            color = Color(0x3338BDF8),
            start = Offset(center.x - maxRadius, center.y),
            end = Offset(center.x + maxRadius, center.y),
            strokeWidth = 1.5f
        )
        drawLine(
            color = Color(0x3338BDF8),
            start = Offset(center.x, center.y - maxRadius),
            end = Offset(center.x, center.y + maxRadius),
            strokeWidth = 1.5f
        )

        // Cloud echoes shifting with progress
        val offsetX = (progress - 0.5f) * 100f
        val offsetY = (progress - 0.5f) * 60f

        // Moderate rain cluster
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xCCEF4444), Color(0xAAFB923C), Color(0x8834D399), Color.Transparent),
                center = Offset(center.x + 60f + offsetX, center.y - 70f + offsetY),
                radius = 110f
            ),
            radius = 110f,
            center = Offset(center.x + 60f + offsetX, center.y - 70f + offsetY)
        )

        // Sweeping beam
        drawArc(
            brush = Brush.sweepGradient(
                colors = listOf(Color.Transparent, Color(0x4438BDF8), Color(0xCC38BDF8)),
                center = center
            ),
            startAngle = sweepAngle - 40f,
            sweepAngle = 40f,
            useCenter = true,
            topLeft = Offset(center.x - maxRadius, center.y - maxRadius),
            size = androidx.compose.ui.geometry.Size(maxRadius * 2, maxRadius * 2)
        )

        // Center station marker
        drawCircle(
            color = Color.White,
            radius = 6f,
            center = center
        )
    }
}

fun getLayerIcon(layer: MapLayerType): ImageVector {
    return when (layer) {
        MapLayerType.RADAR -> Icons.Default.Radar
        MapLayerType.RAIN -> Icons.Default.WaterDrop
        MapLayerType.TEMPERATURE -> Icons.Default.Thermostat
        MapLayerType.WIND -> Icons.Default.Air
        MapLayerType.CLOUDS -> Icons.Default.Cloud
        MapLayerType.AQI -> Icons.Default.Air
        MapLayerType.SOIL_MOISTURE -> Icons.Default.Agriculture
        MapLayerType.TRAFFIC -> Icons.Default.DirectionsCar
    }
}

fun getLayerColors(layer: MapLayerType): List<Color> {
    return when (layer) {
        MapLayerType.RADAR -> listOf(Color(0x0038BDF8), Color(0x8834D399), Color(0xAAFB923C), Color(0xCCEF4444))
        MapLayerType.RAIN -> listOf(Color(0x00BAE6FD), Color(0x8838BDF8), Color(0xCC0284C7))
        MapLayerType.TEMPERATURE -> listOf(Color(0x8838BDF8), Color(0x88FDE047), Color(0xCCEF4444))
        MapLayerType.WIND -> listOf(Color(0x00BAE6FD), Color(0x8894A3B8), Color(0xCC0F172A))
        MapLayerType.CLOUDS -> listOf(Color(0x00FFFFFF), Color(0x66CBD5E1), Color(0xAA64748B))
        MapLayerType.AQI -> listOf(Color(0x8810B981), Color(0x88FBBF24), Color(0x88FB923C), Color(0xCCEF4444))
        MapLayerType.SOIL_MOISTURE -> listOf(Color(0x88D97706), Color(0x8810B981), Color(0xCC059669))
        MapLayerType.TRAFFIC -> listOf(Color(0x8810B981), Color(0x88F59E0B), Color(0xCCEF4444))
    }
}

