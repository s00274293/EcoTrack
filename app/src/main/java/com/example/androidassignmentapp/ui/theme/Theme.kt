package com.example.androidassignmentapp.ui.theme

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
    primary = ForestGreenDarkPrimary,
    onPrimary = ForestGreenDarkOnPrimary,
    primaryContainer = ForestGreenDarkPrimaryContainer,
    onPrimaryContainer = ForestGreenDarkOnPrimaryContainer,
    secondary = ForestGreenDarkSecondary,
    onSecondary = ForestGreenDarkOnSecondary,
    secondaryContainer = ForestGreenDarkSecondaryContainer,
    onSecondaryContainer = ForestGreenDarkOnSecondaryContainer,
    background = ForestGreenDarkBackground,
    surface = ForestGreenDarkSurface,
    onBackground = ForestGreenDarkOnSurface,
    onSurface = ForestGreenDarkOnSurface
)

private val LightColorScheme = lightColorScheme(
    primary = ForestGreenPrimary,
    onPrimary = ForestGreenOnPrimary,
    primaryContainer = ForestGreenPrimaryContainer,
    onPrimaryContainer = ForestGreenOnPrimaryContainer,
    secondary = ForestGreenSecondary,
    onSecondary = ForestGreenOnSecondary,
    secondaryContainer = ForestGreenSecondaryContainer,
    onSecondaryContainer = ForestGreenOnSecondaryContainer,
    tertiary = ForestGreenTertiary,
    background = ForestGreenBackground,
    surface = ForestGreenSurface,
    onBackground = ForestGreenOnSurface,
    onSurface = ForestGreenOnSurface
)

@Composable
fun AndroidAssignmentAppTheme(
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
