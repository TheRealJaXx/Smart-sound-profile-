package com.example.audio

import android.media.AudioManager

/**
 * The five core SoundDeck profiles controlling Ring, Notification, and Media.
 * Alarms (STREAM_ALARM) are intentionally never modified by any profile.
 */
enum class SoundProfile(
    val id: String,
    val shortLabel: String,
    val displayLabel: String,
    val subtitle: String,
    val ringerMode: Int,
    val defaultRingPercent: Int,
    val defaultNotificationPercent: Int,
    val defaultMediaPercent: Int,
    val controlsRingAndNotifVolume: Boolean,
) {
    LOUD(
        id = "loud",
        shortLabel = "Loud",
        displayLabel = "Loud",
        subtitle = "Full clarity everywhere",
        ringerMode = AudioManager.RINGER_MODE_NORMAL,
        defaultRingPercent = 100,
        defaultNotificationPercent = 100,
        defaultMediaPercent = 90,
        controlsRingAndNotifVolume = true,
    ),
    MID(
        id = "mid",
        shortLabel = "Mid",
        displayLabel = "Mid",
        subtitle = "Balanced daily volume",
        ringerMode = AudioManager.RINGER_MODE_NORMAL,
        defaultRingPercent = 60,
        defaultNotificationPercent = 55,
        defaultMediaPercent = 50,
        controlsRingAndNotifVolume = true,
    ),
    SOFT(
        id = "soft",
        shortLabel = "Soft",
        displayLabel = "Soft",
        subtitle = "Gentle indoor levels",
        ringerMode = AudioManager.RINGER_MODE_NORMAL,
        defaultRingPercent = 25,
        defaultNotificationPercent = 25,
        defaultMediaPercent = 20,
        controlsRingAndNotifVolume = true,
    ),
    VIBRATE(
        id = "vibrate",
        shortLabel = "Vibe",
        displayLabel = "Vibrate",
        subtitle = "Tactile alerts, quiet media",
        ringerMode = AudioManager.RINGER_MODE_VIBRATE,
        defaultRingPercent = 0,
        defaultNotificationPercent = 0,
        defaultMediaPercent = 0,
        controlsRingAndNotifVolume = false,
    ),
    OFF(
        id = "off",
        shortLabel = "Off",
        displayLabel = "Off",
        subtitle = "Silent calls, notifications & media",
        ringerMode = AudioManager.RINGER_MODE_SILENT,
        defaultRingPercent = 0,
        defaultNotificationPercent = 0,
        defaultMediaPercent = 0,
        controlsRingAndNotifVolume = false,
    );

    fun defaultPreset(): ProfilePreset = ProfilePreset(
        ringPercent = defaultRingPercent,
        notificationPercent = defaultNotificationPercent,
        mediaPercent = defaultMediaPercent,
    )

    companion object {
        fun fromId(id: String?): SoundProfile? = entries.firstOrNull { it.id == id }
    }
}

data class ProfilePreset(
    val ringPercent: Int,
    val notificationPercent: Int,
    val mediaPercent: Int,
) {
    fun clamped(): ProfilePreset = ProfilePreset(
        ringPercent = ringPercent.coerceIn(0, 100),
        notificationPercent = notificationPercent.coerceIn(0, 100),
        mediaPercent = mediaPercent.coerceIn(0, 100),
    )
}

enum class WidgetThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark");

    companion object {
        fun fromId(id: String?): WidgetThemeMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

data class LiveVolumeState(
    val ringerMode: Int = AudioManager.RINGER_MODE_NORMAL,
    val ringVolume: Int = 5,
    val ringMax: Int = 7,
    val notificationVolume: Int = 5,
    val notificationMax: Int = 7,
    val mediaVolume: Int = 7,
    val mediaMax: Int = 15,
    val alarmVolume: Int = 5,
    val alarmMax: Int = 7,
    val hasDndAccess: Boolean = false,
) {
    val ringPercent: Int
        get() = if (ringerMode != AudioManager.RINGER_MODE_NORMAL) 0 else toPercent(ringVolume, ringMax)

    val notificationPercent: Int
        get() = if (ringerMode != AudioManager.RINGER_MODE_NORMAL) 0 else toPercent(notificationVolume, notificationMax)

    val mediaPercent: Int
        get() = toPercent(mediaVolume, mediaMax)

    val alarmPercent: Int
        get() = toPercent(alarmVolume, alarmMax)

    companion object {
        fun toPercent(volume: Int, max: Int): Int {
            if (max <= 0) return 0
            return ((volume.toFloat() / max.toFloat()) * 100f).toInt().coerceIn(0, 100)
        }
    }
}

data class SoundDeckSettings(
    val activeProfile: SoundProfile = SoundProfile.MID,
    val presets: Map<SoundProfile, ProfilePreset> = SoundProfile.entries.associateWith { it.defaultPreset() },
    val widgetThemeMode: WidgetThemeMode = WidgetThemeMode.SYSTEM,
    val showWidgetLabels: Boolean = true,
    val hapticsEnabled: Boolean = true,
) {
    fun presetFor(profile: SoundProfile): ProfilePreset =
        presets[profile] ?: profile.defaultPreset()
}
