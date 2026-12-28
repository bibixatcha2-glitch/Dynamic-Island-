package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun DynamicIslandTheme(
    darkTheme: Boolean = true,
    accentColor: Color = AccentViolet,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = accentColor,
            onPrimary = Color(0xFF0A0B0F),
            primaryContainer = accentColor.copy(alpha = 0.18f),
            onPrimaryContainer = accentColor,
            secondary = AccentCyan,
            onSecondary = Color(0xFF041824),
            secondaryContainer = AccentCyanSoft,
            onSecondaryContainer = AccentCyan,
            tertiary = AccentMint,
            onTertiary = Color(0xFF052212),
            tertiaryContainer = AccentMintSoft,
            onTertiaryContainer = AccentMint,
            background = ObsidianBackground,
            onBackground = TextPrimaryDark,
            surface = ObsidianSurface,
            onSurface = TextPrimaryDark,
            surfaceVariant = ObsidianSurfaceElevated,
            onSurfaceVariant = TextSecondaryDark,
            surfaceContainerLowest = IslandPitchBlack,
            surfaceContainerLow = ObsidianBackground,
            surfaceContainer = ObsidianSurface,
            surfaceContainerHigh = ObsidianSurfaceElevated,
            surfaceContainerHighest = ObsidianSurfaceHigh,
            outline = ObsidianOutline,
            outlineVariant = ObsidianOutlineSubtle,
            error = AccentCoral,
            onError = Color.White,
            errorContainer = AccentCoralSoft,
            onErrorContainer = AccentCoral
        )
    } else {
        lightColorScheme(
            primary = accentColor,
            onPrimary = Color.White,
            primaryContainer = accentColor.copy(alpha = 0.14f),
            onPrimaryContainer = accentColor,
            secondary = AccentCyan,
            onSecondary = Color.White,
            secondaryContainer = AccentCyan.copy(alpha = 0.14f),
            onSecondaryContainer = Color(0xFF0369A1),
            tertiary = AccentMint,
            onTertiary = Color.White,
            background = LightBackground,
            onBackground = TextPrimaryLight,
            surface = LightSurface,
            onSurface = TextPrimaryLight,
            surfaceVariant = LightSurfaceElevated,
            onSurfaceVariant = TextSecondaryLight,
            outline = LightOutline,
            outlineVariant = LightOutline.copy(alpha = 0.6f),
            error = AccentCoral,
            onError = Color.White
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
