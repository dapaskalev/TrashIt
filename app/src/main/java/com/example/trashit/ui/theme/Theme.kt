package com.example.trashit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── COLOR PALETTE ────────────────────────────────────────────────────────────
// All the colors used throughout the app defined in one place
private val Green800 = Color(0xFF2E7D32)      // deep green — primary buttons, accents
private val Green200 = Color(0xFFA5D6A7)      // light green — highlights, containers
private val Green600 = Color(0xFF388E3C)      // medium green — secondary elements
private val BeigeBackground = Color(0xFFFAFAF5) // very light beige — main background
private val BeigeSurface = Color(0xFFF5F0E8)  // warm beige — cards and surfaces
private val DarkText = Color(0xFF1B1B1B)      // near black — primary text
private val SecondaryText = Color(0xFF5A5A5A) // dark grey — secondary text
private val White = Color(0xFFFFFFFF)         // white — text on dark backgrounds
private val ErrorRed = Color(0xFFB00020)      // red — error messages

// ─── COLOR SCHEME ─────────────────────────────────────────────────────────────
// Maps our colors to Material3 roles used throughout Compose components
private val TrashItColorScheme = lightColorScheme(
    primary = Green800,                // main buttons, active elements
    onPrimary = White,                 // text/icons on primary colored elements
    primaryContainer = Green200,       // selected dropdown item background
    onPrimaryContainer = DarkText,     // text on primary containers
    secondary = Green600,              // secondary buttons and accents
    onSecondary = White,               // text on secondary elements
    background = BeigeBackground,      // main screen background
    onBackground = DarkText,           // text on background
    surface = BeigeSurface,            // card and surface background
    onSurface = DarkText,              // text on surfaces
    onSurfaceVariant = SecondaryText,  // secondary text on surfaces
    error = ErrorRed,                  // error messages
    onError = White                    // text on error elements
)

// ─── APP THEME ────────────────────────────────────────────────────────────────
// The main theme wrapper applied to the entire app in MainActivity
// We use a fixed light theme — no dark mode, no dynamic color
@Composable
fun TrashItTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = TrashItColorScheme,
        typography = Typography,
        content = content
    )
}