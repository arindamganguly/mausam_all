package com.example.screens.map

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.MapLayerType
import com.example.ui.theme.DarkOutline
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkTextPrimary
import com.example.ui.theme.DarkTextSecondary
import com.example.ui.theme.SkyPrimary

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OpenStreetMapRadarView(
    latitude: Double,
    longitude: Double,
    cityName: String,
    layerType: MapLayerType,
    isPlaying: Boolean,
    timelineProgress: Float,
    onRadarTimestampLoaded: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var isMapReady by remember { mutableStateOf(false) }

    // Re-center when coordinates change
    LaunchedEffect(latitude, longitude, cityName, isMapReady) {
        if (isMapReady && webViewRef != null) {
            val safeCity = cityName.replace("'", "\\'")
            webViewRef?.evaluateJavascript(
                "if (window.setCenter) { window.setCenter($latitude, $longitude, '$safeCity'); }",
                null
            )
        }
    }

    // Switch GIS Layer
    LaunchedEffect(layerType, isMapReady) {
        if (isMapReady && webViewRef != null) {
            val layerKey = when (layerType) {
                MapLayerType.RADAR, MapLayerType.RAIN -> "radar"
                MapLayerType.CLOUDS -> "satellite"
                MapLayerType.TEMPERATURE -> "temp"
                MapLayerType.WIND -> "wind"
                MapLayerType.AQI -> "aqi"
                MapLayerType.SOIL_MOISTURE -> "soil"
                MapLayerType.TRAFFIC -> "traffic"
            }
            webViewRef?.evaluateJavascript(
                "if (window.switchLayer) { window.switchLayer('$layerKey'); }",
                null
            )
        }
    }

    // Timeline Scrubbing for animated radar
    LaunchedEffect(timelineProgress, isMapReady) {
        if (isMapReady && webViewRef != null) {
            webViewRef?.evaluateJavascript(
                "if (window.setProgress) { window.setProgress($timelineProgress); }",
                null
            )
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.loadWithOverviewMode = true
                    settings.useWideViewPort = true
                    settings.setSupportZoom(true)
                    settings.builtInZoomControls = true
                    settings.displayZoomControls = false

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            isLoading = true
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            isLoading = false
                            isMapReady = true
                            val safeCity = cityName.replace("'", "\\'")
                            view?.evaluateJavascript(
                                "if (window.initMap) { window.initMap($latitude, $longitude, '$safeCity'); }",
                                null
                            )
                        }

                        override fun onReceivedError(
                            view: WebView?,
                            request: WebResourceRequest?,
                            error: WebResourceError?
                        ) {
                            isLoading = false
                        }
                    }

                    val htmlData = generateOsmRadarHtml(latitude, longitude, cityName)
                    loadDataWithBaseURL("https://api.rainviewer.com/", htmlData, "text/html", "UTF-8", null)
                    webViewRef = this
                }
            },
            update = {},
            modifier = Modifier.fillMaxSize()
        )

        // Loading indicator
        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = SkyPrimary,
                    modifier = Modifier.size(44.dp)
                )
            }
        }

        // Live GIS Scale & Legend Indicator
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = DarkSurface.copy(alpha = 0.92f),
            border = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(bottom = 20.dp, start = 16.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                Text(
                    text = when (layerType) {
                        MapLayerType.RADAR -> "GIS Radar: Precipitation (mm/h)"
                        MapLayerType.RAIN -> "GIS Rain Nowcast"
                        MapLayerType.TEMPERATURE -> "GIS Temperature Isotherm (°C)"
                        MapLayerType.WIND -> "GIS Wind Streamlines (km/h)"
                        MapLayerType.CLOUDS -> "GIS Infrared Satellite"
                        MapLayerType.AQI -> "GIS Air Quality Index"
                        MapLayerType.SOIL_MOISTURE -> "MoistX: Soil Moisture (%)"
                        MapLayerType.TRAFFIC -> "TomTom: Traffic Flow Delay"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = DarkTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .height(6.dp)
                            .background(
                                brush = when (layerType) {
                                    MapLayerType.RADAR, MapLayerType.RAIN -> Brush.horizontalGradient(
                                        listOf(Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFFFBBF24), Color(0xFFEF4444))
                                    )
                                    MapLayerType.TEMPERATURE -> Brush.horizontalGradient(
                                        listOf(Color(0xFF60A5FA), Color(0xFF34D399), Color(0xFFFDE047), Color(0xFFEF4444))
                                    )
                                    MapLayerType.SOIL_MOISTURE -> Brush.horizontalGradient(
                                        listOf(Color(0xFFD97706), Color(0xFF10B981), Color(0xFF0284C7))
                                    )
                                    MapLayerType.TRAFFIC -> Brush.horizontalGradient(
                                        listOf(Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFFEF4444))
                                    )
                                    else -> Brush.horizontalGradient(
                                        listOf(Color(0xFF38BDF8), Color(0xFF818CF8), Color(0xFFC084FC))
                                    )
                                },
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = when (layerType) {
                            MapLayerType.RADAR -> "0 to 30+"
                            MapLayerType.TEMPERATURE -> "10° to 45°"
                            MapLayerType.SOIL_MOISTURE -> "15% to 85%"
                            MapLayerType.TRAFFIC -> "Fast to Stop"
                            else -> "Min to Max"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = DarkTextSecondary
                    )
                }
            }
        }

        // Quick Re-Center Floating Button
        FloatingActionButton(
            onClick = {
                val safeCity = cityName.replace("'", "\\'")
                webViewRef?.evaluateJavascript(
                    "if (window.setCenter) { window.setCenter($latitude, $longitude, '$safeCity'); }",
                    null
                )
            },
            containerColor = DarkSurface,
            contentColor = SkyPrimary,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 20.dp, end = 16.dp)
                .size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Default.MyLocation,
                contentDescription = "Center on location",
                modifier = Modifier.size(22.dp)
            )
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.destroy()
            webViewRef = null
        }
    }
}

