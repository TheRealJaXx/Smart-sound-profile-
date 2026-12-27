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

private val DarkColorScheme = darkColorScheme(
    primary = LoudCoralBright,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF47211A),
    onPrimaryContainer = Color(0xFFFFDAD2),
    secondary = SoftTealBright,
    onSecondary = Color(0xFF062924),
    secondaryContainer = AlarmSafeDarkContainer,
    onSecondaryContainer = AlarmSafeDarkContent,
    tertiary = VibrateCobaltBright,
    onTertiary = Color.White,
    background = ObsidianBg,
    onBackground = ChalkPrimary,
    surface = ObsidianSurface,
    onSurface = ChalkPrimary,
    surfaceVariant = ObsidianVariant,
    onSurfaceVariant = PewterSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianVariant,
    surfaceContainerHigh = ObsidianContainerHigh,
    outline = HairlineDark,
    outlineVariant = Color(0xFF232830),
)

private val LightColorScheme = lightColorScheme(
    primary = LoudCoral,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFDE3DD),
    onPrimaryContainer = Color(0xFF4A1308),
    secondary = SoftTeal,
    onSecondary = Color.White,
    secondaryContainer = AlarmSafeLightContainer,
    onSecondaryContainer = AlarmSafeLightContent,
    tertiary = VibrateCobalt,
    onTertiary = Color.White,
    background = AlabasterBg,
    onBackground = InkPrimary,
    surface = CeramicSurface,
    onSurface = InkPrimary,
    surfaceVariant = CeramicVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = CeramicSurface,
    surfaceContainerLow = Color(0xFFFAF9F6),
    surfaceContainer = CeramicVariant,
    surfaceContainerHigh = CeramicContainerHigh,
    outline = HairlineLight,
    outlineVariant = Color(0xFFE7E3DA),
)

val SoundDeckShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SoundDeckTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = SoundDeckShapes,
        content = content,
    )
}
