package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.data.preferences.UserPreferencesManager
import com.example.navigation.MausamApp
import com.example.ui.theme.MausamTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            if (com.google.firebase.FirebaseApp.getApps(this).isEmpty()) {
                com.google.firebase.FirebaseApp.initializeApp(this)
            }
        } catch (e: Exception) {
            android.util.Log.e("MainActivity", "FirebaseApp initialize error: ${e.message}", e)
        }
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val preferencesManager = UserPreferencesManager(context)
            val selectedLanguage by preferencesManager.selectedLanguage.collectAsState(initial = "en")

            LaunchedEffect(selectedLanguage) {
                if (selectedLanguage.isNotBlank()) {
                    try {
                        val locale = Locale(selectedLanguage)
                        Locale.setDefault(locale)
                        val config = context.resources.configuration
                        config.setLocale(locale)
                        context.resources.updateConfiguration(config, context.resources.displayMetrics)
                    } catch (e: Exception) {
                        // Safe fallback
                    }
                }
            }

            MausamTheme(darkTheme = false) {
                MausamApp()
            }
        }
    }
}

