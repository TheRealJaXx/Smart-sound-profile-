package com.example.scheduler

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

/**
 * Schedules and cancels recurring SoundDeck profile alarms via [AlarmManager].
 * On Android 12+, uses exact alarms when permitted and falls back gracefully to
 * Doze-safe [AlarmManager.setAndAllowWhileIdle] otherwise.
 */
object SoundScheduleManager {

    const val ACTION_APPLY_SCHEDULE = "com.example.action.APPLY_SCHEDULED_PROFILE"
    const val EXTRA_SCHEDULE_ID = "extra_schedule_id"

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        return alarmManager.canScheduleExactAlarms()
    }

    fun scheduleNext(context: Context, schedule: SoundSchedule) {
        cancel(context, schedule.id)
        if (!schedule.enabled || schedule.daysOfWeek.isEmpty()) return

        val triggerAt = schedule.nextTriggerMillis() ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, schedule.id)

        try {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                pendingIntent,
            )
        }
    }

    fun cancel(context: Context, scheduleId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context, scheduleId)
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun rescheduleAll(context: Context) {
        val repo = SoundScheduleRepository.getInstance(context)
        repo.getAllSnapshot().forEach { schedule ->
            if (schedule.enabled) {
                scheduleNext(context, schedule)
            } else {
                cancel(context, schedule.id)
            }
        }
    }

    fun findNextUpcoming(schedules: List<SoundSchedule>, nowMillis: Long = System.currentTimeMillis()): Pair<SoundSchedule, Long>? {
        return schedules
            .asSequence()
            .filter { it.enabled }
            .mapNotNull { schedule ->
                schedule.nextTriggerMillis(nowMillis)?.let { schedule to it }
            }
            .minByOrNull { it.second }
    }

    private fun buildPendingIntent(context: Context, scheduleId: String): PendingIntent {
        val intent = Intent(context, SoundScheduleReceiver::class.java).apply {
            action = ACTION_APPLY_SCHEDULE
            putExtra(EXTRA_SCHEDULE_ID, scheduleId)
        }
        val requestCode = scheduleId.hashCode() and 0x7FFFFFFF
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
