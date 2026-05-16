package com.example.moneytrackerai.feature.settings.data.repository

import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.feature.settings.domain.model.AppSettings
import com.example.moneytrackerai.feature.settings.domain.repository.AppSettingsRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class AppSettingsRepositoryImpl @Inject constructor(
    private val appPreferencesDataStore: AppPreferencesDataStore,
) : AppSettingsRepository {

    override val appSettings: Flow<AppSettings> = appPreferencesDataStore
        .observePreferences()
        .map { preferences ->
            AppSettings(
                language = AppLanguage.fromCode(preferences.selectedLanguageCode),
                hasSelectedLanguage = preferences.hasSelectedLanguage,
            )
        }

    override suspend fun setLanguage(language: AppLanguage) {
        appPreferencesDataStore.setLanguage(
            languageCode = language.code,
            hasSelectedLanguage = true,
        )
    }

    override suspend fun markLanguageSelected() {
        val language = appSettings.first().language
        appPreferencesDataStore.setLanguage(
            languageCode = language.code,
            hasSelectedLanguage = true,
        )
    }
}
