package ru.tisbi.auraspa.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Teal = Color(0xFF1B6B5A)
private val TealDark = Color(0xFF0F4A3E)
private val Sand = Color(0xFFF3EDE4)
private val Accent = Color(0xFFC4A574)

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5EDE6),
    secondary = Accent,
    onSecondary = Color(0xFF2A2114),
    background = Sand,
    onBackground = Color(0xFF1C1B1A),
    surface = Color(0xFFFFFBF7),
    onSurface = Color(0xFF1C1B1A),
    error = Color(0xFFB3261E)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7FCBB8),
    onPrimary = TealDark,
    primaryContainer = TealDark,
    secondary = Accent,
    background = Color(0xFF121412),
    onBackground = Color(0xFFE8E6E1),
    surface = Color(0xFF1C201E),
    onSurface = Color(0xFFE8E6E1)
)

@Composable
fun AuraSpaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
