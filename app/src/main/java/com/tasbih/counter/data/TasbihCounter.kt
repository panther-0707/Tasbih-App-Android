package com.tasbih.counter.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.counterDataStore: DataStore<Preferences> by preferencesDataStore(name = "tasbih_counter")

class TasbihCounter(private val context: Context) {
    companion object {
        const val MAX_COUNT = 999999
        
        private val COUNT = intPreferencesKey("count")
        private val SETS_COMPLETED = intPreferencesKey("sets_completed")
        private val TODAY_COUNT = intPreferencesKey("today_count")
        private val CONTINUE_MODE = booleanPreferencesKey("continue_mode")
    }
    
    val count: Flow<Int> = context.counterDataStore.data.map { it[COUNT] ?: 0 }
    val setsCompleted: Flow<Int> = context.counterDataStore.data.map { it[SETS_COMPLETED] ?: 0 }
    val todayCount: Flow<Int> = context.counterDataStore.data.map { it[TODAY_COUNT] ?: 0 }
    val continueMode: Flow<Boolean> = context.counterDataStore.data.map { it[CONTINUE_MODE] ?: false }
    
    suspend fun increment(currentCount: Int, currentTodayCount: Int, currentSets: Int, goal: Int, inContinueMode: Boolean): IncrementResult {
        // Check if at max count
        if (currentCount >= MAX_COUNT) {
            context.counterDataStore.edit { prefs ->
                prefs[COUNT] = 0
                prefs[CONTINUE_MODE] = false
            }
            return IncrementResult(0, currentTodayCount, currentSets, false, false)
        }
        
        val newCount = currentCount + 1
        val newTodayCount = currentTodayCount + 1
        var newSets = currentSets
        var goalReached = false
        
        // Check if goal reached (only when not in continue mode)
        if (!inContinueMode && newCount >= goal) {
            goalReached = true
            newSets = currentSets + 1
        }
        
        context.counterDataStore.edit { prefs ->
            prefs[COUNT] = newCount
            prefs[TODAY_COUNT] = newTodayCount
            prefs[SETS_COMPLETED] = newSets
        }
        
        return IncrementResult(newCount, newTodayCount, newSets, goalReached, inContinueMode)
    }
    
    suspend fun decrement(currentCount: Int, currentTodayCount: Int) {
        if (currentCount > 0) {
            context.counterDataStore.edit { prefs ->
                prefs[COUNT] = currentCount - 1
                prefs[TODAY_COUNT] = maxOf(0, currentTodayCount - 1)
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