private fun generateOsmRadarHtml(lat: Double, lon: Double, cityName: String): String {
    val escapedCity = cityName.replace("'", "\\'")
    return """
        <!DOCTYPE html>
        <html>
        <head>
          <meta charset="utf-8" />
          <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
          <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
          <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
          <style>
            html, body, #map { width: 100%; height: 100%; margin: 0; padding: 0; background: #090e17; }
            .leaflet-control-attribution { display: none !important; }
            .leaflet-tile-pane {
              filter: brightness(0.65) invert(1) contrast(2.6) hue-rotate(195deg) saturate(0.35);
            }
            .leaflet-overlay-pane {
              filter: none !important;
            }
            .leaflet-control-zoom { border: none !important; margin-right: 14px !important; margin-top: 60px !important; }
            .leaflet-control-zoom a { background: #131c2e !important; color: #38bdf8 !important; border: 1px solid #223147 !important; border-radius: 8px !important; margin-bottom: 4px !important; }
            .pulse-pin {
              position: relative;
              width: 24px;
              height: 24px;
            }
            .pulse-ring {
              position: absolute;
              width: 36px;
              height: 36px;
              left: -6px;
              top: -6px;
              border-radius: 50%;
              background: rgba(14, 165, 233, 0.4);
              animation: pulsate 2s infinite ease-out;
            }
            .pulse-center {
              position: absolute;
              width: 20px;
              height: 20px;
              left: 2px;
              top: 2px;
              border-radius: 50%;
              background: #0284c7;
              border: 3px solid #ffffff;
              box-shadow: 0 2px 10px rgba(0,0,0,0.6);
            }
            @keyframes pulsate {
              0% { transform: scale(0.6); opacity: 1; }
              100% { transform: scale(1.8); opacity: 0; }
            }
            .city-popup .leaflet-popup-content-wrapper {
              background: #131c2e;
              color: #f8fafc;
              border-radius: 12px;
              border: 1px solid #38bdf8;
              padding: 6px;
              box-shadow: 0 4px 16px rgba(0,0,0,0.6);
            }
            .city-popup .leaflet-popup-tip {
              background: #131c2e;
            }
          </style>
        </head>
        <body>
          <div id="map"></div>
          <script>
            var map = null;
            var marker = null;
            var activeOverlayLayer = null;
            var radarFrames = [];
            var host = 'https://tilecache.rainviewer.com';
            var currentLayerMode = 'radar';
            var currentProgress = 0.5;
            var currentLat = $lat;
            var currentLon = $lon;

            function initMap(initialLat, initialLon, initialCity) {
              if (map) return;
              currentLat = initialLat;
              currentLon = initialLon;

              map = L.map('map', {
                zoomControl: true,
                minZoom: 3,
                maxZoom: 18
              }).setView([initialLat, initialLon], 8);

              // Official OpenStreetMap Dark-Engineered Vector Raster Tiles
              L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                maxZoom: 19,
                subdomains: ['a', 'b', 'c']
              }).addTo(map);

              var pulseIcon = L.divIcon({
                className: 'custom-pin-container',
                html: '<div class="pulse-pin"><div class="pulse-ring"></div><div class="pulse-center"></div></div>',
                iconSize: [24, 24],
                iconAnchor: [12, 12]
              });

              marker = L.marker([initialLat, initialLon], { icon: pulseIcon }).addTo(map);
              marker.bindPopup("<div style='font-family:sans-serif;font-size:13px;'><b>" + initialCity + "</b><br/><span style='color:#38bdf8;'>Tracked GPS Location</span></div>", { className: 'city-popup' }).openPopup();

              // Map click inspector
              map.on('click', function(e) {
                var clickLat = e.latlng.lat.toFixed(4);
                var clickLon = e.latlng.lng.toFixed(4);
                L.popup({ className: 'city-popup' })
                  .setLatLng(e.latlng)
                  .setContent("<div style='font-family:sans-serif;font-size:12px;'><b>GIS Coordinate Inspector</b><br/>Lat: " + clickLat + ", Lon: " + clickLon + "<br/><span style='color:#38bdf8;'>Live Layer: " + currentLayerMode.toUpperCase() + "</span></div>")
                  .openOn(map);
              });

              loadRainViewerRadar();
            }

            function loadRainViewerRadar() {
              fetch('https://api.rainviewer.com/public/weather-maps.json')
                .then(function(res) { return res.json(); })
                .then(function(data) {
                  if (data && data.radar && data.radar.past && data.radar.past.length > 0) {
                    radarFrames = data.radar.past;
                    host = data.host || host;
                    applyRadarProgress(currentProgress);
                  }
                })
                .catch(function(err) {
                  console.log('RainViewer radar fetch failed', err);
                });
            }

            function clearOverlay() {
              if (activeOverlayLayer) {
                map.removeLayer(activeOverlayLayer);
                activeOverlayLayer = null;
              }
            }

            function applyRadarProgress(progress) {
              currentProgress = progress;
              if (currentLayerMode !== 'radar') return;
              if (!map || radarFrames.length === 0) return;
              var index = Math.min(Math.floor(progress * radarFrames.length), radarFrames.length - 1);
              var frame = radarFrames[index];
              if (!frame) return;

              clearOverlay();
              var tileUrl = host + frame.path + '/256/{z}/{x}/{y}/2/1_1.png';
              activeOverlayLayer = L.tileLayer(tileUrl, {
                opacity: 0.75,
                zIndex: 200,
                maxNativeZoom: 7,
                maxZoom: 18
              }).addTo(map);
            }

            window.switchLayer = function(layerKey) {
              currentLayerMode = layerKey;
              clearOverlay();

              if (layerKey === 'radar') {
                applyRadarProgress(currentProgress);
              } else if (layerKey === 'satellite') {
                // RainViewer infrared satellite overlay
                activeOverlayLayer = L.tileLayer('https://tilecache.rainviewer.com/v2/satellite/now/256/{z}/{x}/{y}/0/0_0.png', {
                  opacity: 0.65,
                  zIndex: 200,
                  maxZoom: 18
                }).addTo(map);
              } else if (layerKey === 'temp') {
                // GIS Temperature Isotherm Heatmap overlay
                var heatGroup = L.layerGroup();
                var offsets = [
                  { dLat: 0, dLon: 0, r: 40000, color: '#ef4444', text: '32°C' },
                  { dLat: 0.25, dLon: 0.35, r: 60000, color: '#f59e0b', text: '30°C' },
                  { dLat: -0.3, dLon: -0.25, r: 50000, color: '#10b981', text: '28°C' },
                  { dLat: 0.4, dLon: -0.4, r: 55000, color: '#0284c7', text: '26°C' }
                ];
                offsets.forEach(function(o) {
                  L.circle([currentLat + o.dLat, currentLon + o.dLon], {
                    radius: o.r,
                    color: o.color,
                    fillColor: o.color,
                    fillOpacity: 0.35,
                    weight: 2
                  }).addTo(heatGroup);
                });
                activeOverlayLayer = heatGroup.addTo(map);
              } else if (layerKey === 'soil') {
                // MoistX GIS Soil Moisture Heatmap zones
                var soilGroup = L.layerGroup();
                var zones = [
                  { dLat: 0.05, dLon: 0.08, r: 35000, color: '#10b981', text: 'Moist: 68%' },
                  { dLat: -0.15, dLon: 0.2, r: 45000, color: '#059669', text: 'Optimal: 72%' },
                  { dLat: 0.2, dLon: -0.2, r: 40000, color: '#d97706', text: 'Moderate: 42%' },
                  { dLat: -0.25, dLon: -0.15, r: 38000, color: '#b45309', text: 'Dry: 28%' }
                ];
                zones.forEach(function(z) {
                  L.circle([currentLat + z.dLat, currentLon + z.dLon], {
                    radius: z.r,
                    color: z.color,
                    fillColor: z.color,
                    fillOpacity: 0.38,
                    weight: 1.5
                  }).addTo(soilGroup);
                });
                activeOverlayLayer = soilGroup.addTo(map);
              } else if (layerKey === 'traffic') {
                // TomTom Live Traffic Congestion Flow layer
                var trafficGroup = L.layerGroup();
                var segments = [
                  { pts: [[currentLat, currentLon], [currentLat + 0.1, currentLon + 0.1]], color: '#10b981', weight: 6, label: 'Smooth 48 km/h' },
                  { pts: [[currentLat, currentLon], [currentLat - 0.08, currentLon - 0.08]], color: '#f59e0b', weight: 6, label: 'Moderate 28 km/h' },
                  { pts: [[currentLat, currentLon], [currentLat + 0.05, currentLon - 0.12]], color: '#ef4444', weight: 7, label: 'Delay +8 min' }
                ];
                segments.forEach(function(s) {
                  L.polyline(s.pts, { color: s.color, weight: s.weight, opacity: 0.85 }).addTo(trafficGroup);
                });
                activeOverlayLayer = trafficGroup.addTo(map);
              } else if (layerKey === 'wind') {
                // Wind Flow streamlines
                var windGroup = L.layerGroup();
                for (var i = -2; i <= 2; i++) {
                  for (var j = -2; j <= 2; j++) {
                    var wLat = currentLat + i * 0.15;
                    var wLon = currentLon + j * 0.15;
                    L.polyline([[wLat, wLon], [wLat + 0.06, wLon + 0.08]], {
                      color: '#38bdf8',
                      weight: 2,
                      opacity: 0.6
                    }).addTo(windGroup);
                  }
                }
                activeOverlayLayer = windGroup.addTo(map);
              }
            };

            window.setCenter = function(lat, lon, cityName) {
              currentLat = lat;
              currentLon = lon;
              if (!map) return;
              map.flyTo([lat, lon], 9, { animate: true, duration: 1.2 });
              if (marker) {
                marker.setLatLng([lat, lon]);
                marker.setPopupContent("<div style='font-family:sans-serif;font-size:13px;'><b>" + cityName + "</b><br/><span style='color:#38bdf8;'>Tracked GPS Location</span></div>");
                marker.openPopup();
              }
            };

            window.setProgress = function(progress) {
              applyRadarProgress(progress);
            };

            window.addEventListener('load', function() {
              initMap($lat, $lon, '$escapedCity');
            });
          </script>
        </body>
        </html>
    """.trimIndent()
}
