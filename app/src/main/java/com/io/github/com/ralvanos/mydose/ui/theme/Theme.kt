package com.io.github.com.ralvanos.mydose.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val Sage = Color(0xFF2D6A4F)
private val SageLight = Color(0xFF52B788)
private val Cream = Color(0xFFF7F6F3)
private val Ink = Color(0xFF1C1B19)
private val Muted = Color(0xFF6B6560)

private val LightColors =
    lightColorScheme(
        primary = Sage,
        onPrimary = Color.White,
        primaryContainer = Color(0xFFD8F3E3),
        onPrimaryContainer = Color(0xFF0D2818),
        secondary = SageLight,
        onSecondary = Color.White,
        background = Cream,
        onBackground = Ink,
        surface = Color.White,
        onSurface = Ink,
        surfaceVariant = Color(0xFFE8E6E1),
        onSurfaceVariant = Muted,
        outline = Color(0xFFC9C4BC),
    )

private val DarkColors =
    darkColorScheme(
        primary = SageLight,
        onPrimary = Color(0xFF0D2818),
        primaryContainer = Color(0xFF1B4332),
        onPrimaryContainer = Color(0xFFD8F3E3),
        secondary = Color(0xFF95D5B2),
        onSecondary = Color(0xFF0D2818),
        background = Color(0xFF121110),
        onBackground = Color(0xFFECEAE6),
        surface = Color(0xFF1C1B19),
        onSurface = Color(0xFFECEAE6),
        surfaceVariant = Color(0xFF2E2C29),
        onSurfaceVariant = Color(0xFFB8B3AC),
        outline = Color(0xFF5C5852),
    )

@Composable
fun MydoseTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val scheme = if (dark) DarkColors else LightColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = scheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !dark
        }
    }
    MaterialTheme(
        colorScheme = scheme,
        typography = Typography,
        content = content,
    )
}
