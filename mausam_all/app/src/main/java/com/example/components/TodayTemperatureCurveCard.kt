package com.example.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HourlyForecast
import com.example.model.WeatherVisualState
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkySecondary
import java.util.Calendar

@Composable
fun TodayTemperatureCurveCard(
    hourly: List<HourlyForecast>,
    modifier: Modifier = Modifier,
    currentTemp: Int? = null
) {
    if (hourly.isEmpty()) return

    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }

    // Find min, max, and now indices
    val minItem = remember(hourly) { hourly.minByOrNull { it.temp } }
    val maxItem = remember(hourly) { hourly.maxByOrNull { it.temp } }
    val nowIndex = remember(hourly, currentHour) {
        val idx = hourly.indexOfFirst { it.hour24 == currentHour }
        if (idx >= 0) idx else 0
    }

    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    var touchX by remember { mutableFloatStateOf(0f) }

    val activeItem = selectedIndex?.let { hourly.getOrNull(it) } ?: hourly.getOrNull(nowIndex) ?: hourly.first()

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = SkyLight,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Thermostat,
                                contentDescription = "Temperature Curve",
                                tint = SkyPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Today's Temperature Curve",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Tap or drag across curve for details",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Min / Max summary badges
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (minItem != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "L: ${minItem.temp}°",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SkySecondary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (maxItem != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "H: ${maxItem.temp}°",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = Color(0xFFFB923C),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Tooltip Bar
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = androidx.compose.foundation.BorderStroke(1.dp, SkyPrimary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = SkyLight,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (activeItem.visualState) {
                                        WeatherVisualState.CLEAR -> Icons.Default.WbSunny
                                        WeatherVisualState.CLOUDY -> Icons.Default.Thermostat
                                        else -> Icons.Default.WaterDrop
                                    },
                                    contentDescription = activeItem.condition,
                                    tint = if (activeItem.visualState == WeatherVisualState.CLEAR) Color(0xFFF59E0B) else SkyPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = activeItem.timeFormatted,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (activeItem.hour24 == currentHour) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = SkyPrimary
                                    ) {
                                        Text(
                                            text = "NOW",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            ),
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = activeItem.condition,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (activeItem.rainProbability > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.WaterDrop,
                                    contentDescription = "Rain",
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${activeItem.rainProbability}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SkyPrimary
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Air,
                                contentDescription = "Wind",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "${activeItem.windSpeedKmH} km/h",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Text(
                            text = "${activeItem.temp}°C",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = SkyPrimary
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Smooth Canvas Curve
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .pointerInput(hourly) {
                        detectTapGestures { offset ->
                            val n = hourly.size
                            if (n > 1) {
                                val widthStep = size.width / (n - 1)
                                val index = ((offset.x + widthStep / 2) / widthStep)
                                    .toInt()
                                    .coerceIn(0, n - 1)
                                selectedIndex = index
                                touchX = offset.x
                            }
                        }
                    }
                    .pointerInput(hourly) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val n = hourly.size
                                if (n > 1) {
                                    val widthStep = size.width / (n - 1)
                                    val index = ((offset.x + widthStep / 2) / widthStep)
                                        .toInt()
                                        .coerceIn(0, n - 1)
                                    selectedIndex = index
                                    touchX = offset.x
                                }
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val n = hourly.size
                                if (n > 1) {
                                    val widthStep = size.width / (n - 1)
                                    val index = ((change.position.x + widthStep / 2) / widthStep)
                                        .toInt()
                                        .coerceIn(0, n - 1)
                                    selectedIndex = index
                                    touchX = change.position.x
                                }
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val n = hourly.size
                    if (n < 2) return@Canvas

                    val temps = hourly.map { it.temp.toFloat() }
                    val rawMin = temps.minOrNull() ?: 20f
                    val rawMax = temps.maxOrNull() ?: 35f
                    val minT = rawMin - 1f
                    val maxT = (rawMax + 1f).coerceAtLeast(minT + 2f)
                    val range = maxT - minT

                    val topPadding = 24f
                    val bottomPadding = 28f
                    val chartHeight = size.height - topPadding - bottomPadding
                    val widthStep = size.width / (n - 1)

                    val points = temps.mapIndexed { index, t ->
                        val x = index * widthStep
                        val y = topPadding + chartHeight * (1f - (t - minT) / range)
                        Offset(x, y)
                    }

                    // Background horizontal guideline lines
                    for (i in 0..2) {
                        val yGuide = topPadding + (chartHeight / 2f) * i
                        drawLine(
                            color = Color(0x1A38BDF8),
                            start = Offset(0f, yGuide),
                            end = Offset(size.width, yGuide),
                            strokeWidth = 1f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f))
                        )
                    }

                    // Area fill under curve
                    val fillPath = Path().apply {
                        moveTo(points.first().x, size.height - bottomPadding)
                        lineTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val control1 = Offset((prev.x + curr.x) / 2f, prev.y)
                            val control2 = Offset((prev.x + curr.x) / 2f, curr.y)
                            cubicTo(control1.x, control1.y, control2.x, control2.y, curr.x, curr.y)
                        }
                        lineTo(points.last().x, size.height - bottomPadding)
                        close()
                    }

                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                SkyPrimary.copy(alpha = 0.40f),
                                SkyPrimary.copy(alpha = 0.12f),
                                Color.Transparent
                            ),
                            startY = topPadding,
                            endY = size.height
                        )
                    )

                    // Line stroke
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        for (i in 1 until points.size) {
                            val prev = points[i - 1]
                            val curr = points[i]
                            val control1 = Offset((prev.x + curr.x) / 2f, prev.y)
                            val control2 = Offset((prev.x + curr.x) / 2f, curr.y)
                            cubicTo(control1.x, control1.y, control2.x, control2.y, curr.x, curr.y)
                        }
                    }

                    drawPath(
                        path = linePath,
                        color = SkyPrimary,
                        style = Stroke(width = 3.5f, cap = StrokeCap.Round)
                    )

                    // Draw points & indicators
                    val activeIdx = selectedIndex ?: nowIndex
                    points.forEachIndexed { idx, pt ->
                        val isSpecial = (idx == activeIdx) || (hourly[idx].hour24 == currentHour)
                        val isMin = hourly[idx].temp == minItem?.temp
                        val isMax = hourly[idx].temp == maxItem?.temp

                        if (idx == activeIdx) {
                            // Active scrubber vertical dashed line
                            drawLine(
                                color = SkyPrimary.copy(alpha = 0.8f),
                                start = Offset(pt.x, topPadding),
                                end = Offset(pt.x, size.height - bottomPadding),
                                strokeWidth = 2f,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f))
                            )
                            // Outer glow circle
                            drawCircle(
                                color = SkyPrimary.copy(alpha = 0.3f),
                                radius = 12f,
                                center = pt
                            )
                            drawCircle(
                                color = SkyPrimary,
                                radius = 6f,
                                center = pt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 3f,
                                center = pt
                            )
                        } else if (hourly[idx].hour24 == currentHour) {
                            // Current time NOW pulse marker
                            drawCircle(
                                color = SkySecondary.copy(alpha = 0.4f),
                                radius = 9f,
                                center = pt
                            )
                            drawCircle(
                                color = SkyPrimary,
                                radius = 5f,
                                center = pt
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 2.5f,
                                center = pt
                            )
                        } else if (idx % 3 == 0 || isMin || isMax) {
                            drawCircle(
                                color = if (isMax) Color(0xFFFB923C) else if (isMin) SkySecondary else SkyPrimary.copy(alpha = 0.6f),
                                radius = 3.5f,
                                center = pt
                            )
                        }
                    }
                }
            }

            // Timeline hours below graph
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val step = (hourly.size / 5).coerceAtLeast(1)
                for (i in hourly.indices step step) {
                    val item = hourly[i]
                    val isSelected = selectedIndex == i || (selectedIndex == null && item.hour24 == currentHour)
                    Text(
                        text = item.timeFormatted.replace(":00", "").trim(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        ),
                        color = if (isSelected) SkyPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
