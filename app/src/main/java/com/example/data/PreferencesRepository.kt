package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.StationPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.stationDataStore: DataStore<Preferences> by preferencesDataStore(name = "senal47_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SCANLINES_ENABLED = booleanPreferencesKey("scanlines_enabled")
        val HIGH_THREAT_FLASH = booleanPreferencesKey("high_threat_flash")
    }

    val preferences: Flow<StationPreferences> = context.stationDataStore.data.map { prefs ->
        StationPreferences(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            scanlinesEnabled = prefs[Keys.SCANLINES_ENABLED] ?: true,
            highThreatFlash = prefs[Keys.HIGH_THREAT_FLASH] ?: true
        )
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.stationDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setScanlinesEnabled(enabled: Boolean) {
        context.stationDataStore.edit { it[Keys.SCANLINES_ENABLED] = enabled }
    }

    suspend fun setHighThreatFlash(enabled: Boolean) {
        context.stationDataStore.edit { it[Keys.HIGH_THREAT_FLASH] = enabled }
    }
}
