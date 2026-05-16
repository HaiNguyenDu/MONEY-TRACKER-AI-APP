package com.example.moneytrackerai.feature.settings.domain.repository

import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.feature.settings.domain.model.AppSettings
import kotlinx.coroutines.flow.Flow

interface AppSettingsRepository {
    val appSettings: Flow<AppSettings>
    suspend fun setLanguage(language: AppLanguage)
    suspend fun markLanguageSelected()
}
