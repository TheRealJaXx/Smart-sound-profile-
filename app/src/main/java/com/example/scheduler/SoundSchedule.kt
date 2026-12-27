package com.example.scheduler

import com.example.audio.SoundProfile
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale
import java.util.UUID

/**
 * A recurring scheduled switch to one of the five SoundDeck profiles.
 * Uses [Calendar] day-of-week constants (MONDAY..SUNDAY).
 * Alarms (AudioManager.STREAM_ALARM) are never affected when a schedule fires.
 */
data class SoundSchedule(
    val id: String = UUID.randomUUID().toString(),
    val label: String,
    val profile: SoundProfile,
    val hour: Int,
    val minute: Int,
    val daysOfWeek: Set<Int>,
    val enabled: Boolean = true,
) {
    fun formattedTime(is24Hour: Boolean): String {
        val h = hour.coerceIn(0, 23)
        val m = minute.coerceIn(0, 59)
        return if (is24Hour) {
            String.format(Locale.getDefault(), "%02d:%02d", h, m)
        } else {
            val suffix = if (h < 12) "AM" else "PM"
            val hour12 = when {
                h == 0 -> 12
                h > 12 -> h - 12
                else -> h
            }
            String.format(Locale.getDefault(), "%d:%02d %s", hour12, m, suffix)
        }
    }

    fun daysSummary(): String {
        val sorted = ALL_DAYS_ORDER.filter { it in daysOfWeek }
        return when {
            sorted.size == 7 -> "Every day"
            sorted.toSet() == WEEKDAYS -> "Weekdays"
            sorted.toSet() == WEEKENDS -> "Weekends"
            sorted.isEmpty() -> "No days selected"
            else -> sorted.joinToString(" · ") { shortDayName(it) }
        }
    }

    /**
     * Returns the epoch millis of the next occurrence strictly after [nowMillis],
     * or null if no days are enabled.
     */
    fun nextTriggerMillis(nowMillis: Long = System.currentTimeMillis()): Long? {
        if (daysOfWeek.isEmpty()) return null
        val candidate = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(Calendar.MINUTE, minute.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Check today through +7 days for the earliest enabled day strictly in the future
        for (offset in 0..7) {
            val check = (candidate.clone() as Calendar).apply {
                if (offset > 0) add(Calendar.DAY_OF_YEAR, offset)
            }
            if (check.get(Calendar.DAY_OF_WEEK) in daysOfWeek && check.timeInMillis > nowMillis + 1_000L) {
                return check.timeInMillis
            }
        }
        return null
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("id", id)
        put("label", label)
        put("profile", profile.id)
        put("hour", hour)
        put("minute", minute)
        put("enabled", enabled)
        val daysArray = JSONArray()
        daysOfWeek.forEach { daysArray.put(it) }
        put("daysOfWeek", daysArray)
    }

    companion object {
        val ALL_DAYS_ORDER = listOf(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY,
            Calendar.SATURDAY,
            Calendar.SUNDAY,
        )

        val WEEKDAYS = setOf(
            Calendar.MONDAY,
            Calendar.TUESDAY,
            Calendar.WEDNESDAY,
            Calendar.THURSDAY,
            Calendar.FRIDAY,
        )

        val WEEKENDS = setOf(
            Calendar.SATURDAY,
            Calendar.SUNDAY,
        )

        val EVERY_DAY = ALL_DAYS_ORDER.toSet()

        fun dayInitial(day: Int): String = when (day) {
            Calendar.MONDAY -> "M"
            Calendar.TUESDAY -> "T"
            Calendar.WEDNESDAY -> "W"
            Calendar.THURSDAY -> "T"
            Calendar.FRIDAY -> "F"
            Calendar.SATURDAY -> "S"
            Calendar.SUNDAY -> "S"
            else -> "?"
        }

        fun shortDayName(day: Int): String = when (day) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            Calendar.SUNDAY -> "Sun"
            else -> ""
        }

        fun fromJson(obj: JSONObject): SoundSchedule? {
            return runCatching {
                val id = obj.getString("id")
                val label = obj.optString("label", "")
                val profile = SoundProfile.fromId(obj.getString("profile")) ?: return null
                val hour = obj.getInt("hour").coerceIn(0, 23)
                val minute = obj.getInt("minute").coerceIn(0, 59)
                val enabled = obj.optBoolean("enabled", true)
                val daysArray = obj.optJSONArray("daysOfWeek") ?: JSONArray()
                val days = mutableSetOf<Int>()
                for (i in 0 until daysArray.length()) {
                    val d = daysArray.optInt(i, -1)
                    if (d in ALL_DAYS_ORDER) days.add(d)
                }
                SoundSchedule(
                    id = id,
                    label = label,
                    profile = profile,
                    hour = hour,
                    minute = minute,
                    daysOfWeek = days,
                    enabled = enabled,
                )
            }.getOrNull()
        }

        fun formatNextRunRelative(
            triggerMillis: Long,
            is24Hour: Boolean,
            nowMillis: Long = System.currentTimeMillis(),
        ): String {
            val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val target = Calendar.getInstance().apply { timeInMillis = triggerMillis }
            val timeStr = String.format(
                Locale.getDefault(),
                if (is24Hour) "%02d:%02d" else "%d:%02d %s",
                if (is24Hour) target.get(Calendar.HOUR_OF_DAY) else when (val h = target.get(Calendar.HOUR_OF_DAY)) {
                    0 -> 12
                    in 1..12 -> h
                    else -> h - 12
                },
                target.get(Calendar.MINUTE),
                if (target.get(Calendar.HOUR_OF_DAY) < 12) "AM" else "PM",
            )

            val sameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
            if (sameDay) return "Today · $timeStr"

            val tomorrow = (now.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
            val isTomorrow = tomorrow.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
                tomorrow.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)
            if (isTomorrow) return "Tomorrow · $timeStr"

            val dayName = shortDayName(target.get(Calendar.DAY_OF_WEEK))
            return "$dayName · $timeStr"
        }
    }
}
