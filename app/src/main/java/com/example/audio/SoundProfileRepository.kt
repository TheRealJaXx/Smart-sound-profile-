package com.example.audio

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Synchronous SharedPreferences-backed store shared safely by both the Compose UI
 * and home screen AppWidgetProvider BroadcastReceivers.
 */
class SoundProfileRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<SoundDeckSettings> = _settings.asStateFlow()

    fun getSettingsSnapshot(): SoundDeckSettings = loadSettings()

    fun getActiveProfile(): SoundProfile {
        val raw = prefs.getString(KEY_ACTIVE_PROFILE, null)
        return SoundProfile.fromId(raw) ?: SoundProfile.MID
    }

    fun setActiveProfile(profile: SoundProfile) {
        prefs.edit().putString(KEY_ACTIVE_PROFILE, profile.id).apply()
        refreshFlow()
    }

    fun getPreset(profile: SoundProfile): ProfilePreset {
        val defaults = profile.defaultPreset()
        return ProfilePreset(
            ringPercent = prefs.getInt(ringKey(profile), defaults.ringPercent),
            notificationPercent = prefs.getInt(notifKey(profile), defaults.notificationPercent),
            mediaPercent = prefs.getInt(mediaKey(profile), defaults.mediaPercent),
        ).clamped()
    }

    fun savePreset(profile: SoundProfile, preset: ProfilePreset) {
        val safe = preset.clamped()
        prefs.edit()
            .putInt(ringKey(profile), safe.ringPercent)
            .putInt(notifKey(profile), safe.notificationPercent)
            .putInt(mediaKey(profile), safe.mediaPercent)
            .apply()
        refreshFlow()
    }

    fun resetAllPresets() {
        val editor = prefs.edit()
        SoundProfile.entries.forEach { profile ->
            val d = profile.defaultPreset()
            editor.putInt(ringKey(profile), d.ringPercent)
            editor.putInt(notifKey(profile), d.notificationPercent)
            editor.putInt(mediaKey(profile), d.mediaPercent)
        }
        editor.apply()
        refreshFlow()
    }

    fun setWidgetThemeMode(mode: WidgetThemeMode) {
        prefs.edit().putString(KEY_WIDGET_THEME, mode.id).apply()
        refreshFlow()
    }

    fun setShowWidgetLabels(show: Boolean) {
        prefs.edit().putBoolean(KEY_WIDGET_SHOW_LABELS, show).apply()
        refreshFlow()
    }

    fun setHapticsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTICS_ENABLED, enabled).apply()
        refreshFlow()
    }

    fun refreshFlow() {
        _settings.value = loadSettings()
    }

    private fun loadSettings(): SoundDeckSettings {
        val presets = SoundProfile.entries.associateWith { getPreset(it) }
        return SoundDeckSettings(
            activeProfile = getActiveProfile(),
            presets = presets,
            widgetThemeMode = WidgetThemeMode.fromId(prefs.getString(KEY_WIDGET_THEME, null)),
            showWidgetLabels = prefs.getBoolean(KEY_WIDGET_SHOW_LABELS, true),
            hapticsEnabled = prefs.getBoolean(KEY_HAPTICS_ENABLED, true),
        )
    }

    companion object {
        private const val PREFS_NAME = "sound_deck_prefs"
        private const val KEY_ACTIVE_PROFILE = "active_profile"
        private const val KEY_WIDGET_THEME = "widget_theme"
        private const val KEY_WIDGET_SHOW_LABELS = "widget_show_labels"
        private const val KEY_HAPTICS_ENABLED = "haptics_enabled"

        private fun ringKey(p: SoundProfile) = "preset_${p.id}_ring"
        private fun notifKey(p: SoundProfile) = "preset_${p.id}_notif"
        private fun mediaKey(p: SoundProfile) = "preset_${p.id}_media"

        @Volatile
        private var instance: SoundProfileRepository? = null

        fun getInstance(context: Context): SoundProfileRepository {
            return instance ?: synchronized(this) {
                instance ?: SoundProfileRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
