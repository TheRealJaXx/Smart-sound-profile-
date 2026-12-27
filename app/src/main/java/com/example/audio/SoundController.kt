package com.example.audio

import android.app.NotificationManager
import android.content.Context
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Result of applying a sound profile so the UI or widget can show subtle feedback
 * when Do Not Disturb access is needed for full Silent ("Off") control.
 */
data class ApplyProfileResult(
    val appliedProfile: SoundProfile,
    val needsDndPermission: Boolean = false,
)

/**
 * Real AudioManager controller for Ring, Notification, and Media streams.
 * Strictly NEVER reads for mutation or writes AudioManager.STREAM_ALARM.
 */
class SoundController(private val context: Context) {

    private val audioManager: AudioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val notificationManager: NotificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun hasDndAccess(): Boolean = notificationManager.isNotificationPolicyAccessGranted

    fun readLiveVolumeState(): LiveVolumeState {
        return LiveVolumeState(
            ringerMode = runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL),
            ringVolume = safeGetVolume(AudioManager.STREAM_RING),
            ringMax = safeGetMaxVolume(AudioManager.STREAM_RING),
            notificationVolume = safeGetVolume(AudioManager.STREAM_NOTIFICATION),
            notificationMax = safeGetMaxVolume(AudioManager.STREAM_NOTIFICATION),
            mediaVolume = safeGetVolume(AudioManager.STREAM_MUSIC),
            mediaMax = safeGetMaxVolume(AudioManager.STREAM_MUSIC),
            // Read-only so the UI can show that alarms stay untouched
            alarmVolume = safeGetVolume(AudioManager.STREAM_ALARM),
            alarmMax = safeGetMaxVolume(AudioManager.STREAM_ALARM),
            hasDndAccess = hasDndAccess(),
        )
    }

    /**
     * Applies [profile] using [preset] strictly to Ring, Notification, and Media.
     * Alarms (AudioManager.STREAM_ALARM) are never touched.
     */
    fun applyProfile(
        profile: SoundProfile,
        preset: ProfilePreset,
        triggerHaptic: Boolean = false,
    ): ApplyProfileResult {
        val safePreset = preset.clamped()
        val hasDnd = hasDndAccess()
        var needsDnd = false

        when (profile) {
            SoundProfile.LOUD, SoundProfile.MID, SoundProfile.SOFT -> {
                // First exit Vibrate/Silent if needed so stream volumes apply cleanly
                val currentMode = runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL)
                if (currentMode != AudioManager.RINGER_MODE_NORMAL) {
                    val changed = safeSetRingerMode(AudioManager.RINGER_MODE_NORMAL)
                    if (!changed && currentMode == AudioManager.RINGER_MODE_SILENT && !hasDnd) {
                        needsDnd = true
                    }
                }
                setStreamPercent(AudioManager.STREAM_RING, safePreset.ringPercent, ensureMinOne = safePreset.ringPercent > 0)
                setStreamPercent(AudioManager.STREAM_NOTIFICATION, safePreset.notificationPercent, ensureMinOne = safePreset.notificationPercent > 0)
                setStreamPercent(AudioManager.STREAM_MUSIC, safePreset.mediaPercent, ensureMinOne = false)
            }

            SoundProfile.VIBRATE -> {
                setStreamPercent(AudioManager.STREAM_MUSIC, safePreset.mediaPercent, ensureMinOne = false)
                val changed = safeSetRingerMode(AudioManager.RINGER_MODE_VIBRATE)
                if (!changed && !hasDnd) {
                    needsDnd = true
                }
            }

            SoundProfile.OFF -> {
                setStreamPercent(AudioManager.STREAM_MUSIC, safePreset.mediaPercent, ensureMinOne = false)
                if (hasDnd) {
                    safeSetRingerMode(AudioManager.RINGER_MODE_SILENT)
                } else {
                    // Graceful fallback when DND permission hasn't been granted yet
                    safeSetRingerMode(AudioManager.RINGER_MODE_VIBRATE)
                    needsDnd = true
                }
            }
        }

        if (triggerHaptic) {
            playSubtleTick(profile)
        }

        return ApplyProfileResult(
            appliedProfile = profile,
            needsDndPermission = needsDnd,
        )
    }

    fun setRingPercent(percent: Int): Boolean {
        val clamped = percent.coerceIn(0, 100)
        if (clamped > 0 && runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL) != AudioManager.RINGER_MODE_NORMAL) {
            safeSetRingerMode(AudioManager.RINGER_MODE_NORMAL)
        }
        return setStreamPercent(AudioManager.STREAM_RING, clamped, ensureMinOne = clamped > 0)
    }

    fun setNotificationPercent(percent: Int): Boolean {
        val clamped = percent.coerceIn(0, 100)
        if (clamped > 0 && runCatching { audioManager.ringerMode }.getOrDefault(AudioManager.RINGER_MODE_NORMAL) != AudioManager.RINGER_MODE_NORMAL) {
            safeSetRingerMode(AudioManager.RINGER_MODE_NORMAL)
        }
        return setStreamPercent(AudioManager.STREAM_NOTIFICATION, clamped, ensureMinOne = clamped > 0)
    }

    fun setMediaPercent(percent: Int): Boolean {
        return setStreamPercent(AudioManager.STREAM_MUSIC, percent.coerceIn(0, 100), ensureMinOne = false)
    }

    /**
     * Best-effort detection of which profile matches the phone's current hardware volume state.
     */
    fun detectMatchingProfile(
        live: LiveVolumeState,
        settings: SoundDeckSettings,
    ): SoundProfile {
        return when (live.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> SoundProfile.OFF
            AudioManager.RINGER_MODE_VIBRATE -> SoundProfile.VIBRATE
            else -> {
                val audibleProfiles = listOf(SoundProfile.LOUD, SoundProfile.MID, SoundProfile.SOFT)
                audibleProfiles.minByOrNull { profile ->
                    val preset = settings.presetFor(profile)
                    abs(live.ringPercent - preset.ringPercent) +
                        abs(live.notificationPercent - preset.notificationPercent) +
                        abs(live.mediaPercent - preset.mediaPercent)
                } ?: settings.activeProfile
            }
        }
    }

    private fun setStreamPercent(streamType: Int, percent: Int, ensureMinOne: Boolean): Boolean {
        return try {
            val max = safeGetMaxVolume(streamType)
            if (max <= 0) return false
            var target = ((percent / 100f) * max).roundToInt().coerceIn(0, max)
            if (ensureMinOne && target == 0 && max > 0) {
                target = 1
            }
            audioManager.setStreamVolume(streamType, target, 0)
            true
        } catch (_: SecurityException) {
            false
        } catch (_: IllegalArgumentException) {
            false
        }
    }

    private fun safeSetRingerMode(mode: Int): Boolean {
        return try {
            audioManager.ringerMode = mode
            true
        } catch (_: SecurityException) {
            false
        }
    }

    private fun safeGetVolume(streamType: Int): Int {
        return runCatching { audioManager.getStreamVolume(streamType) }.getOrDefault(0)
    }

    private fun safeGetMaxVolume(streamType: Int): Int {
        return runCatching { audioManager.getStreamMaxVolume(streamType) }.getOrDefault(7).coerceAtLeast(1)
    }

    @Suppress("DEPRECATION")
    private fun playSubtleTick(profile: SoundProfile) {
        if (profile == SoundProfile.OFF) return
        try {
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                manager?.defaultVibrator
            } else {
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return

            val duration = when (profile) {
                SoundProfile.VIBRATE -> 38L
                SoundProfile.LOUD -> 26L
                else -> 16L
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val effect = if (profile == SoundProfile.VIBRATE) {
                    VibrationEffect.createOneShot(duration, VibrationEffect.DEFAULT_AMPLITUDE)
                } else {
                    VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK)
                }
                vibrator.vibrate(effect)
            } else {
                vibrator.vibrate(duration)
            }
        } catch (_: SecurityException) {
            // Ignore if vibrator unavailable or blocked
        }
    }
}
