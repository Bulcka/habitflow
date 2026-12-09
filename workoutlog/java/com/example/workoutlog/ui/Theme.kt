package com.example.workoutlog.ui

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColors = lightColorScheme(
    primary = Color(0xFFE8590C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBC7),
    onPrimaryContainer = Color(0xFF3A1300),
    secondary = Color(0xFF8C5A3C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE3D1),
    onSecondaryContainer = Color(0xFF2F1500),
    tertiary = Color(0xFF7A6A2E),
    onTertiary = Color.White,
    background = Color(0xFFFFF8F3),
    onBackground = Color(0xFF221A15),
    surface = Color(0xFFFFF8F3),
    onSurface = Color(0xFF221A15),
    surfaceVariant = Color(0xFFF4E1D6),
    onSurfaceVariant = Color(0xFF54433A),
    outline = Color(0xFF87736A),
    outlineVariant = Color(0xFFD9C2B6),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    inverseSurface = Color(0xFF382E29),
    inverseOnSurface = Color(0xFFFFEDE3),
    inversePrimary = Color(0xFFFF9A5C),
    surfaceDim = Color(0xFFE8D7CC),
    surfaceBright = Color(0xFFFFF8F3),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF1E8),
    surfaceContainer = Color(0xFFFCEBE0),
    surfaceContainerHigh = Color(0xFFF6E5DA),
    surfaceContainerHighest = Color(0xFFF0DFD4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF9A5C),
    onPrimary = Color(0xFF4A1B00),
    primaryContainer = Color(0xFF7A3200),
    onPrimaryContainer = Color(0xFFFFDBC8),
    secondary = Color(0xFFE6BEA6),
    onSecondary = Color(0xFF432B1B),
    secondaryContainer = Color(0xFF5C4130),
    onSecondaryContainer = Color(0xFFFFDCC8),
    tertiary = Color(0xFFDCC77B),
    onTertiary = Color(0xFF3B2F00),
    background = Color(0xFF1C1612),
    onBackground = Color(0xFFEDE0D9),
    surface = Color(0xFF1C1612),
    onSurface = Color(0xFFEDE0D9),
    surfaceVariant = Color(0xFF4F4139),
    onSurfaceVariant = Color(0xFFD7C2B8),
    outline = Color(0xFF9F8D83),
    outlineVariant = Color(0xFF4F4139),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    inverseSurface = Color(0xFFEDE0D9),
    inverseOnSurface = Color(0xFF382E29),
    inversePrimary = Color(0xFFE8590C),
    surfaceDim = Color(0xFF1C1612),
    surfaceBright = Color(0xFF433A34),
    surfaceContainerLowest = Color(0xFF17110D),
    surfaceContainerLow = Color(0xFF241D18),
    surfaceContainer = Color(0xFF292119),
    surfaceContainerHigh = Color(0xFF342C26),
    surfaceContainerHighest = Color(0xFF3F3630)
)

/** [themeMode]: 0 — системная, 1 — светлая, 2 — тёмная. */
@Composable
fun WorkoutTheme(themeMode: Int, content: @Composable () -> Unit) {
    val dark = when (themeMode) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        content = content
    )
}
