package com.example.screens.profile

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.components.MausamScreenTopBar
import com.example.model.UserProfile
import com.example.screens.onboarding.getPersonaIcon
import com.example.ui.theme.SemanticGreen
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyTertiary
import com.example.utils.IndianLocations

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicInfoScreen(
    profile: UserProfile,
    onSaveProfile: (name: String, emailOrPhone: String, occupation: String, gender: String, state: String, district: String) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember(profile) { mutableStateOf(profile.name) }
    var emailOrPhone by remember(profile) { mutableStateOf(profile.emailOrPhone) }
    var occupation by remember(profile) { mutableStateOf(profile.occupation) }
    var gender by remember(profile) { mutableStateOf(profile.gender) }
    var selectedState by remember(profile) { mutableStateOf(profile.state) }
    var selectedDistrict by remember(profile) { mutableStateOf(profile.district) }

    var isSaved by remember { mutableStateOf(false) }

    val occupationList = listOf("Working Professional", "Student", "Farmer / Agri", "Business / Trader", "Homemaker", "Athlete / Runner", "Freelancer", "Retired", "Other")
    val genderList = listOf("Male", "Female", "Non-Binary", "Prefer not to say")

    var occupationDropdown by remember { mutableStateOf(false) }
    var genderDropdown by remember { mutableStateOf(false) }
    var stateDropdown by remember { mutableStateOf(false) }
    var districtDropdown by remember { mutableStateOf(false) }

    val districtList = remember(selectedState) {
        IndianLocations.getDistrictsForState(selectedState)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        MausamScreenTopBar(
            title = "Basic Information",
            onBackClick = onBackClick
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = "Personalize your profile",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Your location and routine help Mausam deliver hyper-targeted forecasts.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Name
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Full Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Email or Phone
            item {
                OutlinedTextField(
                    value = emailOrPhone,
                    onValueChange = { emailOrPhone = it },
                    label = { Text("Email or Phone") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Occupation Dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = occupationDropdown,
                    onExpandedChange = { occupationDropdown = it }
                ) {
                    OutlinedTextField(
                        value = occupation,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Occupation / Routine") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = occupationDropdown) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = occupationDropdown,
                        onDismissRequest = { occupationDropdown = false }
                    ) {
                        occupationList.forEach { occ ->
                            DropdownMenuItem(
                                text = { Text(occ) },
                                onClick = {
                                    occupation = occ
                                    occupationDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            // Gender Dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = genderDropdown,
                    onExpandedChange = { genderDropdown = it }
                ) {
                    OutlinedTextField(
                        value = gender,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Gender") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderDropdown) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = genderDropdown,
                        onDismissRequest = { genderDropdown = false }
                    ) {
                        genderList.forEach { g ->
                            DropdownMenuItem(
                                text = { Text(g) },
                                onClick = {
                                    gender = g
                                    genderDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            // State Dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = stateDropdown,
                    onExpandedChange = { stateDropdown = it }
                ) {
                    OutlinedTextField(
                        value = selectedState,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("State") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = stateDropdown) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = stateDropdown,
                        onDismissRequest = { stateDropdown = false }
                    ) {
                        IndianLocations.INDIAN_STATES.forEach { st ->
                            DropdownMenuItem(
                                text = { Text(st) },
                                onClick = {
                                    selectedState = st
                                    selectedDistrict = IndianLocations.getDistrictsForState(st).firstOrNull() ?: ""
                                    stateDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            // Dynamic District Dropdown
            item {
                ExposedDropdownMenuBox(
                    expanded = districtDropdown,
                    onExpandedChange = { districtDropdown = it }
                ) {
                    OutlinedTextField(
                        value = selectedDistrict,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("District") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = districtDropdown) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = districtDropdown,
                        onDismissRequest = { districtDropdown = false }
                    ) {
                        districtList.forEach { dist ->
                            DropdownMenuItem(
                                text = { Text(dist) },
                                onClick = {
                                    selectedDistrict = dist
                                    districtDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            if (isSaved) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFDCFCE7),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Saved",
                                tint = SemanticGreen,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Profile information updated successfully!",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                color = SemanticGreen
                            )
                        }
                    }
                }
            }
        }

        Box(modifier = Modifier.padding(16.dp)) {
            Button(
                onClick = {
                    onSaveProfile(name, emailOrPhone, occupation, gender, selectedState, selectedDistrict)
                    isSaved = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
            ) {
                Text(
                    text = "Save Profile",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    profile: UserProfile,
    onNavigateToBasicInfo: () -> Unit,
    onNavigateToInterests: () -> Unit,
    onNavigateToSavedLocations: () -> Unit,
    onNavigateToImportantDates: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        MausamScreenTopBar(
            title = "Profile & Settings",
            onBackClick = onBackClick
        )

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Profile Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SkyLight,
                            modifier = Modifier.size(72.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = profile.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Text(
                            text = "${profile.district}, ${profile.state} • ${profile.occupation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Active interests badges
                        Row(
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            profile.selectedPersonas.take(3).forEach { p ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = SkyLight,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = getPersonaIcon(p),
                                            contentDescription = p.title,
                                            tint = SkyPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = p.title,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                            color = SkyTertiary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick Links Section
            item {
                Text(
                    text = "Personal Preferences",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        ProfileMenuRow(
                            icon = Icons.Default.Person,
                            title = "Basic Info",
                            subtitle = "${profile.name}, ${profile.district}",
                            onClick = onNavigateToBasicInfo
                        )
                        ProfileMenuRow(
                            icon = Icons.Default.Tune,
                            title = "My Interests & Personas",
                            subtitle = "${profile.selectedPersonas.size} personas active",
                            onClick = onNavigateToInterests
                        )
                        ProfileMenuRow(
                            icon = Icons.Default.LocationOn,
                            title = "Saved Locations",
                            subtitle = "Manage favorite cities",
                            onClick = onNavigateToSavedLocations
                        )
                        ProfileMenuRow(
                            icon = Icons.Default.CalendarMonth,
                            title = "Important Dates",
                            subtitle = "Occasions & event forecasts",
                            onClick = onNavigateToImportantDates
                        )
                        ProfileMenuRow(
                            icon = Icons.Default.Language,
                            title = "App Language",
                            subtitle = profile.appLanguage.uppercase(),
                            onClick = onNavigateToLanguage
                        )
                        ProfileMenuRow(
                            icon = Icons.Default.Settings,
                            title = "App Settings",
                            subtitle = "Units, Dark Mode & Cache",
                            onClick = onNavigateToSettings
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = CircleShape,
                color = SkyLight,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = SkyPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = "Open",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}
