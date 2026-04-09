package com.example.fitapp.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val IronFitColorScheme = darkColorScheme(
    primary = IronOrange,
    onPrimary = IronTextPrimary,
    primaryContainer = Color(0xFF3D1A08),
    onPrimaryContainer = IronOrange,
    secondary = IronCyan,
    onSecondary = IronBackground,
    secondaryContainer = Color(0xFF00303D),
    onSecondaryContainer = IronCyan,
    tertiary = IronPurple,
    onTertiary = IronTextPrimary,
    tertiaryContainer = Color(0xFF2A0080),
    onTertiaryContainer = IronCyan,
    background = IronBackground,
    onBackground = IronTextPrimary,
    surface = IronSurface,
    onSurface = IronTextPrimary,
    surfaceVariant = IronCardSolid,
    onSurfaceVariant = IronTextSecondary,
    error = IronError,
    onError = IronTextPrimary,
    outline = GlassBorder,
    outlineVariant = IronTextTertiary,
    inverseSurface = IronTextPrimary,
    inverseOnSurface = IronBackground,
    inversePrimary = IronOrange,
    scrim = Color(0x80000000)
)

private val IronFitShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun IronFitTheme(
    gymModeEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = IronFitColorScheme,
        typography = if (gymModeEnabled) GymModeTypography else IronFitTypography,
        shapes = IronFitShapes,
        content = content
    )
}
