package com.example.scheduler

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray

/**
 * SharedPreferences-backed store for recurring SoundDeck profile schedules.
 * Safe to access synchronously from AlarmManager receivers and reactively from Compose UI.
 */
class SoundScheduleRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _schedules = MutableStateFlow(loadSchedules())
    val schedules: StateFlow<List<SoundSchedule>> = _schedules.asStateFlow()

    fun getAllSnapshot(): List<SoundSchedule> = loadSchedules()

    fun getById(id: String): SoundSchedule? = loadSchedules().firstOrNull { it.id == id }

    fun upsert(schedule: SoundSchedule) {
        val current = loadSchedules().toMutableList()
        val index = current.indexOfFirst { it.id == schedule.id }
        if (index >= 0) {
            current[index] = schedule
        } else {
            current.add(schedule)
        }
        persist(sortSchedules(current))
    }

    fun setEnabled(id: String, enabled: Boolean): SoundSchedule? {
        val current = loadSchedules().toMutableList()
        val index = current.indexOfFirst { it.id == id }
        if (index < 0) return null
        val updated = current[index].copy(enabled = enabled)
        current[index] = updated
        persist(sortSchedules(current))
        return updated
    }

    fun delete(id: String) {
        val filtered = loadSchedules().filterNot { it.id == id }
        persist(sortSchedules(filtered))
    }

    fun refreshFlow() {
        _schedules.value = loadSchedules()
    }

    private fun sortSchedules(list: List<SoundSchedule>): List<SoundSchedule> =
        list.sortedWith(compareBy<SoundSchedule> { it.hour }.thenBy { it.minute }.thenBy { it.label })

    private fun persist(list: List<SoundSchedule>) {
        val array = JSONArray()
        list.forEach { array.put(it.toJson()) }
        prefs.edit().putString(KEY_SCHEDULES, array.toString()).apply()
        _schedules.value = list
    }

    private fun loadSchedules(): List<SoundSchedule> {
        val raw = prefs.getString(KEY_SCHEDULES, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            val result = mutableListOf<SoundSchedule>()
            for (i in 0 until array.length()) {
                val obj = array.optJSONObject(i) ?: continue
                SoundSchedule.fromJson(obj)?.let { result.add(it) }
            }
            sortSchedules(result)
        }.getOrDefault(emptyList())
    }

    companion object {
        private const val PREFS_NAME = "sound_deck_schedules"
        private const val KEY_SCHEDULES = "schedules_json"

        @Volatile
        private var instance: SoundScheduleRepository? = null

        fun getInstance(context: Context): SoundScheduleRepository {
            return instance ?: synchronized(this) {
                instance ?: SoundScheduleRepository(context.applicationContext).also { instance = it }
            }
        }
    }
}
