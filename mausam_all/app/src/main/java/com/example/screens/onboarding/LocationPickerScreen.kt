package com.example.screens.onboarding

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.MausamScreenTopBar
import com.example.data.remote.NominatimApiService
import com.example.data.remote.createDefaultNominatimService
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.utils.IndianLocations
import com.example.utils.LocationGeoItem
import com.example.utils.LocationTracker
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LocationPickerScreen(
    onLocationSelected: (cityName: String, stateName: String, lat: Double, lon: Double) -> Unit,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val locationTracker = remember { LocationTracker(context) }
    val nominatimService = remember { createDefaultNominatimService() }

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var isLocating by remember { mutableStateOf(false) }
    var locatingStatusText by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<LocationGeoItem>>(IndianLocations.searchLocations("")) }

    // Live Nominatim Search with debounce
    LaunchedEffect(searchQuery) {
        val query = searchQuery.trim()
        if (query.isBlank()) {
            searchResults = IndianLocations.searchLocations("")
            isSearching = false
        } else {
            isSearching = true
            delay(350) // Debounce
            try {
                val remoteItems = nominatimService.searchLocations(query, limit = 10)
                if (remoteItems.isNotEmpty()) {
                    val mapped = remoteItems.mapNotNull { dto ->
                        val lat = dto.lat?.toDoubleOrNull() ?: return@mapNotNull null
                        val lon = dto.lon?.toDoubleOrNull() ?: return@mapNotNull null
                        val addr = dto.address
                        val city = addr?.city
                            ?: addr?.town
                            ?: addr?.village
                            ?: addr?.municipality
                            ?: addr?.suburb
                            ?: dto.name?.ifBlank { query }
                            ?: query
                        val state = addr?.state ?: addr?.stateDistrict ?: addr?.country ?: "India"
                        val district = addr?.suburb ?: addr?.neighbourhood ?: addr?.stateDistrict ?: addr?.county ?: ""
                        val country = addr?.country ?: "India"

                        LocationGeoItem(
                            city = city,
                            district = district,
                            state = state,
                            country = country,
                            latitude = lat,
                            longitude = lon,
                            defaultTemp = 30,
                            condition = "Pleasant"
                        )
                    }.distinctBy { "${it.city}_${it.state}_${it.latitude}_${it.longitude}" }

                    searchResults = if (mapped.isNotEmpty()) mapped else IndianLocations.searchLocations(query)
                } else {
                    searchResults = IndianLocations.searchLocations(query)
                }
            } catch (e: Exception) {
                searchResults = IndianLocations.searchLocations(query)
            } finally {
                isSearching = false
            }
        }
    }

    val requestPermissionAndLocate = {
        scope.launch {
            isLocating = true
            locatingStatusText = "Acquiring GPS / Network location..."
            try {
                val tracked = locationTracker.getCurrentLocation()
                locatingStatusText = "Found: ${tracked.cityName}"
                delay(300)
                onLocationSelected(tracked.cityName, tracked.stateName, tracked.latitude, tracked.longitude)
            } catch (e: Exception) {
                onLocationSelected("Kolkata", "West Bengal", 22.5726, 88.3639)
            } finally {
                isLocating = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        // Proceed with location tracking whether permission is granted or not (fallback to IP tracer)
        requestPermissionAndLocate()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        if (onBackClick != null) {
            MausamScreenTopBar(
                title = "Select Location",
                onBackClick = onBackClick
            )
        } else {
            Spacer(modifier = Modifier.statusBarsPadding())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            if (onBackClick == null) {
                Text(
                    text = "Your Location",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Choose your city or search any district across India or worldwide with OpenStreetMap precision.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(18.dp))
            } else {
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Current Location button (GPS & W3C Geolocation tracer)
            Button(
                onClick = {
                    if (locationTracker.hasLocationPermission()) {
                        requestPermissionAndLocate()
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                enabled = !isLocating,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyLight)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (isLocating) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = SkyPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = locatingStatusText.ifBlank { "Tracking Location..." },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SkyPrimary
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.GpsFixed,
                            contentDescription = "Current GPS Location",
                            tint = SkyPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Track My Exact GPS Location",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = SkyPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Search Bar (OpenStreetMap Nominatim)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search any city, town, or district...") },
                leadingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = SkyPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                trailingIcon = {
                    if (searchQuery.isNotBlank()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = if (searchQuery.isBlank()) "Popular Locations" else "Search Results (${searchResults.size})",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(searchResults) { item ->
                    LocationResultCard(
                        item = item,
                        onClick = {
                            onLocationSelected(item.city, item.state, item.latitude, item.longitude)
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun LocationResultCard(
    item: LocationGeoItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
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
                Surface(
                    shape = CircleShape,
                    color = SkyLight,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = item.city,
                            tint = SkyPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = item.city,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${item.district}, ${item.state}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = "${item.defaultTemp}°C",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
