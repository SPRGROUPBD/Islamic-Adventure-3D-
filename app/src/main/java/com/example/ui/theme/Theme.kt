package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val IslamicAdventureDarkScheme = darkColorScheme(
    primary = GoldRoyal,
    onPrimary = EmeraldDeep,
    primaryContainer = EmeraldElevated,
    onPrimaryContainer = GoldLight,
    secondary = OasisTeal,
    onSecondary = EmeraldDeep,
    secondaryContainer = EmeraldSurface,
    onSecondaryContainer = SandstoneLight,
    tertiary = SandstoneWarm,
    onTertiary = SandstoneDark,
    tertiaryContainer = SandstoneDark,
    onTertiaryContainer = SandstoneWarm,
    background = EmeraldDeep,
    onBackground = IvoryText,
    surface = EmeraldDark,
    onSurface = IvoryText,
    surfaceVariant = EmeraldSurface,
    onSurfaceVariant = MistText,
    outline = GoldMuted,
    outlineVariant = SandstoneBorder,
    error = CrimsonAlert,
    onError = IvoryText
)

private val IslamicAdventureLightScheme = lightColorScheme(
    primary = EmeraldElevated,
    onPrimary = IvoryText,
    primaryContainer = SandstoneWarm,
    onPrimaryContainer = EmeraldDeep,
    secondary = GoldRoyal,
    onSecondary = EmeraldDeep,
    secondaryContainer = SandstoneLight,
    onSecondaryContainer = SandstoneDark,
    tertiary = OasisTeal,
    onTertiary = IvoryText,
    background = SandstoneLight,
    onBackground = EmeraldDeep,
    surface = IvoryText,
    onSurface = EmeraldDeep,
    surfaceVariant = SandstoneWarm,
    onSurfaceVariant = SandstoneDark,
    outline = GoldMuted,
    outlineVariant = SandstoneMid,
    error = CrimsonAlert,
    onError = IvoryText
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun IslamicAdventureTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) IslamicAdventureDarkScheme else IslamicAdventureLightScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
