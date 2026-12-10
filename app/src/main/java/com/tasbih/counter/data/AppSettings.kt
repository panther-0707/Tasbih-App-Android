package com.tasbih.counter.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tasbih_settings")

class AppSettings(private val context: Context) {
    private val gson = Gson()

    companion object {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val VIBRATION_ENABLED = booleanPreferencesKey("vibration_enabled")
        val TOUCH_ANYWHERE_ENABLED = booleanPreferencesKey("touch_anywhere_enabled")
        val SHOW_DHIKR_DISPLAY = booleanPreferencesKey("show_dhikr_display")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val SHADE_MODE = booleanPreferencesKey("shade_mode")
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val GOAL_COUNT = intPreferencesKey("goal_count")
        val SELECTED_DHIKR = stringPreferencesKey("selected_dhikr")
        val CUSTOM_DHIKRS = stringPreferencesKey("custom_dhikrs")

        val goalPresets = listOf(33, 34, 99, 100, 500, 1000)

        /** Single source of truth so "Reset" and first launch agree. */
        val DEFAULT_THEME = LCDTheme.SEPIA
    }

    // ---- JSON helpers -------------------------------------------------------

    private fun decodeDhikr(json: String?): DhikrPhrase {
        if (json == null) return DhikrPhrase.defaultPhrases[0]
        return try {
            gson.fromJson(json, DhikrPhrase::class.java) ?: DhikrPhrase.defaultPhrases[0]
        } catch (e: Exception) {
            DhikrPhrase.defaultPhrases[0]
        }
    }

    private fun decodeDhikrList(json: String?): List<DhikrPhrase> {
        if (json == null) return emptyList()
        return try {
            val type = object : TypeToken<List<DhikrPhrase>>() {}.type
            gson.fromJson<List<DhikrPhrase>>(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    // ---- Settings flows -----------------------------------------------------

    val soundEnabled: Flow<Boolean> = context.dataStore.data.map { it[SOUND_ENABLED] ?: true }
    val vibrationEnabled: Flow<Boolean> = context.dataStore.data.map { it[VIBRATION_ENABLED] ?: true }
    val touchAnywhereEnabled: Flow<Boolean> = context.dataStore.data.map { it[TOUCH_ANYWHERE_ENABLED] ?: true }
    val showDhikrDisplay: Flow<Boolean> = context.dataStore.data.map { it[SHOW_DHIKR_DISPLAY] ?: true }
    val darkMode: Flow<Boolean> = context.dataStore.data.map { it[DARK_MODE] ?: true }
    val shadeMode: Flow<Boolean> = context.dataStore.data.map { it[SHADE_MODE] ?: false }
    val goalCount: Flow<Int> = context.dataStore.data.map { it[GOAL_COUNT] ?: 100 }

    val selectedTheme: Flow<LCDTheme> = context.dataStore.data.map { prefs ->
        val themeName = prefs[SELECTED_THEME] ?: DEFAULT_THEME.name
        try { LCDTheme.valueOf(themeName) } catch (e: Exception) { DEFAULT_THEME }
    }

    val selectedDhikr: Flow<DhikrPhrase> = context.dataStore.data.map { prefs ->
        decodeDhikr(prefs[SELECTED_DHIKR])
    }

    val customDhikrs: Flow<List<DhikrPhrase>> = context.dataStore.data.map { prefs ->
        decodeDhikrList(prefs[CUSTOM_DHIKRS])
    }

    // ---- Setters ------------------------------------------------------------

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.dataStore.edit { it[SOUND_ENABLED] = enabled }
    }

    suspend fun setVibrationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[VIBRATION_ENABLED] = enabled }
    }

    suspend fun setTouchAnywhereEnabled(enabled: Boolean) {
        context.dataStore.edit { it[TOUCH_ANYWHERE_ENABLED] = enabled }
    }

    suspend fun setShowDhikrDisplay(enabled: Boolean) {
        context.dataStore.edit { it[SHOW_DHIKR_DISPLAY] = enabled }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun setShadeMode(enabled: Boolean) {
        context.dataStore.edit { it[SHADE_MODE] = enabled }
    }

    suspend fun setGoalCount(count: Int) {
        context.dataStore.edit { it[GOAL_COUNT] = count }
    }

    suspend fun setSelectedTheme(theme: LCDTheme) {
        context.dataStore.edit { it[SELECTED_THEME] = theme.name }
    }

    suspend fun setSelectedDhikr(dhikr: DhikrPhrase) {
        context.dataStore.edit { it[SELECTED_DHIKR] = gson.toJson(dhikr) }
    }

    // ---- Custom dhikr list (read-modify-write inside one transaction) -------

    suspend fun addCustomDhikr(dhikr: DhikrPhrase) {
        context.dataStore.edit { prefs ->
            val list = decodeDhikrList(prefs[CUSTOM_DHIKRS])
            prefs[CUSTOM_DHIKRS] = gson.toJson(listOf(dhikr) + list)
        }
    }

    suspend fun updateCustomDhikr(dhikr: DhikrPhrase) {
        context.dataStore.edit { prefs ->
            val list = decodeDhikrList(prefs[CUSTOM_DHIKRS])
            prefs[CUSTOM_DHIKRS] = gson.toJson(list.map { if (it.id == dhikr.id) dhikr else it })

            // If the dhikr being edited is the active one, keep the active copy in sync
            // (otherwise the home screen keeps showing the old text).
            val selectedJson = prefs[SELECTED_DHIKR]
            if (selectedJson != null && decodeDhikr(selectedJson).id == dhikr.id) {
                prefs[SELECTED_DHIKR] = gson.toJson(dhikr)
            }
        }
    }

    suspend fun deleteCustomDhikr(dhikr: DhikrPhrase) {
        context.dataStore.edit { prefs ->
            val list = decodeDhikrList(prefs[CUSTOM_DHIKRS])
            prefs[CUSTOM_DHIKRS] = gson.toJson(list.filter { it.id != dhikr.id })

            // Deleting the active dhikr falls back to the first preset.
            val selectedJson = prefs[SELECTED_DHIKR]
            if (selectedJson != null && decodeDhikr(selectedJson).id == dhikr.id) {
                prefs[SELECTED_DHIKR] = gson.toJson(DhikrPhrase.defaultPhrases[0])
            }
        }
    }

    suspend fun resetToDefaults() {
        context.dataStore.edit { prefs ->
            prefs[SOUND_ENABLED] = true
            prefs[VIBRATION_ENABLED] = true
            prefs[TOUCH_ANYWHERE_ENABLED] = true
            prefs[SHOW_DHIKR_DISPLAY] = true
            prefs[DARK_MODE] = true
            prefs[SHADE_MODE] = false
            prefs[GOAL_COUNT] = 100
            prefs[SELECTED_THEME] = DEFAULT_THEME.name
            prefs[SELECTED_DHIKR] = gson.toJson(DhikrPhrase.defaultPhrases[0])
        }
    }
}
