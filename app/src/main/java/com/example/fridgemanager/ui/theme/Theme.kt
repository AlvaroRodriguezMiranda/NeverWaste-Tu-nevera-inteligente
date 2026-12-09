package com.example.fridgemanager.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color

internal val LocalDarkTheme = compositionLocalOf { false }

private val LightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = MintGreen,
    onPrimaryContainer = DeepGreen,
    tertiary = Color(0xFF8A5300),
    background = Color(0xFFF3F7F0),
    onBackground = Color(0xFF18271D),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF18271D),
    onSurfaceVariant = Color(0xFF4A5A4D),
    surfaceContainerHigh = Color(0xFFEDF3E9),
    outline = Color(0xFF657568),
    outlineVariant = Color(0xFFD6E1D4)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFA1D4A8),
    onPrimary = DeepGreen,
    primaryContainer = Color(0xFF284C35),
    onPrimaryContainer = MintGreen,
    tertiary = Color(0xFFF7BF70),
    background = Color(0xFF111A14),
    onBackground = Color(0xFFE3EEE4),
    surface = Color(0xFF1B281E),
    onSurface = Color(0xFFE3EEE4),
    onSurfaceVariant = Color(0xFFB8CABC),
    surfaceContainerHigh = Color(0xFF26362A),
    outline = Color(0xFF92A496),
    outlineVariant = Color(0xFF3B5142)
)

@Composable
fun FridgeManagerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalDarkTheme provides darkTheme) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}
