package com.example.newsapp.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.newsapp.data.mapper.toInterval
import com.example.newsapp.domain.entity.Language
import com.example.newsapp.domain.entity.Settings
import com.example.newsapp.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SettingsRepository {

    private val languageKey = stringPreferencesKey(name = "language")
    private val updateIntervalKey = intPreferencesKey(name = "updateInterval")
    private val notificationEnabledKey = booleanPreferencesKey(name = "notification_enabled")
    private val updateOverWifiOnlyKey = booleanPreferencesKey(name = "update_over_wifi_only")

    override fun getSettings(): Flow<Settings> {
        return context.dataStore.data.map { preferences ->

            val languageAsString = preferences[languageKey] ?: Settings.DEFAULT_LANGUAGE.name
            val language = Language.valueOf(languageAsString)

            val updateInterval =
                preferences[updateIntervalKey]?.toInterval() ?: Settings.DEFAULT_INTERVAL

            val notificationEnabled =
                preferences[notificationEnabledKey] ?: Settings.DEFAULT_NOTIFICATIONS_ENABLED

            val updateOverWifiOnly =
                preferences[updateOverWifiOnlyKey] ?: Settings.DEFAULT_UPDATE_OVER_WIFI_ONLY

            Settings(
                language = language,
                interval = updateInterval,
                notificationsEnabled = notificationEnabled,
                updateOverWifiOnly = updateOverWifiOnly
            )
        }
    }

    override suspend fun updateLanguage(language: Language) {
        context.dataStore.edit { preferences ->
            preferences[languageKey] = language.name
        }
    }

    override suspend fun updateInterval(interval: Int) {
        context.dataStore.edit { preferences ->
            preferences[updateIntervalKey] = interval
        }
    }

    override suspend fun updateNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[notificationEnabledKey] = enabled
        }
    }

    override suspend fun updateOverWifiOnly(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[updateOverWifiOnlyKey] = enabled
        }
    }
}
