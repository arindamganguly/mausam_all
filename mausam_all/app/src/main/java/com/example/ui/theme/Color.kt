package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
// MAUSAM LIGHT MODE PALETTE (PRIMARY EXPERIENCE)
// ============================================================
val LightPageBackground = Color(0xFFF7FAFC)    // Crisp clean background
val LightCardSurface = Color(0xFFFFFFFF)       // Crisp white cards
val LightSurfaceVariant = Color(0xFFF1F5F9)    // Subtle slate container
val LightBorder = Color(0xFFE2E8F0)            // Refined subtle border
val LightPrimaryText = Color(0xFF0F172A)       // Deep slate high-contrast text
val LightSecondaryText = Color(0xFF64748B)     // Medium slate secondary text
val LightTertiaryText = Color(0xFF94A3B8)      // Muted metadata text

// Brand Sky Tokens
val PrimarySkyBlue = Color(0xFF38BDF8)         // Signature Sky Blue #38BDF8
val PrimaryBlue = Color(0xFF0EA5E9)            // Primary Blue #0EA5E9
val DeepBlue = Color(0xFF0369A1)               // Deep Blue #0369A1
val VeryLightBlue = Color(0xFFE0F2FE)          // Very Light Blue #E0F2FE

// ============================================================
// MAUSAM DARK MODE PALETTE (STRICT DARK THEME)
// ============================================================
val DarkBackground = Color(0xFF090E17)         // Deep obsidian midnight background
val DarkSurface = Color(0xFF131C2E)            // Refined slate navy surface
val DarkSurfaceVariant = Color(0xFF1C273D)     // Card & container pill highlight
val DarkNavBackground = Color(0xFF070B12)      // Bottom nav & app bar background
val DarkPrimary = Color(0xFF38BDF8)            // Signature Sky Blue #38BDF8
val DarkOnPrimary = Color(0xFF070B12)
val DarkPrimaryContainer = Color(0xFF0369A1)
val DarkOnPrimaryContainer = Color(0xFFE0F2FE)
val DarkSecondary = Color(0xFF34D399)          // Emerald accent
val DarkOnSecondary = Color(0xFF070B12)
val DarkSecondaryContainer = Color(0xFF1C273D)
val DarkOnSecondaryContainer = Color(0xFFE0F2FE)
val DarkTertiary = Color(0xFFBAE6FD)
val DarkTextPrimary = Color(0xFFF8FAFC)        // High-contrast primary text
val DarkTextSecondary = Color(0xFF94A3B8)      // Medium contrast secondary text
val DarkOutline = Color(0xFF223147)            // Card & separator border
val DarkOutlineVariant = Color(0xFF162234)

// Standard Color Tokens
val SkyPrimary = PrimarySkyBlue
val SkyPrimaryLight = Color(0xFF075985)
val SkySecondary = Color(0xFF7DD3FC)
val SkyTertiary = PrimaryBlue
val SkyLight = Color(0x2E38BDF8)               // 18% opacity sky blue container highlight
val SkyBackground = DarkBackground
val SkySurface = DarkSurface
val SkySurfaceVariant = DarkSurfaceVariant
val TextPrimary = DarkTextPrimary
val TextSecondary = DarkTextSecondary
val TextTertiary = DarkTextSecondary.copy(alpha = 0.7f)
val DividerColor = DarkOutline

// Semantic Condition Colors (AQI, alerts, statuses)
val SemanticGreen = Color(0xFF22C55E)          // Good AQI / Safe / Normal
val SemanticYellow = Color(0xFFEAB308)         // Moderate
val SemanticOrange = Color(0xFFF97316)         // Unhealthy for sensitive groups
val SemanticRed = Color(0xFFEF4444)            // Unhealthy / Severe
val SemanticPurple = Color(0xFFA855F7)         // Very Unhealthy
val SemanticMaroon = Color(0xFFE11D48)         // Hazardous
