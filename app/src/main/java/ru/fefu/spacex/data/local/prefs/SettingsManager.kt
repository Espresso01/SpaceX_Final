package ru.fefu.spacex.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "spacex_settings")

@Singleton
class SettingsManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_DARK_THEME = booleanPreferencesKey("dark_theme")
        val KEY_AUTO_SYNC = booleanPreferencesKey("auto_sync")
        val KEY_CACHE_TTL_MINUTES = intPreferencesKey("cache_ttl_minutes")
        val KEY_FILTER_STATUS = stringPreferencesKey("filter_status")
    }

    val isDarkTheme: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DARK_THEME] ?: false
    }

    val isAutoSyncEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_AUTO_SYNC] ?: true
    }

    val cacheTtlMinutes: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[KEY_CACHE_TTL_MINUTES] ?: 15
    }

    val filterStatus: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[KEY_FILTER_STATUS] ?: "ALL"
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_DARK_THEME] = enabled }
    }

    suspend fun setAutoSync(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[KEY_AUTO_SYNC] = enabled }
    }

    suspend fun setCacheTtlMinutes(minutes: Int) {
        context.dataStore.edit { prefs -> prefs[KEY_CACHE_TTL_MINUTES] = minutes }
    }

    suspend fun setFilterStatus(status: String) {
        context.dataStore.edit { prefs -> prefs[KEY_FILTER_STATUS] = status }
    }
}