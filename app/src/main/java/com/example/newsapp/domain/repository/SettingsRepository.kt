package com.example.newsapp.domain.repository

import com.example.newsapp.domain.entity.Language
import com.example.newsapp.domain.entity.Settings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {

    fun getSettings(): Flow<Settings>

    suspend fun updateLanguage(language: Language)

    suspend fun updateInterval(interval: Int)

    suspend fun updateNotificationsEnabled(enabled: Boolean)

    suspend fun updateOverWifiOnly(enabled: Boolean)
}
