package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = GoldSecondary,
    onPrimary = Color(0xFF1C1B1F),
    primaryContainer = GreenPrimary,
    onPrimaryContainer = Color.White,
    secondary = SoftGold,
    onSecondary = Color(0xFF1C1B1F),
    background = DarkGreenBackground,
    onBackground = DarkTextPrimary,
    surface = Color(0xFF104F32),
    onSurface = DarkTextPrimary,
    surfaceVariant = Color(0xFF0F492E),
    onSurfaceVariant = DarkTextSecondary
)

private val LightColorScheme = lightColorScheme(
    primary = GreenPrimary,
    onPrimary = Color.White,
    primaryContainer = SoftGold,
    onPrimaryContainer = Color(0xFF0F5132),
    secondary = GoldSecondary,
    onSecondary = Color.White,
    background = CreamBackground,
    onBackground = LightTextPrimary,
    surface = Color.White,
    onSurface = LightTextPrimary,
    surfaceVariant = Color(0xFFEFECE5),
    onSurfaceVariant = LightTextSecondary
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Allow turning dynamic color off to keep authentic Islamic Green&Gold aesthetics by default
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
