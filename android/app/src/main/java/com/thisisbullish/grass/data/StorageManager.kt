package com.thisisbullish.grass.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.util.Date

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "grass_settings")

class StorageManager(private val context: Context) {
    
    companion object {
        private val BLOCKED_APPS_KEY = stringSetPreferencesKey("grass_blocked_apps")
        private val IS_BLOCKING_KEY = booleanPreferencesKey("grass_is_blocking")
        private val SESSION_START_TIME_KEY = longPreferencesKey("grass_session_start_time")
        private val HAS_CONFIGURED_KEY = booleanPreferencesKey("grass_has_configured")
        private val TOTAL_FOCUS_TIME_KEY = longPreferencesKey("grass_total_focus_time")
        private val SESSION_COUNT_KEY = intPreferencesKey("grass_session_count")
        private val STRICT_MODE_KEY = booleanPreferencesKey("grass_strict_mode")
        
        @Volatile
        private var INSTANCE: StorageManager? = null
        
        fun getInstance(context: Context): StorageManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: StorageManager(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
    
    // Blocked Apps
    val blockedAppsFlow: Flow<Set<String>> = context.dataStore.data.map { preferences ->
        preferences[BLOCKED_APPS_KEY] ?: emptySet()
    }
    
    suspend fun saveBlockedApps(apps: Set<String>) {
        context.dataStore.edit { preferences ->
            preferences[BLOCKED_APPS_KEY] = apps
            preferences[HAS_CONFIGURED_KEY] = apps.isNotEmpty()
        }
    }
    
    suspend fun getBlockedApps(): Set<String> {
        return context.dataStore.data.first()[BLOCKED_APPS_KEY] ?: emptySet()
    }
    
    // Blocking State
    val isBlockingFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[IS_BLOCKING_KEY] ?: false
    }
    
    suspend fun setBlocking(isBlocking: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[IS_BLOCKING_KEY] = isBlocking
            if (isBlocking) {
                preferences[SESSION_START_TIME_KEY] = System.currentTimeMillis()
            }
        }
    }
    
    suspend fun isBlocking(): Boolean {
        return context.dataStore.data.first()[IS_BLOCKING_KEY] ?: false
    }
    
    // Session Time
    val sessionStartTimeFlow: Flow<Long?> = context.dataStore.data.map { preferences ->
        preferences[SESSION_START_TIME_KEY]
    }
    
    suspend fun getSessionStartTime(): Long? {
        return context.dataStore.data.first()[SESSION_START_TIME_KEY]
    }
    
    // Has Configured Apps
    val hasConfiguredFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[HAS_CONFIGURED_KEY] ?: false
    }
    
    suspend fun hasConfigured(): Boolean {
        return context.dataStore.data.first()[HAS_CONFIGURED_KEY] ?: false
    }
    
    /**
     * Clears blocking state without recording stats — used to discard
     * sessions that were never valid (e.g. restored from Auto Backup).
     */
    suspend fun resetSession() {
        context.dataStore.edit { preferences ->
            preferences[IS_BLOCKING_KEY] = false
            preferences.remove(SESSION_START_TIME_KEY)
        }
    }
    
    // Statistics
    suspend fun endSession() {
        val startTime = getSessionStartTime() ?: return
        val duration = System.currentTimeMillis() - startTime
        
        context.dataStore.edit { preferences ->
            preferences[IS_BLOCKING_KEY] = false
            preferences.remove(SESSION_START_TIME_KEY)
            
            // Update statistics
            val totalTime = preferences[TOTAL_FOCUS_TIME_KEY] ?: 0L
            preferences[TOTAL_FOCUS_TIME_KEY] = totalTime + duration
            
            val sessionCount = preferences[SESSION_COUNT_KEY] ?: 0
            preferences[SESSION_COUNT_KEY] = sessionCount + 1
        }
    }
    
    suspend fun getTotalFocusTime(): Long {
        return context.dataStore.data.first()[TOTAL_FOCUS_TIME_KEY] ?: 0L
    }
    
    suspend fun getSessionCount(): Int {
        return context.dataStore.data.first()[SESSION_COUNT_KEY] ?: 0
    }
    
    // Strict Mode
    val strictModeFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[STRICT_MODE_KEY] ?: false
    }
    
    suspend fun setStrictMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[STRICT_MODE_KEY] = enabled
        }
    }
    
    suspend fun isStrictModeEnabled(): Boolean {
        return context.dataStore.data.first()[STRICT_MODE_KEY] ?: false
    }
    
    // Reset
    suspend fun resetAllData() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}


