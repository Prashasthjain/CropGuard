package com.example.cropguard.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = CropGreenPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0F0D0),
    onPrimaryContainer = Color(0xFF002204),
    secondary = SoilBrown,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0EAE1),
    onSecondaryContainer = SoilBrown,
    tertiary = AmberGold,
    background = Color(0xFFF4F7F4),
    surface = Color.White,
    surfaceVariant = Color(0xFFE2EBE2),
    onBackground = Color(0xFF181D18),
    onSurface = Color(0xFF181D18),
    onSurfaceVariant = Color(0xFF404940),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF81C784),
    onPrimary = Color(0xFF00390A),
    primaryContainer = Color(0xFF1B5E20),
    onPrimaryContainer = Color(0xFFC8E6C9),
    secondary = AmberGold,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF3E2723),
    onSecondaryContainer = Color(0xFFD7CCC8),
    tertiary = GoldenWheat,
    background = Color(0xFF1A241B),
    surface = Color(0xFF223024),
    surfaceVariant = Color(0xFF2D3E30),
    onBackground = Color(0xFFE1E6E1),
    onSurface = Color(0xFFE1E6E1),
    onSurfaceVariant = Color(0xFFC2CBC2),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
)

@Composable
fun CropGuardTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content,
    )
}
