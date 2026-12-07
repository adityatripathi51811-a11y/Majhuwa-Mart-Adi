package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val MajhuwaLightColorScheme = lightColorScheme(
    primary = Emerald700,
    onPrimary = Color.White,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald900,
    secondary = SaffronOrange600,
    onSecondary = Color.White,
    secondaryContainer = SaffronOrange100,
    onSecondaryContainer = SaffronOrange700,
    tertiary = Emerald500,
    onTertiary = Color.White,
    tertiaryContainer = Emerald50,
    onTertiaryContainer = Emerald800,
    background = CreamBackground,
    onBackground = CharcoalInk,
    surface = WarmIvorySurface,
    onSurface = CharcoalInk,
    surfaceVariant = WarmSurfaceContainer,
    onSurfaceVariant = SlateInk,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = WarmIvorySurface,
    surfaceContainer = WarmSurfaceContainer,
    surfaceContainerHigh = WarmSurfaceHigh,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFE7E2D4),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val MajhuwaDarkColorScheme = darkColorScheme(
    primary = Emerald500,
    onPrimary = Color(0xFF03281E),
    primaryContainer = Emerald900,
    onPrimaryContainer = Emerald100,
    secondary = SaffronOrange500,
    onSecondary = Color(0xFF2B1000),
    secondaryContainer = Color(0xFF5A2506),
    onSecondaryContainer = SaffronOrange100,
    tertiary = Emerald600,
    onTertiary = Color.White,
    tertiaryContainer = DarkSurfaceContainer,
    onTertiaryContainer = Emerald100,
    background = DarkEmeraldBg,
    onBackground = MintText,
    surface = DarkSurface,
    onSurface = MintText,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = MintMuted,
    surfaceContainerLowest = Color(0xFF070F0C),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = Color(0xFF22362C),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = ErrorContainerLight
)

val MajhuwaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MajhuwaMartTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) MajhuwaDarkColorScheme else MajhuwaLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MajhuwaTypography,
        shapes = MajhuwaShapes,
        content = content
    )
}
