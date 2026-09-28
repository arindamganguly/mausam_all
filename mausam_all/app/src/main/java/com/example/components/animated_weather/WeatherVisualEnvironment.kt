package com.example.components.animated_weather

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.WeatherVisualState

/**
 * Realistic Weather Visual Environment combining:
 * 1. High-fidelity cinematic photography matching the current weather state
 * 2. Lightweight, subtle atmospheric micro-animations (cloud drift, raindrops, fog, lightning)
 * 3. Soft gradient overlay ensuring text readability in both Light and Dark modes
 */
@Composable
fun WeatherVisualEnvironment(
    visualState: WeatherVisualState,
    isDay: Boolean = true,
    modifier: Modifier = Modifier
) {
    val drawableRes = when (visualState) {
        WeatherVisualState.CLEAR -> {
            if (isDay) R.drawable.weather_clear_sky else R.drawable.weather_sunset
        }
        WeatherVisualState.CLOUDY -> R.drawable.weather_cloudy
        WeatherVisualState.RAIN -> R.drawable.weather_rain
        WeatherVisualState.THUNDERSTORM -> R.drawable.weather_thunderstorm
        WeatherVisualState.FOG -> R.drawable.weather_fog
        WeatherVisualState.SNOW -> R.drawable.weather_fog
    }

    val pageBg = MaterialTheme.colorScheme.background

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(440.dp)
    ) {
        // 1. Realistic Photographic Environment Image
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = "Atmospheric weather environment",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Subtle Live Atmospheric Canvas Overlay (Soft clouds, rain streaks, fog)
        Box(
            modifier = Modifier
                .fillMaxSize()
        ) {
            AnimatedWeatherBackground(
                visualState = visualState,
                isDay = isDay,
                modifier = Modifier.fillMaxSize()
            )
        }

        // 3. Subtle Gradient Scrim:
        // Top: slight gradient for status bar / top bar contrast
        // Bottom: smooth seamless fade into the page background color
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            pageBg.copy(alpha = 0.45f),
                            Color.Transparent,
                            pageBg.copy(alpha = 0.35f),
                            pageBg.copy(alpha = 0.85f),
                            pageBg
                        ),
                        startY = 0f,
                        endY = 1200f
                    )
                )
        )
    }
}
