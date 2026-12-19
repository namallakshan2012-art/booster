package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EanzoXDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnCyanDark,
    primaryContainer = SteelBlueContainer,
    onPrimaryContainer = IceWhite,
    secondary = NeonAzure,
    onSecondary = IceWhite,
    secondaryContainer = TacticalSurface,
    onSecondaryContainer = ElectricCyan,
    tertiary = IgnitionOrange,
    onTertiary = OnOrangeDark,
    background = AbyssNavy,
    onBackground = IceWhite,
    surface = MidnightBlue,
    onSurface = IceWhite,
    surfaceVariant = TacticalSurface,
    onSurfaceVariant = SlateBlueText,
    outline = DeepOutlineBlue,
    outlineVariant = SteelBlueContainer,
    error = EmberRed,
    onError = IceWhite
)

val EanzoXShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun EanzoXsensiTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EanzoXDarkColorScheme,
        typography = EanzoXTypography,
        shapes = EanzoXShapes,
        content = content
    )
}
