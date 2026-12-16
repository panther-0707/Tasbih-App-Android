package com.tasbih.counter.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

private val Context.counterDataStore: DataStore<Preferences> by preferencesDataStore(name = "tasbih_counter")

class TasbihCounter(private val context: Context) {
    companion object {
        const val MAX_COUNT = 999999

        private val COUNT = intPreferencesKey("count")
        private val SETS_COMPLETED = intPreferencesKey("sets_completed")
        private val TODAY_COUNT = intPreferencesKey("today_count")
        private val TODAY_DATE = stringPreferencesKey("today_date")
        private val CONTINUE_MODE = booleanPreferencesKey("continue_mode")

        private fun today(): String = LocalDate.now().toString()
    }

    val count: Flow<Int> = context.counterDataStore.data.map { it[COUNT] ?: 0 }
    val setsCompleted: Flow<Int> = context.counterDataStore.data.map { it[SETS_COMPLETED] ?: 0 }
    val continueMode: Flow<Boolean> = context.counterDataStore.data.map { it[CONTINUE_MODE] ?: false }

    /** Taps made today. Rolls back to 0 automatically when the date changes. */
    val todayCount: Flow<Int> = context.counterDataStore.data.map { prefs ->
        if (prefs[TODAY_DATE] == today()) prefs[TODAY_COUNT] ?: 0 else 0
    }

    /**
     * Adds one to the counter.
     *
     * Everything is read and written inside a single DataStore transaction, so rapid
     * taps can never overwrite each other with a stale value (the previous version
     * passed in values captured from the UI, which could lose counts when tapping fast).
     */
    suspend fun increment(goal: Int): IncrementResult {
        var result = IncrementResult(0, 0, 0, false, false)

        context.counterDataStore.edit { prefs ->
            val day = today()
            val todayBase = if (prefs[TODAY_DATE] == day) prefs[TODAY_COUNT] ?: 0 else 0
            val current = prefs[COUNT] ?: 0
            val sets = prefs[SETS_COMPLETED] ?: 0
            val inContinueMode = prefs[CONTINUE_MODE] ?: false
            result = calculateIncrementResult(current, todayBase, sets, inContinueMode, goal)

            prefs[COUNT] = result.count
            prefs[TODAY_DATE] = day
            prefs[TODAY_COUNT] = result.todayCount
            prefs[SETS_COMPLETED] = result.sets
            prefs[CONTINUE_MODE] = result.continueMode
        }
        return result
    }

    suspend fun decrement() {
        context.counterDataStore.edit { prefs ->
            val current = prefs[COUNT] ?: 0
            if (current > 0) {
                val day = today()
                val todayBase = if (prefs[TODAY_DATE] == day) prefs[TODAY_COUNT] ?: 0 else 0
                prefs[COUNT] = current - 1
                prefs[TODAY_DATE] = day
                prefs[TODAY_COUNT] = maxOf(0, todayBase - 1)
            }
        }
    }

    suspend fun reset() {
        context.counterDataStore.edit { prefs ->
            prefs[COUNT] = 0
            prefs[CONTINUE_MODE] = false
        }
    }

    suspend fun continueAfterGoal() {
        context.counterDataStore.edit { prefs ->
            prefs[CONTINUE_MODE] = true
        }
    }

    suspend fun resetAfterGoal() {
        context.counterDataStore.edit { prefs ->
            prefs[COUNT] = 0
            prefs[CONTINUE_MODE] = false
        }
    }

    suspend fun resetSession() {
        context.counterDataStore.edit { prefs ->
            prefs[COUNT] = 0
            prefs[SETS_COMPLETED] = 0
            prefs[TODAY_COUNT] = 0
            prefs[CONTINUE_MODE] = false
        }
    }
}

data class IncrementResult(
    val count: Int,
    val todayCount: Int,
    val sets: Int,
    val goalReached: Boolean,
    val continueMode: Boolean
)

internal fun calculateIncrementResult(
    current: Int,
    todayCount: Int,
    sets: Int,
    continueMode: Boolean,
    goal: Int
): IncrementResult {
    val newTodayCount = todayCount + 1
    if (current >= TasbihCounter.MAX_COUNT) {
        return IncrementResult(
            count = 0,
            todayCount = newTodayCount,
            sets = sets,
            goalReached = false,
            continueMode = false
        )
    }

    val newCount = current + 1
    val goalReached = !continueMode && current < goal && newCount >= goal
    return IncrementResult(
        count = newCount,
        todayCount = newTodayCount,
        sets = if (goalReached) sets + 1 else sets,
        goalReached = goalReached,
        continueMode = continueMode
    )
}
