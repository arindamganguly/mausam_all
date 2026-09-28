package com.example.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun parseTimeToMinutes(timeStr: String): Int? {
    val clean = timeStr.trim().uppercase()
    return try {
        if (clean.contains("AM") || clean.contains("PM")) {
            val isPm = clean.contains("PM")
            val parts = clean.replace("AM", "").replace("PM", "").trim().split(":")
            if (parts.size >= 2) {
                val h = parts[0].trim().toIntOrNull() ?: return null
                val m = parts[1].trim().toIntOrNull() ?: return null
                val hour24 = if (isPm) {
                    if (h == 12) 12 else h + 12
                } else {
                    if (h == 12) 0 else h
                }
                hour24 * 60 + m
            } else null
        } else {
            val parts = clean.split(":")
            if (parts.size >= 2) {
                val h = parts[0].trim().toIntOrNull() ?: return null
                val m = parts[1].trim().toIntOrNull() ?: return null
                h * 60 + m
            } else null
        }
    } catch (_: Exception) {
        null
    }
}

fun calculateRealTimeSunProgress(sunrise: String, sunset: String): Float {
    val sunriseMin = parseTimeToMinutes(sunrise) ?: (5 * 60 + 30) // fallback 5:30 AM
    val sunsetMin = parseTimeToMinutes(sunset) ?: (18 * 60 + 15) // fallback 6:15 PM
    
    val calendar = java.util.Calendar.getInstance()
    val currentMin = calendar.get(java.util.Calendar.HOUR_OF_DAY) * 60 + calendar.get(java.util.Calendar.MINUTE)
    
    if (currentMin <= sunriseMin) return 0.0f
    if (currentMin >= sunsetMin) return 1.0f
    
    val totalDayMinutes = (sunsetMin - sunriseMin).toFloat()
    if (totalDayMinutes <= 0) return 0.5f
    
    return ((currentMin - sunriseMin) / totalDayMinutes).coerceIn(0f, 1f)
}

@Composable
fun SunPathCard(
    sunrise: String,
    sunset: String,
    dayLength: String,
    sunProgress: Float = -1f,
    modifier: Modifier = Modifier
) {
    // Dynamic real-time calculation based on current system clock
    val effectiveProgress = calculateRealTimeSunProgress(sunrise, sunset)

    val cal = java.util.Calendar.getInstance()
    val currentMin = cal.get(java.util.Calendar.HOUR_OF_DAY) * 60 + cal.get(java.util.Calendar.MINUTE)
    val sunriseMin = parseTimeToMinutes(sunrise) ?: (5 * 60 + 30)
    val sunsetMin = parseTimeToMinutes(sunset) ?: (18 * 60 + 15)

    val realTimeTimeStr = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault()).format(java.util.Date())

    val statusText = when {
        currentMin < sunriseMin -> {
            val diff = sunriseMin - currentMin
            "Sunrise in ${diff / 60}h ${diff % 60}m"
        }
        currentMin in sunriseMin..sunsetMin -> {
            val remaining = sunsetMin - currentMin
            "Daylight remaining: ${remaining / 60}h ${remaining % 60}m"
        }
        else -> {
            "Sun has set • Next sunrise at $sunrise"
        }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.WbSunny,
                        contentDescription = "Sun position",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = "Sun Path & Day Length",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = dayLength,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Canvas Arc
            val outlineColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
            val arcColor = MaterialTheme.colorScheme.surfaceVariant

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                    val w = size.width
                    val h = size.height
                    val radius = w * 0.42f
                    val arcCenter = Offset(w / 2f, h)

                    // Draw base horizon line
                    drawLine(
                        color = outlineColor,
                        start = Offset(20f, h - 2f),
                        end = Offset(w - 20f, h - 2f),
                        strokeWidth = 2f
                    )

                    // Draw dashed sun arc
                    drawArc(
                        color = arcColor,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(arcCenter.x - radius, arcCenter.y - radius),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(
                            width = 3.5f,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        )
                    )

                    // Draw passed arc in golden amber
                    val clampedProgress = effectiveProgress.coerceIn(0f, 1f)
                    val activeAngle = 180f * clampedProgress
                    drawArc(
                        color = Color(0xFFF59E0B),
                        startAngle = 180f,
                        sweepAngle = activeAngle,
                        useCenter = false,
                        topLeft = Offset(arcCenter.x - radius, arcCenter.y - radius),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(width = 4f)
                    )

                    // Calculate Sun position on arc
                    val radians = (180.0 + activeAngle) * (PI / 180.0)
                    val sunX = (arcCenter.x + radius * cos(radians)).toFloat()
                    val sunY = (arcCenter.y + radius * sin(radians)).toFloat()

                    // Glow circle
                    drawCircle(
                        color = Color(0x55FDE047),
                        radius = 16f,
                        center = Offset(sunX, sunY)
                    )
                    // Sun center dot
                    drawCircle(
                        color = Color(0xFFF59E0B),
                        radius = 8f,
                        center = Offset(sunX, sunY)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 3.5f,
                        center = Offset(sunX, sunY)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Sunrise and Sunset labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbTwilight,
                            contentDescription = "Sunrise",
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = "Sunrise",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = sunrise,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.WbTwilight,
                            contentDescription = "Sunset",
                            tint = Color(0xFFEA580C),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(
                            text = "Sunset",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = sunset,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Real-time daylight status & clock pill
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Current Time: $realTimeTimeStr",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (currentMin in sunriseMin..sunsetMin) Color(0xFFD97706) else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}
