package com.example.screens.forecast

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.MausamScreenTopBar
import com.example.components.TodayTemperatureCurveCard
import com.example.model.DailyForecast
import com.example.model.HourlyForecast
import com.example.model.WeatherData
import com.example.model.WeatherVisualState
import com.example.screens.home.DailyForecastRow
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyTertiary

@Composable
fun ForecastScreen(
    weather: WeatherData?,
    hourlyForecast: List<HourlyForecast>,
    dailyForecast: List<DailyForecast>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabs = listOf("Today", "24-Hour", "7-Day")

    Column(
        modifier = modifier.fillMaxSize()
    ) {
        MausamScreenTopBar(
            title = "Detailed Forecast",
            onBackClick = onBackClick
        )

        TabRow(
            selectedTabIndex = selectedTabIndex,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = SkyPrimary
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTabIndex == index,
                    onClick = { selectedTabIndex = index },
                    text = {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal
                            )
                        )
                    }
                )
            }
        }

        when (selectedTabIndex) {
            0 -> TodayTabContent(weather = weather, hourly = hourlyForecast)
            1 -> HourlyTabContent(hourly = hourlyForecast)
            2 -> DailyTabContent(daily = dailyForecast)
        }
    }
}

@Composable
private fun TodayTabContent(
    weather: WeatherData?,
    hourly: List<HourlyForecast>
) {
    if (weather == null) return

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            TodayTemperatureCurveCard(
                hourly = hourly,
                currentTemp = weather.currentTemp
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Today's Atmospheric Highlights",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ForecastMetricItem(title = "Humidity", value = "${weather.humidity}%")
                        ForecastMetricItem(title = "Wind", value = "${weather.windSpeedKmH} km/h")
                        ForecastMetricItem(title = "UV Index", value = "${weather.uvIndex}")
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ForecastMetricItem(title = "Visibility", value = "${weather.visibilityKm} km")
                        ForecastMetricItem(title = "Pressure", value = "${weather.pressureHpa} hPa")
                        ForecastMetricItem(title = "Dew Point", value = "${weather.dewPoint}°C")
                    }
                }
            }
        }
    }
}

@Composable
private fun HourlyTabContent(hourly: List<HourlyForecast>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(hourly) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = item.timeFormatted,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.width(75.dp)
                        )
                        Icon(
                            imageVector = when (item.visualState) {
                                WeatherVisualState.CLEAR -> Icons.Default.WbSunny
                                WeatherVisualState.CLOUDY -> Icons.Default.Thermostat
                                else -> Icons.Default.WaterDrop
                            },
                            contentDescription = item.condition,
                            tint = if (item.visualState == WeatherVisualState.CLEAR) Color(0xFFF59E0B) else SkyPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = item.condition,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (item.rainProbability > 0) {
                            Text(
                                text = "${item.rainProbability}% rain",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SkyPrimary
                            )
                            Spacer(modifier = Modifier.width(14.dp))
                        }
                        Text(
                            text = "${item.temp}°C",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyTabContent(daily: List<DailyForecast>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(daily) { item ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    DailyForecastRow(day = item)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${item.condition} • Wind ${item.windMaxKmH} km/h • Humidity ${item.humidityAvg}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun TemperatureGraphCanvas(hourly: List<HourlyForecast>) {
    if (hourly.isEmpty()) return

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val temps = hourly.map { it.temp.toFloat() }
            val minTemp = temps.minOrNull() ?: 20f
            val maxTemp = (temps.maxOrNull() ?: 35f).coerceAtLeast(minTemp + 1f)
            val range = maxTemp - minTemp

            val widthStep = size.width / (temps.size - 1).coerceAtLeast(1)
            val points = temps.mapIndexed { index, t ->
                val x = index * widthStep
                val y = size.height - ((t - minTemp) / range * (size.height - 40f)) - 20f
                Offset(x, y)
            }

            // Fill area
            val fillPath = Path().apply {
                moveTo(points.first().x, size.height)
                lineTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    cubicTo(
                        (prev.x + curr.x) / 2f, prev.y,
                        (prev.x + curr.x) / 2f, curr.y,
                        curr.x, curr.y
                    )
                }
                lineTo(points.last().x, size.height)
                close()
            }

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(SkyPrimary.copy(alpha = 0.35f), Color.Transparent)
                )
            )

            // Stroke line
            val strokePath = Path().apply {
                moveTo(points.first().x, points.first().y)
                for (i in 1 until points.size) {
                    val prev = points[i - 1]
                    val curr = points[i]
                    cubicTo(
                        (prev.x + curr.x) / 2f, prev.y,
                        (prev.x + curr.x) / 2f, curr.y,
                        curr.x, curr.y
                    )
                }
            }

            drawPath(
                path = strokePath,
                color = SkyPrimary,
                style = Stroke(width = 4f, cap = StrokeCap.Round)
            )

            // Points
            for (p in points) {
                drawCircle(color = SkyPrimary, radius = 5f, center = p)
                drawCircle(color = Color.White, radius = 2.5f, center = p)
            }
        }
    }
}

@Composable
private fun ForecastMetricItem(title: String, value: String) {
    Column(horizontalAlignment = Alignment.Start) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
