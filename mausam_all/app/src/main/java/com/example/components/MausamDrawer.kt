package com.example.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.navigation.MausamScreen
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkySecondary

@Composable
fun MausamDrawerContent(
    currentRoute: String,
    currentLocationName: String,
    unreadNotifications: Int,
    onNavigateTo: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    ModalDrawerSheet(
        modifier = modifier.width(320.dp),
        drawerShape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
        drawerContainerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                MaterialTheme.colorScheme.surface
                            )
                        )
                    )
                    .statusBarsPadding()
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.WbSunny,
                                    contentDescription = "Mausam Sun",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "MAUSAM",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Weather, Personalized for You",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOn,
                                contentDescription = "Location",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentLocationName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // MAIN SECTION
            DrawerSectionHeader("MAIN")
            DrawerItem(
                label = "Home",
                icon = Icons.Default.Home,
                selected = currentRoute == MausamScreen.Home.route,
                onClick = { onNavigateTo(MausamScreen.Home.route) }
            )
            DrawerItem(
                label = "MAUSAM AI",
                icon = Icons.Default.AutoAwesome,
                selected = currentRoute == MausamScreen.Chat.route,
                onClick = { onNavigateTo(MausamScreen.Chat.route) }
            )
            DrawerItem(
                label = "Forecast",
                icon = Icons.Default.Cloud,
                selected = currentRoute == MausamScreen.Forecast.route,
                onClick = { onNavigateTo(MausamScreen.Forecast.route) }
            )
            DrawerItem(
                label = "Weather Map",
                icon = Icons.Default.Map,
                selected = currentRoute == MausamScreen.WeatherMap.route,
                onClick = { onNavigateTo(MausamScreen.WeatherMap.route) }
            )
            DrawerItem(
                label = "Alerts",
                icon = Icons.Default.Warning,
                selected = currentRoute == MausamScreen.Alerts.route,
                onClick = { onNavigateTo(MausamScreen.Alerts.route) }
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // PERSONAL SECTION
            DrawerSectionHeader("PERSONAL")
            DrawerItem(
                label = "Basic Info",
                icon = Icons.Default.Person,
                selected = currentRoute == MausamScreen.BasicInfo.route,
                onClick = { onNavigateTo(MausamScreen.BasicInfo.route) }
            )
            DrawerItem(
                label = "My Interests",
                icon = Icons.Default.Tune,
                selected = currentRoute == MausamScreen.Personalization.route,
                onClick = { onNavigateTo(MausamScreen.Personalization.route) }
            )
            DrawerItem(
                label = "Important Dates",
                icon = Icons.Default.CalendarMonth,
                selected = currentRoute == MausamScreen.ImportantDates.route,
                onClick = { onNavigateTo(MausamScreen.ImportantDates.route) }
            )
            DrawerItem(
                label = "Saved Locations",
                icon = Icons.Default.LocationOn,
                selected = currentRoute == MausamScreen.SavedLocations.route,
                onClick = { onNavigateTo(MausamScreen.SavedLocations.route) }
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // TOOLS SECTION
            DrawerSectionHeader("TOOLS")
            DrawerItem(
                label = "Air Quality",
                icon = Icons.Default.Air,
                selected = currentRoute == MausamScreen.Aqi.route,
                onClick = { onNavigateTo(MausamScreen.Aqi.route) }
            )
            DrawerItem(
                label = "Radar",
                icon = Icons.Default.Radar,
                selected = currentRoute == MausamScreen.Radar.route,
                onClick = { onNavigateTo(MausamScreen.Radar.route) }
            )
            DrawerItem(
                label = "Crowd Source",
                icon = Icons.Default.Groups,
                selected = currentRoute == MausamScreen.CrowdSource.route,
                onClick = { onNavigateTo(MausamScreen.CrowdSource.route) }
            )

            HorizontalDivider(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // SETTINGS SECTION
            DrawerSectionHeader("SETTINGS")
            DrawerItem(
                label = "Notifications",
                icon = Icons.Default.Notifications,
                selected = currentRoute == MausamScreen.Notifications.route,
                badgeCount = unreadNotifications,
                onClick = { onNavigateTo(MausamScreen.Notifications.route) }
            )
            DrawerItem(
                label = "Language",
                icon = Icons.Default.Language,
                selected = currentRoute == MausamScreen.Language.route,
                onClick = { onNavigateTo(MausamScreen.Language.route) }
            )
            DrawerItem(
                label = "Profile & Settings",
                icon = Icons.Default.Settings,
                selected = currentRoute == MausamScreen.Profile.route,
                onClick = { onNavigateTo(MausamScreen.Profile.route) }
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun DrawerSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 28.dp, top = 8.dp, bottom = 4.dp)
    )
}

@Composable
private fun DrawerItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    badgeCount: Int = 0,
    onClick: () -> Unit
) {
    NavigationDrawerItem(
        label = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                    )
                )
                if (badgeCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (badgeCount > 99) "99+" else "$badgeCount",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        },
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        selected = selected,
        onClick = onClick,
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unselectedContainerColor = Color.Transparent,
            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
            unselectedTextColor = MaterialTheme.colorScheme.onSurface,
            selectedIconColor = MaterialTheme.colorScheme.primary,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    )
}
