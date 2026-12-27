package com.example.scheduler

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.audio.SoundController
import com.example.audio.SoundProfileRepository
import com.example.widget.SoundDeckWidgetUpdater

/**
 * Triggered by AlarmManager when a scheduled profile rule fires.
 * Applies strictly Ring, Notification, and Media — Alarms are never touched —
 * refreshes home screen widgets, and schedules the next recurring run.
 */
class SoundScheduleReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != SoundScheduleManager.ACTION_APPLY_SCHEDULE) return
        val scheduleId = intent.getStringExtra(SoundScheduleManager.EXTRA_SCHEDULE_ID) ?: return

        val scheduleRepo = SoundScheduleRepository.getInstance(context)
        val schedule = scheduleRepo.getById(scheduleId) ?: return
        if (!schedule.enabled) return

        val profileRepo = SoundProfileRepository.getInstance(context)
        val controller = SoundController(context)
        val settings = profileRepo.getSettingsSnapshot()

        controller.applyProfile(
            profile = schedule.profile,
            preset = settings.presetFor(schedule.profile),
            triggerHaptic = false,
        )
        profileRepo.setActiveProfile(schedule.profile)
        SoundDeckWidgetUpdater.updateAllWidgets(context)

        // Queue the next matching day automatically
        SoundScheduleManager.scheduleNext(context, schedule)
    }
}
