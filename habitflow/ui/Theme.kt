package com.example.habitflow.ui

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF6C5CE7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6E3FC),
    onPrimaryContainer = Color(0xFF2A2170),
    secondary = Color(0xFF00B894),
    background = Color(0xFFF7F7FB),
    onBackground = Color(0xFF1B1B25),
    surface = Color.White,
    onSurface = Color(0xFF1B1B25),
    surfaceVariant = Color(0xFFEDEDF5),
    onSurfaceVariant = Color(0xFF5F6368),
    error = Color(0xFFD63031)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFA29BFE),
    onPrimary = Color(0xFF1B1464),
    primaryContainer = Color(0xFF3B3380),
    onPrimaryContainer = Color(0xFFE6E3FC),
    secondary = Color(0xFF55EFC4),
    background = Color(0xFF121218),
    onBackground = Color(0xFFE6E6F0),
    surface = Color(0xFF1C1C26),
    onSurface = Color(0xFFE6E6F0),
    surfaceVariant = Color(0xFF2A2A38),
    onSurfaceVariant = Color(0xFFB0B0C0),
    error = Color(0xFFFF7675)
)

@Composable
fun HabitTheme(dark: Boolean, content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
}
