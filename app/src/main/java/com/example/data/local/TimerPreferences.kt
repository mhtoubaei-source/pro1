package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "rahnegar_prefs")

enum class TimerMode(val titleFa: String) {
    STOPWATCH("زمان‌سنج آزاد"),
    POMODORO("تایمر هدف");

    companion object {
        fun fromName(raw: String): TimerMode =
            entries.firstOrNull { it.name == raw } ?: STOPWATCH
    }
}

data class ActiveTimerSnapshot(
    val isActive: Boolean = false,
    val isRunning: Boolean = false,
    val accumulatedSeconds: Long = 0L,
    val lastResumedAtMillis: Long = 0L,
    val planId: Long? = null,
    val title: String = "",
    val category: PlanCategory = PlanCategory.ACADEMIC,
    val mode: TimerMode = TimerMode.STOPWATCH,
    val targetDurationSeconds: Long = 25 * 60L,
) {
    fun currentElapsedSeconds(nowMillis: Long = System.currentTimeMillis()): Long {
        if (!isActive) return 0L
        return if (isRunning && lastResumedAtMillis > 0L) {
            val delta = ((nowMillis - lastResumedAtMillis) / 1000L).coerceAtLeast(0L)
            accumulatedSeconds + delta
        } else {
            accumulatedSeconds
        }
    }
}

class TimerPreferences(private val context: Context) {

    private object Keys {
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        val TIMER_ACTIVE = booleanPreferencesKey("timer_active")
        val TIMER_RUNNING = booleanPreferencesKey("timer_running")
        val TIMER_ACCUMULATED_SEC = longPreferencesKey("timer_accumulated_sec")
        val TIMER_LAST_RESUMED_MS = longPreferencesKey("timer_last_resumed_ms")
        val TIMER_PLAN_ID = longPreferencesKey("timer_plan_id")
        val TIMER_TITLE = stringPreferencesKey("timer_title")
        val TIMER_CATEGORY = stringPreferencesKey("timer_category")
        val TIMER_MODE = stringPreferencesKey("timer_mode")
        val TIMER_TARGET_SEC = longPreferencesKey("timer_target_sec")
    }

    val dailyGoalMinutes: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.DAILY_GOAL_MINUTES] ?: 240 // Default 4 hours/day
    }

    val activeTimer: Flow<ActiveTimerSnapshot> = context.dataStore.data.map { prefs ->
        val rawPlanId = prefs[Keys.TIMER_PLAN_ID] ?: -1L
        ActiveTimerSnapshot(
            isActive = prefs[Keys.TIMER_ACTIVE] ?: false,
            isRunning = prefs[Keys.TIMER_RUNNING] ?: false,
            accumulatedSeconds = prefs[Keys.TIMER_ACCUMULATED_SEC] ?: 0L,
            lastResumedAtMillis = prefs[Keys.TIMER_LAST_RESUMED_MS] ?: 0L,
            planId = if (rawPlanId > 0L) rawPlanId else null,
            title = prefs[Keys.TIMER_TITLE] ?: "",
            category = PlanCategory.fromName(prefs[Keys.TIMER_CATEGORY] ?: PlanCategory.ACADEMIC.name),
            mode = TimerMode.fromName(prefs[Keys.TIMER_MODE] ?: TimerMode.STOPWATCH.name),
            targetDurationSeconds = prefs[Keys.TIMER_TARGET_SEC] ?: (25 * 60L),
        )
    }

    suspend fun setDailyGoalMinutes(minutes: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(15, 960)
        }
    }

    suspend fun saveTimerSnapshot(snapshot: ActiveTimerSnapshot) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TIMER_ACTIVE] = snapshot.isActive
            prefs[Keys.TIMER_RUNNING] = snapshot.isRunning
            prefs[Keys.TIMER_ACCUMULATED_SEC] = snapshot.accumulatedSeconds
            prefs[Keys.TIMER_LAST_RESUMED_MS] = snapshot.lastResumedAtMillis
            prefs[Keys.TIMER_PLAN_ID] = snapshot.planId ?: -1L
            prefs[Keys.TIMER_TITLE] = snapshot.title
            prefs[Keys.TIMER_CATEGORY] = snapshot.category.name
            prefs[Keys.TIMER_MODE] = snapshot.mode.name
            prefs[Keys.TIMER_TARGET_SEC] = snapshot.targetDurationSeconds
        }
    }

    suspend fun clearTimer() {
        saveTimerSnapshot(ActiveTimerSnapshot())
    }
}
