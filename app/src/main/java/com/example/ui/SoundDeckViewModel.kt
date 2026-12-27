package com.example.ui

import android.app.Application
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.audio.LiveVolumeState
import com.example.audio.ProfilePreset
import com.example.audio.SoundController
import com.example.audio.SoundDeckSettings
import com.example.audio.SoundProfile
import com.example.audio.SoundProfileRepository
import com.example.audio.WidgetThemeMode
import com.example.scheduler.SoundSchedule
import com.example.scheduler.SoundScheduleManager
import com.example.scheduler.SoundScheduleRepository
import com.example.widget.SoundDeckCompactWidgetProvider
import com.example.widget.SoundDeckWidgetProvider
import com.example.widget.SoundDeckWidgetUpdater
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WidgetPreviewStyle(val label: String) {
    BAR("Bar 4×1"),
    COMPACT("Deck 3×2"),
}

data class SoundDeckUiState(
    val settings: SoundDeckSettings = SoundDeckSettings(),
    val liveVolume: LiveVolumeState = LiveVolumeState(),
    val detectedProfile: SoundProfile = SoundProfile.MID,
    val previewStyle: WidgetPreviewStyle = WidgetPreviewStyle.BAR,
    val schedules: List<SoundSchedule> = emptyList(),
    val canScheduleExactAlarms: Boolean = true,
) {
    val nextUpcomingSchedule: Pair<SoundSchedule, Long>?
        get() = SoundScheduleManager.findNextUpcoming(schedules)
    val activePreset: ProfilePreset
        get() = settings.presetFor(detectedProfile)

    /** True when the live hardware sliders diverge from the active profile's saved preset. */
    val isLiveDivergedFromPreset: Boolean
        get() {
            val preset = activePreset
            return when (detectedProfile) {
                SoundProfile.LOUD, SoundProfile.MID, SoundProfile.SOFT -> {
                    kotlin.math.abs(liveVolume.ringPercent - preset.ringPercent) > 8 ||
                        kotlin.math.abs(liveVolume.notificationPercent - preset.notificationPercent) > 8 ||
                        kotlin.math.abs(liveVolume.mediaPercent - preset.mediaPercent) > 8
                }
                SoundProfile.VIBRATE, SoundProfile.OFF -> {
                    kotlin.math.abs(liveVolume.mediaPercent - preset.mediaPercent) > 8
                }
            }
        }
}

sealed interface SoundDeckEvent {
    data class ShowMessage(val message: String, val showGrantDndAction: Boolean = false) : SoundDeckEvent
}

class SoundDeckViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = SoundProfileRepository.getInstance(application)
    private val scheduleRepo = SoundScheduleRepository.getInstance(application)
    private val controller = SoundController(application)

    private val _uiState = MutableStateFlow(buildUiState())
    val uiState: StateFlow<SoundDeckUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<SoundDeckEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<SoundDeckEvent> = _events.asSharedFlow()

    init {
        viewModelScope.launch {
            repo.settings.collect { settings ->
                val live = controller.readLiveVolumeState()
                _uiState.update { current ->
                    current.copy(
                        settings = settings,
                        liveVolume = live,
                        detectedProfile = controller.detectMatchingProfile(live, settings),
                    )
                }
            }
        }
        viewModelScope.launch {
            scheduleRepo.schedules.collect { schedules ->
                _uiState.update { current ->
                    current.copy(
                        schedules = schedules,
                        canScheduleExactAlarms = SoundScheduleManager.canScheduleExactAlarms(getApplication()),
                    )
                }
            }
        }
    }

    fun refreshFromSystem() {
        repo.refreshFlow()
        scheduleRepo.refreshFlow()
        val settings = repo.getSettingsSnapshot()
        val live = controller.readLiveVolumeState()
        _uiState.update { current ->
            current.copy(
                settings = settings,
                liveVolume = live,
                detectedProfile = controller.detectMatchingProfile(live, settings),
                schedules = scheduleRepo.getAllSnapshot(),
                canScheduleExactAlarms = SoundScheduleManager.canScheduleExactAlarms(getApplication()),
            )
        }
    }

    fun selectProfile(profile: SoundProfile) {
        val settings = repo.getSettingsSnapshot()
        val preset = settings.presetFor(profile)
        val result = controller.applyProfile(
            profile = profile,
            preset = preset,
            triggerHaptic = settings.hapticsEnabled,
        )
        repo.setActiveProfile(profile)
        val live = controller.readLiveVolumeState()
        _uiState.update { current ->
            current.copy(
                settings = repo.getSettingsSnapshot(),
                liveVolume = live,
                detectedProfile = if (result.needsDndPermission && profile == SoundProfile.OFF) {
                    controller.detectMatchingProfile(live, repo.getSettingsSnapshot())
                } else {
                    profile
                },
            )
        }
        SoundDeckWidgetUpdater.updateAllWidgets(getApplication())

        if (result.needsDndPermission) {
            _events.tryEmit(
                SoundDeckEvent.ShowMessage(
                    message = getApplication<Application>().getString(R.string.dnd_missing_toast),
                    showGrantDndAction = true,
                ),
            )
        }
    }

    fun setLiveRingPercent(percent: Int) {
        controller.setRingPercent(percent)
        syncLiveAndWidgets()
    }

    fun setLiveNotificationPercent(percent: Int) {
        controller.setNotificationPercent(percent)
        syncLiveAndWidgets()
    }

    fun setLiveMediaPercent(percent: Int) {
        controller.setMediaPercent(percent)
        syncLiveAndWidgets()
    }

    fun saveCurrentLevelsToActiveProfile() {
        val state = _uiState.value
        val target = state.detectedProfile
        val currentPreset = state.settings.presetFor(target)
        val updated = if (target.controlsRingAndNotifVolume) {
            ProfilePreset(
                ringPercent = state.liveVolume.ringPercent,
                notificationPercent = state.liveVolume.notificationPercent,
                mediaPercent = state.liveVolume.mediaPercent,
            )
        } else {
            currentPreset.copy(mediaPercent = state.liveVolume.mediaPercent)
        }
        repo.savePreset(target, updated)
        SoundDeckWidgetUpdater.updateAllWidgets(getApplication())
        _events.tryEmit(SoundDeckEvent.ShowMessage("Saved levels to ${target.displayLabel}"))
    }

    fun updatePreset(profile: SoundProfile, preset: ProfilePreset) {
        repo.savePreset(profile, preset)
        SoundDeckWidgetUpdater.updateAllWidgets(getApplication())
    }

    fun resetAllPresets() {
        repo.resetAllPresets()
        SoundDeckWidgetUpdater.updateAllWidgets(getApplication())
        _events.tryEmit(SoundDeckEvent.ShowMessage("Default profile levels restored"))
    }

    fun setWidgetThemeMode(mode: WidgetThemeMode) {
        repo.setWidgetThemeMode(mode)
        SoundDeckWidgetUpdater.updateAllWidgets(getApplication())
    }

    fun setShowWidgetLabels(show: Boolean) {
        repo.setShowWidgetLabels(show)
        SoundDeckWidgetUpdater.updateAllWidgets(getApplication())
    }

    fun setHapticsEnabled(enabled: Boolean) {
        repo.setHapticsEnabled(enabled)
    }

    fun setPreviewStyle(style: WidgetPreviewStyle) {
        _uiState.update { it.copy(previewStyle = style) }
    }

    fun requestPinWidget(style: WidgetPreviewStyle) {
        val app = getApplication<Application>()
        val manager = AppWidgetManager.getInstance(app)
        val providerClass = when (style) {
            WidgetPreviewStyle.BAR -> SoundDeckWidgetProvider::class.java
            WidgetPreviewStyle.COMPACT -> SoundDeckCompactWidgetProvider::class.java
        }
        val component = ComponentName(app, providerClass)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && manager.isRequestPinAppWidgetSupported) {
            val requested = manager.requestPinAppWidget(component, null, null)
            if (!requested) {
                _events.tryEmit(SoundDeckEvent.ShowMessage(app.getString(R.string.widget_pin_unsupported)))
            }
        } else {
            _events.tryEmit(SoundDeckEvent.ShowMessage(app.getString(R.string.widget_pin_unsupported)))
        }
    }

    fun saveSchedule(schedule: SoundSchedule) {
        scheduleRepo.upsert(schedule)
        SoundScheduleManager.scheduleNext(getApplication(), schedule)
        _events.tryEmit(SoundDeckEvent.ShowMessage("Scheduled ${schedule.profile.displayLabel}"))
    }

    fun toggleSchedule(scheduleId: String, enabled: Boolean) {
        val updated = scheduleRepo.setEnabled(scheduleId, enabled) ?: return
        if (enabled) {
            SoundScheduleManager.scheduleNext(getApplication(), updated)
        } else {
            SoundScheduleManager.cancel(getApplication(), scheduleId)
        }
    }

    fun deleteSchedule(scheduleId: String) {
        SoundScheduleManager.cancel(getApplication(), scheduleId)
        scheduleRepo.delete(scheduleId)
        _events.tryEmit(SoundDeckEvent.ShowMessage("Schedule removed"))
    }

    private fun syncLiveAndWidgets() {
        val live = controller.readLiveVolumeState()
        val settings = repo.getSettingsSnapshot()
        _uiState.update { current ->
            current.copy(
                liveVolume = live,
                detectedProfile = controller.detectMatchingProfile(live, settings),
            )
        }
        SoundDeckWidgetUpdater.updateAllWidgets(getApplication())
    }

    private fun buildUiState(): SoundDeckUiState {
        val settings = repo.getSettingsSnapshot()
        val live = controller.readLiveVolumeState()
        return SoundDeckUiState(
            settings = settings,
            liveVolume = live,
            detectedProfile = controller.detectMatchingProfile(live, settings),
            schedules = scheduleRepo.getAllSnapshot(),
            canScheduleExactAlarms = SoundScheduleManager.canScheduleExactAlarms(getApplication()),
        )
    }
}
