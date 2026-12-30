package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val StarLightColorScheme = lightColorScheme(
    primary = StarMint,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD5F9EE),
    onPrimaryContainer = StarTealDark,
    secondary = StarGold,
    onSecondary = Color(0xFF2B1A00),
    secondaryContainer = Color(0xFFFFF0C7),
    onSecondaryContainer = Color(0xFF4A2E00),
    tertiary = StarCoral,
    onTertiary = Color.White,
    background = StarSurfaceLight,
    onBackground = StarInk,
    surface = StarCardLight,
    onSurface = StarInk,
    surfaceVariant = Color(0xFFECEFF6),
    onSurfaceVariant = StarInkMuted,
    outline = StarBorderLight,
    error = StarRose,
)

private val StarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun StarPartyTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = StarLightColorScheme,
        typography = Typography,
        shapes = StarShapes,
        content = content,
    )
}
