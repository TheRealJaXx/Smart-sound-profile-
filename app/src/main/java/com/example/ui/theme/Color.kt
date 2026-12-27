package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.audio.SoundProfile

// Light Ceramic Studio Palette
val AlabasterBg = Color(0xFFF4F2EE)
val CeramicSurface = Color(0xFFFFFFFF)
val CeramicVariant = Color(0xFFEBE8E1)
val CeramicContainerHigh = Color(0xFFE2DED5)
val InkPrimary = Color(0xFF1A1D21)
val InkSecondary = Color(0xFF5C636E)
val HairlineLight = Color(0xFFDAD5CB)

// Dark Obsidian Console Palette
val ObsidianBg = Color(0xFF111316)
val ObsidianSurface = Color(0xFF1B1F24)
val ObsidianVariant = Color(0xFF252A32)
val ObsidianContainerHigh = Color(0xFF2E343E)
val ChalkPrimary = Color(0xFFF2F4F7)
val PewterSecondary = Color(0xFF9AA3AE)
val HairlineDark = Color(0xFF2D333C)

// Signature SoundDeck Accents
val LoudCoral = Color(0xFFE84D2E)
val LoudCoralBright = Color(0xFFFF6B4A)
val MidAmber = Color(0xFFD98A16)
val MidAmberBright = Color(0xFFF2AE3B)
val SoftTeal = Color(0xFF1F8A7B)
val SoftTealBright = Color(0xFF3CC4B0)
val VibrateCobalt = Color(0xFF3B6AD9)
val VibrateCobaltBright = Color(0xFF6491FF)
val OffGraphite = Color(0xFF4B525C)
val OffGraphiteBright = Color(0xFF7B8492)

// Semantic alarm-safe tones
val AlarmSafeLightContainer = Color(0xFFDEF0EC)
val AlarmSafeLightContent = Color(0xFF15695D)
val AlarmSafeDarkContainer = Color(0xFF163530)
val AlarmSafeDarkContent = Color(0xFF57D4C0)

// Widget preview card chrome tones
val WidgetLightBg = Color(0xF5F8F6F1)
val WidgetLightPill = Color(0xFFECE9E2)
val WidgetLightInk = Color(0xFF24282F)
val WidgetDarkBg = Color(0xEE181C21)
val WidgetDarkPill = Color(0xFF262B33)
val WidgetDarkInk = Color(0xFFE4E8ED)

fun SoundProfile.accentColor(isDark: Boolean): Color = when (this) {
    SoundProfile.LOUD -> if (isDark) LoudCoralBright else LoudCoral
    SoundProfile.MID -> if (isDark) MidAmberBright else MidAmber
    SoundProfile.SOFT -> if (isDark) SoftTealBright else SoftTeal
    SoundProfile.VIBRATE -> if (isDark) VibrateCobaltBright else VibrateCobalt
    SoundProfile.OFF -> if (isDark) OffGraphiteBright else OffGraphite
}

fun SoundProfile.solidPillColor(): Color = when (this) {
    SoundProfile.LOUD -> LoudCoral
    SoundProfile.MID -> MidAmber
    SoundProfile.SOFT -> SoftTeal
    SoundProfile.VIBRATE -> VibrateCobalt
    SoundProfile.OFF -> OffGraphite
}
