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
    primary = BoldPrimaryDark,
    onPrimary = BoldOnPrimaryDark,
    primaryContainer = BoldPrimaryContainerDark,
    onPrimaryContainer = BoldOnPrimaryContainerDark,
    secondary = BoldPrimaryDark,
    secondaryContainer = BoldPrimaryContainerDark,
    background = BoldBackgroundDark,
    surface = BoldSurfaceDark,
    surfaceVariant = BoldSurfaceContainerDark,
    onBackground = BoldOnSurfaceDark,
    onSurface = BoldOnSurfaceDark,
    onSurfaceVariant = BoldOnSurfaceVariantDark
)

private val LightColorScheme = lightColorScheme(
    primary = BoldPrimary,
    onPrimary = BoldOnPrimary,
    primaryContainer = BoldPrimaryContainer,
    onPrimaryContainer = BoldOnPrimaryContainer,
    secondary = BoldSecondary,
    secondaryContainer = BoldSecondaryContainer,
    onSecondaryContainer = BoldOnSecondaryContainer,
    tertiary = BoldTertiary,
    tertiaryContainer = BoldTertiaryContainer,
    background = BoldBackground,
    surface = BoldSurface,
    surfaceVariant = BoldSurfaceContainer,
    onBackground = BoldOnSurface,
    onSurface = BoldOnSurface,
    onSurfaceVariant = BoldOnSurfaceVariant
)

@Composable
fun OriginalShareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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

