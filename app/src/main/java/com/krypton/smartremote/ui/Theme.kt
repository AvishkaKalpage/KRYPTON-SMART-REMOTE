package com.krypton.smartremote.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColors = darkColorScheme(
    primary = Color(0xFF168BFF),
    onPrimary = Color(0xFF050810),
    primaryContainer = Color(0xFF123A68),
    onPrimaryContainer = Color(0xFFEAF5FF),
    secondary = Color(0xFF9BA4B8),
    background = Color(0xFF050810),
    onBackground = Color(0xFFF3F7FF),
    surface = Color(0xFF0D1626),
    onSurface = Color(0xFFE6E6EC),
    surfaceVariant = Color(0xFF111F34),
    onSurfaceVariant = Color(0xFF8293AB),
    error = Color(0xFFE4493C),
    onError = Color(0xFF2A0906),
)

@Composable
fun KryptonRemoteTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = DarkColors, content = content)
}
