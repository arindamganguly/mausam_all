package com.example.components.animated_weather

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.WeatherVisualState
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun AnimatedWeatherBackground(
    visualState: WeatherVisualState,
    isDay: Boolean = true,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "weather_anim")

    // Animations for different weather phenomena
    val cloudOffset1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 35000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud1"
    )

    val cloudOffset2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 50000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "cloud2"
    )

    val rainOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rain"
    )

    val snowOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "snow"
    )

    val fogOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 20000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fog"
    )

    val sunPulse by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sun_pulse"
    )

    val lightningAlpha by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "lightning"
    )

    // Pre-calculated particle positions
    val rainDrops = remember { List(45) { Pair(Random.nextFloat(), Random.nextFloat()) } }
    val snowFlakes = remember { List(35) { Triple(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 3f + 2f) } }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            when (visualState) {
                WeatherVisualState.CLEAR -> {
                    drawClearSky(isDay, sunPulse, cloudOffset1)
                }
                WeatherVisualState.CLOUDY -> {
                    drawCloudySky(isDay, cloudOffset1, cloudOffset2)
                }
                WeatherVisualState.RAIN -> {
                    drawRainySky(isDay, cloudOffset1, rainOffset, rainDrops)
                }
                WeatherVisualState.THUNDERSTORM -> {
                    drawThunderstormSky(cloudOffset1, rainOffset, lightningAlpha, rainDrops)
                }
                WeatherVisualState.SNOW -> {
                    drawSnowySky(snowOffset, snowFlakes)
                }
                WeatherVisualState.FOG -> {
                    drawFoggySky(isDay, fogOffset)
                }
            }
        }
    }
}

private fun DrawScope.drawClearSky(isDay: Boolean, sunPulse: Float, cloudProgress: Float) {
    val topColor = if (isDay) Color(0xFF0284C7) else Color(0xFF0B1930)
    val midColor = if (isDay) Color(0xFF38BDF8) else Color(0xFF132A4A)
    val bottomColor = if (isDay) Color(0xFFBAE6FD) else Color(0xFF1E3A5F)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, bottomColor)
        )
    )

    if (isDay) {
        // Glowing sun
        val sunCenter = Offset(size.width * 0.82f, size.height * 0.18f)
        val sunRadius = size.width * 0.14f * sunPulse

        // Outer glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x66FEF08A), Color(0x22FDE047), Color.Transparent),
                center = sunCenter,
                radius = sunRadius * 2.2f
            ),
            radius = sunRadius * 2.2f,
            center = sunCenter
        )

        // Sun disc
        drawCircle(
            color = Color(0xFFFDE047),
            radius = sunRadius * 0.65f,
            center = sunCenter
        )
    } else {
        // Night Moon & subtle stars
        val moonCenter = Offset(size.width * 0.82f, size.height * 0.18f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x44E2E8F0), Color.Transparent),
                center = moonCenter,
                radius = size.width * 0.2f
            ),
            radius = size.width * 0.2f,
            center = moonCenter
        )
        drawCircle(
            color = Color(0xFFF1F5F9),
            radius = size.width * 0.08f,
            center = moonCenter
        )
    }

    // Soft drifting clouds
    val c1X = (size.width * (cloudProgress * 1.5f)) % (size.width + 300f) - 150f
    drawSoftCloud(Offset(c1X, size.height * 0.26f), scale = 0.9f, alpha = 0.45f)

    val c2X = (size.width * ((cloudProgress + 0.5f) * 1.2f)) % (size.width + 350f) - 175f
    drawSoftCloud(Offset(c2X, size.height * 0.42f), scale = 0.65f, alpha = 0.35f)
}

private fun DrawScope.drawCloudySky(isDay: Boolean, progress1: Float, progress2: Float) {
    val topColor = if (isDay) Color(0xFF334155) else Color(0xFF0F172A)
    val midColor = if (isDay) Color(0xFF64748B) else Color(0xFF1E293B)
    val bottomColor = if (isDay) Color(0xFF94A3B8) else Color(0xFF334155)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, bottomColor)
        )
    )

    // Layered clouds
    val c1X = (size.width * progress1 * 1.4f) % (size.width + 400f) - 200f
    drawSoftCloud(Offset(c1X, size.height * 0.15f), scale = 1.4f, alpha = 0.6f, isDark = !isDay)

    val c2X = (size.width * progress2 * 1.1f) % (size.width + 450f) - 225f
    drawSoftCloud(Offset(c2X, size.height * 0.32f), scale = 1.8f, alpha = 0.5f, isDark = !isDay)

    val c3X = (size.width * (progress1 + 0.3f) * 0.8f) % (size.width + 300f) - 150f
    drawSoftCloud(Offset(c3X, size.height * 0.5f), scale = 1.1f, alpha = 0.4f, isDark = !isDay)
}

private fun DrawScope.drawRainySky(
    isDay: Boolean,
    cloudProgress: Float,
    rainProgress: Float,
    drops: List<Pair<Float, Float>>
) {
    val topColor = Color(0xFF1E293B)
    val midColor = Color(0xFF334155)
    val bottomColor = Color(0xFF475569)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, bottomColor)
        )
    )

    // Heavy overcast clouds
    val cX = (size.width * cloudProgress * 1.2f) % (size.width + 400f) - 200f
    drawSoftCloud(Offset(cX, size.height * 0.12f), scale = 2.0f, alpha = 0.7f, isDark = true)

    // Diagonal rain streaks
    for ((initialX, initialY) in drops) {
        val y = ((initialY + rainProgress) % 1.0f) * size.height
        val x = (initialX * size.width) - (y * 0.15f) // slight wind slant
        drawLine(
            color = Color(0x99BAE6FD),
            start = Offset(x, y),
            end = Offset(x - 5f, y + 26f),
            strokeWidth = 2.0f
        )
    }
}

