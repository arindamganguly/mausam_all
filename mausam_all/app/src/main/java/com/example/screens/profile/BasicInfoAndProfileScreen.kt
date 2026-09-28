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
import com.example.model.GENDERS_LIST
import com.example.model.OCCUPATIONS_LIST
import com.example.model.UserProfile
import com.example.screens.onboarding.getPersonaIcon
import com.example.ui.theme.SemanticGreen
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SkyPrimary
import com.example.ui.theme.SkyTertiary
import com.example.utils.IndianLocations

import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.example.viewmodel.OtpState
import com.example.viewmodel.PhoneAuthState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicInfoScreen(
    profile: UserProfile,
    onSaveProfile: (name: String, emailOrPhone: String, occupation: String, gender: String, state: String, district: String) -> Unit,
    onBackClick: () -> Unit,
    onGoogleSignIn: () -> Unit = {},
    otpState: OtpState = OtpState(),
    onSendOtp: (email: String, name: String, state: String, district: String, serviceId: String?, templateId: String?, publicKey: String?) -> Unit = { _, _, _, _, _, _, _ -> },
    onVerifyOtp: (String) -> Boolean = { true },
    authLoading: Boolean = false,
    authMessage: String? = null,
    phoneAuthState: PhoneAuthState = PhoneAuthState(),
    onSendPhoneSmsOtp: (android.app.Activity, String) -> Unit = { _, _ -> },
    onResendPhoneSmsOtp: (android.app.Activity) -> Unit = { _ -> },
    onVerifyPhoneSmsOtp: (String) -> Unit = { _ -> },
    onSendFast2SmsOtp: (phoneNumber: String, apiKey: String?) -> Unit = { _, _ -> },
    onVerifyFast2SmsOtp: (String) -> Boolean = { true },
    modifier: Modifier = Modifier
) {
    var name by remember(profile) { mutableStateOf(profile.name) }
    var emailOrPhone by remember(profile) { mutableStateOf(profile.emailOrPhone) }
    var occupation by remember(profile) { mutableStateOf(profile.occupation) }
    var gender by remember(profile) { mutableStateOf(profile.gender) }
    var selectedState by remember(profile) { mutableStateOf(profile.state) }
    var selectedDistrict by remember(profile) { mutableStateOf(profile.district) }

    var inputOtp by remember { mutableStateOf("") }
    var otpErrorMsg by remember { mutableStateOf<String?>(null) }
    var isSaved by remember { mutableStateOf(false) }

    var showApiCredentials by remember { mutableStateOf(false) }
    var customServiceId by remember { mutableStateOf("") }
    var customTemplateId by remember { mutableStateOf("") }
    var customPublicKey by remember { mutableStateOf("") }

    val occupationList = OCCUPATIONS_LIST
    val genderList = GENDERS_LIST

    var occupationDropdown by remember { mutableStateOf(false) }
    var genderDropdown by remember { mutableStateOf(false) }
    var stateDropdown by remember { mutableStateOf(false) }
    var districtDropdown by remember { mutableStateOf(false) }

    val districtList = remember(selectedState) {
        IndianLocations.getDistrictsForState(selectedState)
    }

    androidx.compose.runtime.LaunchedEffect(phoneAuthState.isVerified, phoneAuthState.phoneNumber) {
        if (phoneAuthState.isVerified && phoneAuthState.phoneNumber.isNotBlank()) {
            emailOrPhone = phoneAuthState.phoneNumber
        }
    }

    androidx.compose.runtime.LaunchedEffect(otpState.isVerified, otpState.targetEmail) {
        if (otpState.isVerified && otpState.targetEmail.isNotBlank()) {
            emailOrPhone = otpState.targetEmail
        }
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
            // Google Sign-In Card & Profile Header
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = SkyLight,
                            modifier = Modifier.size(76.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                if (profile.photoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = profile.photoUrl,
                                        contentDescription = "Profile Photo",
                                        modifier = Modifier
                                            .size(76.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profile",
                                        tint = SkyPrimary,
                                        modifier = Modifier.size(42.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        if (profile.isGoogleSignedIn) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFE0F2FE)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = "Verified",
                                        tint = SkyPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Google Sign-In Active (${profile.firebaseUid.take(8)}...)",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = SkyPrimary
                                    )
                                }
                            }
                        } else {
                            Button(
                                onClick = onGoogleSignIn,
                                enabled = !authLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (authLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                    } else {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Google",
                                            tint = SkyPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                    }
                                    Text(
                                        text = "Sign in with Google",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }

                        if (!authMessage.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = authMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = SkyPrimary
                            )
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Personalize your profile",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Your details are saved in Firestore and synced with Google Authentication.",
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

            // EmailJS OTP Generator Section
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Email,
                                    contentDescription = "EmailJS OTP",
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "EmailJS Gmail Verification",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (profile.isOtpVerified || otpState.isVerified) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFDCFCE7)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MarkEmailRead,
                                            contentDescription = "Verified",
                                            tint = SemanticGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Verified",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SemanticGreen
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Sends a confidential 6-digit OTP to your Gmail inbox via EmailJS API with location (${selectedDistrict}, ${selectedState}) and preferences.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Toggle EmailJS Custom API Keys Configuration
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showApiCredentials = !showApiCredentials }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "EmailJS Keys",
                                tint = SkyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showApiCredentials) "Hide EmailJS API Keys" else "Custom EmailJS Keys (Optional)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SkyPrimary
                            )
                        }

                        if (showApiCredentials) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = customServiceId,
                                onValueChange = { customServiceId = it },
                                label = { Text("Service ID (e.g. service_xxxxxx)") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = customTemplateId,
                                onValueChange = { customTemplateId = it },
                                label = { Text("Template ID (e.g. template_xxxxxx)") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedTextField(
                                value = customPublicKey,
                                onValueChange = { customPublicKey = it },
                                label = { Text("Public Key / User ID") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSendOtp(
                                        emailOrPhone,
                                        name,
                                        selectedState,
                                        selectedDistrict,
                                        customServiceId.ifBlank { null },
                                        customTemplateId.ifBlank { null },
                                        customPublicKey.ifBlank { null }
                                    )
                                },
                                enabled = !otpState.isSending && (otpState.timerSeconds == 0 || !otpState.isSent),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (otpState.isSending) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (otpState.isSent) "Resend OTP to Gmail Inbox" else "Send OTP to Gmail via EmailJS",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            if (otpState.isSent && otpState.timerSeconds > 0) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                ) {
                                    Text(
                                        text = "${otpState.timerSeconds}s",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = SkyPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        if (otpState.isSent) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF0F9FF),
                                border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MarkEmailRead,
                                            contentDescription = "Sent",
                                            tint = SkyPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "OTP Sent to Gmail Inbox (Expires in 5 min)",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SkyPrimary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "A confidential 6-digit OTP has been sent to ${otpState.targetEmail}. Please check your Gmail app / inbox (or spam folder) for the code.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Dispatched at: ${otpState.timestamp} • Valid for 5 minutes",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "Payload: Location (${otpState.location}) | Preferences (${otpState.preferences})",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (!otpState.isVerified && !profile.isOtpVerified) {
                                Spacer(modifier = Modifier.height(12.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = inputOtp,
                                        onValueChange = { inputOtp = it },
                                        label = { Text("Enter 6-Digit OTP from Gmail") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            val ok = onVerifyOtp(inputOtp)
                                            if (!ok) {
                                                otpErrorMsg = otpState.error ?: "Invalid OTP code. Please check your Gmail inbox."
                                            } else {
                                                otpErrorMsg = null
                                            }
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                                    ) {
                                        Text("Verify", fontWeight = FontWeight.Bold)
                                    }
                                }

                                val displayErr = if (!otpState.error.isNullOrBlank()) otpState.error else otpErrorMsg
                                if (!displayErr.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = displayErr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Fast2SMS / MSG91 Phone SMS OTP Card
            item {
                val context = androidx.compose.ui.platform.LocalContext.current
                val activity = context as? android.app.Activity
                var phoneInput by remember(phoneAuthState.phoneNumber, emailOrPhone) {
                    mutableStateOf(
                        if (phoneAuthState.phoneNumber.isNotBlank()) phoneAuthState.phoneNumber
                        else if (emailOrPhone.contains("+") || emailOrPhone.all { it.isDigit() || it == '+' || it == ' ' }) emailOrPhone
                        else ""
                    )
                }
                var smsOtpInput by remember { mutableStateOf("") }
                var showFast2SmsKeyInput by remember { mutableStateOf(false) }
                var customFast2SmsApiKey by remember { mutableStateOf("") }
                var fast2SmsErrorMsg by remember { mutableStateOf<String?>(null) }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Phone,
                                    contentDescription = "Fast2SMS Phone OTP",
                                    tint = SkyPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Mobile Phone SMS OTP (Fast2SMS / MSG91)",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            if (phoneAuthState.isVerified) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFDCFCE7)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VerifiedUser,
                                            contentDescription = "Verified",
                                            tint = SemanticGreen,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Verified",
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = SemanticGreen
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Sends a 6-digit SMS OTP via Fast2SMS / MSG91 API directly to your mobile phone inbox with a 30-second resend timer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Toggle Custom Fast2SMS API Key
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showFast2SmsKeyInput = !showFast2SmsKeyInput }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Fast2SMS Key",
                                tint = SkyPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (showFast2SmsKeyInput) "Hide Fast2SMS API Key" else "Custom Fast2SMS API Key (Optional)",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = SkyPrimary
                            )
                        }

                        if (showFast2SmsKeyInput) {
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = customFast2SmsApiKey,
                                onValueChange = { customFast2SmsApiKey = it },
                                label = { Text("Fast2SMS Authorization API Key") },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("10-Digit Mobile Number (e.g. 9876543210)") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSendFast2SmsOtp(phoneInput, customFast2SmsApiKey.ifBlank { null })
                                },
                                enabled = !phoneAuthState.isSending && phoneInput.replace(Regex("[^0-9]"), "").length >= 10 && (phoneAuthState.timerSeconds == 0 || !phoneAuthState.isCodeSent),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (phoneAuthState.isSending) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                }
                                Text(
                                    text = if (phoneAuthState.isCodeSent) "Resend SMS OTP" else "Send SMS OTP via Fast2SMS",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            if (phoneAuthState.isCodeSent && phoneAuthState.timerSeconds > 0) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier.align(Alignment.CenterVertically)
                                ) {
                                    Text(
                                        text = "${phoneAuthState.timerSeconds}s",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = SkyPrimary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        if (phoneAuthState.isCodeSent) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFF0F9FF),
                                border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = phoneAuthState.message ?: "SMS OTP Code sent to ${phoneAuthState.phoneNumber}. Please check your phone inbox.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            if (!phoneAuthState.isVerified) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = smsOtpInput,
                                        onValueChange = { smsOtpInput = it },
                                        label = { Text("Enter 6-Digit SMS OTP") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            val ok = onVerifyFast2SmsOtp(smsOtpInput)
                                            if (!ok) {
                                                fast2SmsErrorMsg = phoneAuthState.error ?: "Invalid SMS OTP code."
                                            } else {
                                                fast2SmsErrorMsg = null
                                            }
                                        },
                                        enabled = smsOtpInput.length == 6 && !phoneAuthState.isSending,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = SkyPrimary)
                                    ) {
                                        Text("Verify SMS", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        val displaySmsErr = if (!phoneAuthState.error.isNullOrBlank()) phoneAuthState.error else fast2SmsErrorMsg
                        if (!displaySmsErr.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = displaySmsErr,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Red
                            )
                        }

                        if (phoneAuthState.isVerified) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFDCFCE7),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Success",
                                        tint = SemanticGreen,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Phone number verified & prefilled into Basic Info!",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = SemanticGreen
                                    )
                                }
                            }
                        }
                    }
                }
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
                                if (profile.photoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = profile.photoUrl,
                                        contentDescription = "Profile Photo",
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profile",
                                        tint = SkyPrimary,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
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
