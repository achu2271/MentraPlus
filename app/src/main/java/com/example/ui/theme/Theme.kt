package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = ElectricPurple,
    secondary = NeonCyan,
    tertiary = SoftPink,
    background = DeepNavyBg,
    surface = DeepNavySurface,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    surfaceVariant = GlassySurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = DeepBorder
)

private val LightColorScheme = darkColorScheme( // Force dark theme aesthetically for premium funded startup look
    primary = ElectricPurple,
    secondary = NeonCyan,
    tertiary = SoftPink,
    background = DeepNavyBg,
    surface = DeepNavySurface,
    onBackground = DarkTextPrimary,
    onSurface = DarkTextPrimary,
    surfaceVariant = GlassySurface,
    onSurfaceVariant = DarkTextSecondary,
    outline = DeepBorder
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Disabled default dynamic color to maintain cohesive calming branding on all versions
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