private fun DrawScope.drawThunderstormSky(
    cloudProgress: Float,
    rainProgress: Float,
    lightningProgress: Float,
    drops: List<Pair<Float, Float>>
) {
    // Storm sky
    val isFlashing = (lightningProgress in 0.82f..0.86f) || (lightningProgress in 0.89f..0.91f)

    val topColor = if (isFlashing) Color(0xFF475569) else Color(0xFF0F172A)
    val midColor = if (isFlashing) Color(0xFF64748B) else Color(0xFF1E293B)
    val bottomColor = if (isFlashing) Color(0xFF94A3B8) else Color(0xFF334155)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, bottomColor)
        )
    )

    if (isFlashing) {
        // Lightning bolt stroke
        val boltPath = Path().apply {
            moveTo(size.width * 0.65f, size.height * 0.05f)
            lineTo(size.width * 0.58f, size.height * 0.22f)
            lineTo(size.width * 0.63f, size.height * 0.24f)
            lineTo(size.width * 0.52f, size.height * 0.44f)
            lineTo(size.width * 0.56f, size.height * 0.46f)
            lineTo(size.width * 0.45f, size.height * 0.68f)
        }
        drawPath(
            path = boltPath,
            color = Color(0xFFF8FAFC),
            style = Stroke(width = 3.5f)
        )
        drawPath(
            path = boltPath,
            color = Color(0x6638BDF8),
            style = Stroke(width = 9f)
        )
    }

    // Heavy rain
    for ((initialX, initialY) in drops) {
        val y = ((initialY + rainProgress * 1.5f) % 1.0f) * size.height
        val x = (initialX * size.width) - (y * 0.25f)
        drawLine(
            color = Color(0xBBBAE6FD),
            start = Offset(x, y),
            end = Offset(x - 8f, y + 34f),
            strokeWidth = 2.5f
        )
    }
}

private fun DrawScope.drawSnowySky(
    snowProgress: Float,
    flakes: List<Triple<Float, Float, Float>>
) {
    val topColor = Color(0xFF1E3A5F)
    val midColor = Color(0xFF3B597F)
    val bottomColor = Color(0xFF6B8CAE)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, bottomColor)
        )
    )

    // Drifting flakes
    for ((initialX, initialY, radius) in flakes) {
        val y = ((initialY + snowProgress) % 1.0f) * size.height
        val drift = sin((y / size.height) * 6.28f * 2) * 18f
        val x = (initialX * size.width) + drift

        drawCircle(
            color = Color(0xDDFFFFFF),
            radius = radius,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawFoggySky(isDay: Boolean, fogProgress: Float) {
    val topColor = if (isDay) Color(0xFF64748B) else Color(0xFF1E293B)
    val midColor = if (isDay) Color(0xFF94A3B8) else Color(0xFF334155)
    val bottomColor = if (isDay) Color(0xFFCBD5E1) else Color(0xFF475569)

    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(topColor, midColor, bottomColor)
        )
    )

    // Soft fog bands drifting horizontally
    val band1Y = size.height * 0.28f
    val band1X = (fogProgress * 60f) - 30f
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0x00FFFFFF), Color(0x44FFFFFF), Color(0x00FFFFFF)),
            startX = band1X,
            endX = band1X + size.width
        ),
        topLeft = Offset(0f, band1Y),
        size = Size(size.width, size.height * 0.18f)
    )

    val band2Y = size.height * 0.52f
    val band2X = -(fogProgress * 80f) + 40f
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0x00FFFFFF), Color(0x55FFFFFF), Color(0x00FFFFFF)),
            startX = band2X,
            endX = band2X + size.width
        ),
        topLeft = Offset(0f, band2Y),
        size = Size(size.width, size.height * 0.24f)
    )
}

private fun DrawScope.drawSoftCloud(
    offset: Offset,
    scale: Float,
    alpha: Float,
    isDark: Boolean = false
) {
    val cloudColor = if (isDark) Color(0x551E293B) else Color(0x88FFFFFF)
    val baseR = 42f * scale

    // Multiple overlapping circles forming realistic cloud fluff
    drawCircle(
        color = cloudColor.copy(alpha = alpha),
        radius = baseR,
        center = offset
    )
    drawCircle(
        color = cloudColor.copy(alpha = alpha),
        radius = baseR * 1.35f,
        center = Offset(offset.x + baseR * 0.9f, offset.y - baseR * 0.35f)
    )
    drawCircle(
        color = cloudColor.copy(alpha = alpha),
        radius = baseR * 1.15f,
        center = Offset(offset.x + baseR * 2.0f, offset.y - baseR * 0.1f)
    )
    drawCircle(
        color = cloudColor.copy(alpha = alpha),
        radius = baseR * 0.9f,
        center = Offset(offset.x + baseR * 2.8f, offset.y + baseR * 0.2f)
    )
}
