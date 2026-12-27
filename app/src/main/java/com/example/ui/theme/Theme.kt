package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val NearbyCyberColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = CyberVoid,
    primaryContainer = NeonCyanContainer,
    onPrimaryContainer = NeonCyanOnContainer,
    secondary = NeonMagenta,
    onSecondary = CyberVoid,
    secondaryContainer = NeonMagentaContainer,
    onSecondaryContainer = NeonMagentaOnContainer,
    tertiary = CyberMint,
    onTertiary = CyberVoid,
    tertiaryContainer = CyberMintContainer,
    onTertiaryContainer = CyberMintOnContainer,
    background = CyberVoid,
    onBackground = CyberTextPrimary,
    surface = CyberMidnight,
    onSurface = CyberTextPrimary,
    surfaceVariant = CyberPanel,
    onSurfaceVariant = CyberTextSecondary,
    surfaceContainerLowest = CyberVoid,
    surfaceContainerLow = CyberMidnight,
    surfaceContainer = CyberPanel,
    surfaceContainerHigh = CyberPanelHigh,
    surfaceContainerHighest = CyberPanelHighest,
    outline = CyberOutline,
    outlineVariant = CyberOutlineSoft,
    error = LaserCrimson,
    onError = CyberTextPrimary,
    errorContainer = LaserCrimsonContainer,
    onErrorContainer = LaserCrimsonOnContainer
)

private val NearbyCyberLightColorScheme = androidx.compose.material3.lightColorScheme(
    primary = LightCyanPrimary,
    onPrimary = Color.White,
    primaryContainer = LightCyanContainer,
    onPrimaryContainer = LightTextPrimary,
    secondary = LightMagentaSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightMagentaContainer,
    onSecondaryContainer = LightTextPrimary,
    tertiary = LightMintTertiary,
    onTertiary = Color.White,
    tertiaryContainer = LightMintContainer,
    onTertiaryContainer = LightTextPrimary,
    background = LightVoid,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightPanel,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightVoid,
    surfaceContainer = LightPanel,
    surfaceContainerHigh = LightPanelHigh,
    surfaceContainerHighest = LightPanelHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineSoft,
    error = LaserCrimson,
    onError = Color.White,
    errorContainer = Color(0xFFFFDCE5),
    onErrorContainer = Color(0xFF5A081D)
)

val NearbyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun NearbyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) NearbyCyberColorScheme else NearbyCyberLightColorScheme,
        typography = NearbyTypography,
        shapes = NearbyShapes,
        content = content
    )
}
