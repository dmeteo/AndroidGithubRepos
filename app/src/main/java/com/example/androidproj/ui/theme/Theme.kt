package com.example.androidproj.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val NightColorScheme = darkColorScheme(
    primary = Violet80,
    secondary = VioletGrey80,
    tertiary = Pink80,
    surface = SurfaceDark,
    onSurface = OnSurfaceDark,
    primaryContainer = ContainerDark,
    onPrimaryContainer = OnSurfaceDark
)

private val DayColorScheme = lightColorScheme(
    primary = Violet40,
    secondary = VioletGrey40,
    tertiary = Pink40,
    surface = SurfaceLight,
    onSurface = OnSurfaceLight,
    primaryContainer = ContainerLight,
    onPrimaryContainer = OnSurfaceLight
)

@Composable
private fun resolveColorScheme(
    useDarkTheme: Boolean,
    useDynamicColor: Boolean
): ColorScheme {
    if (useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val ctx = LocalContext.current
        return if (useDarkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
    }
    return if (useDarkTheme) NightColorScheme else DayColorScheme
}

@Composable
fun AppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = resolveColorScheme(
        useDarkTheme = darkTheme,
        useDynamicColor = dynamicColor
    )

    val currentView = LocalView.current
    if (!currentView.isInEditMode) {
        SideEffect {
            val activityWindow = (currentView.context as Activity).window
            activityWindow.statusBarColor = colors.primary.toArgb()
            WindowCompat.getInsetsController(activityWindow, currentView)
                .isAppearanceLightStatusBars = darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}