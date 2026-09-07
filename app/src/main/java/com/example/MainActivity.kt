package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.preferences.UserPreferencesManager
import com.example.navigation.MausamApp
import com.example.ui.theme.MausamTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val preferencesManager = UserPreferencesManager(context)
            val isDarkModeFlow = preferencesManager.isDarkMode.collectAsState(initial = isSystemInDarkTheme())

            MausamTheme(darkTheme = isDarkModeFlow.value ?: isSystemInDarkTheme()) {
                MausamApp()
            }
        }
    }
}

