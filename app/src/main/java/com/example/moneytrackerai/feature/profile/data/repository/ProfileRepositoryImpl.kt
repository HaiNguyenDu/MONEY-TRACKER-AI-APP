package com.example.moneytrackerai.feature.profile.data.repository

import android.content.Context
import com.example.moneytrackerai.BuildConfig
import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.feature.profile.domain.model.ProfilePreferences
import com.example.moneytrackerai.feature.profile.domain.repository.ProfileRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.text.DecimalFormat
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProfileRepositoryImpl @Inject constructor(
    private val appPreferencesDataStore: AppPreferencesDataStore,
    @ApplicationContext private val context: Context,
) : ProfileRepository {

    override fun observePreferences(): Flow<ProfilePreferences> {
        return appPreferencesDataStore.observePreferences().map { preferences ->
            ProfilePreferences(
                language = AppLanguage.fromCode(preferences.selectedLanguageCode),
                aiBillScanEnabled = preferences.aiBillScanEnabled,
                aiCategorySuggestionsEnabled = preferences.aiCategorySuggestionsEnabled,
                smartSpendingInsightsEnabled = preferences.smartSpendingInsightsEnabled,
                biometricLoginEnabled = preferences.biometricLoginEnabled,
                appLockEnabled = preferences.appLockEnabled,
            )
        }
    }

    override suspend fun updateLanguage(language: AppLanguage) {
        appPreferencesDataStore.setLanguage(
            languageCode = language.code,
            hasSelectedLanguage = true,
        )
    }

    override suspend fun updateAiBillScanEnabled(enabled: Boolean) {
        appPreferencesDataStore.setAiBillScanEnabled(enabled)
    }

    override suspend fun updateAiCategorySuggestionsEnabled(enabled: Boolean) {
        appPreferencesDataStore.setAiCategorySuggestionsEnabled(enabled)
    }

    override suspend fun updateSmartSpendingInsightsEnabled(enabled: Boolean) {
        appPreferencesDataStore.setSmartSpendingInsightsEnabled(enabled)
    }

    override suspend fun updateBiometricLoginEnabled(enabled: Boolean) {
        appPreferencesDataStore.setBiometricLoginEnabled(enabled)
    }

    override suspend fun updateAppLockEnabled(enabled: Boolean) {
        appPreferencesDataStore.setAppLockEnabled(enabled)
    }

    override suspend fun clearCache(): String {
        context.cacheDir.deleteChildren()
        context.externalCacheDir?.deleteChildren()
        return getCacheSizeText()
    }

    override suspend fun getCacheSizeText(): String {
        val bytes = context.cacheDir.directorySize() + (context.externalCacheDir?.directorySize() ?: 0L)
        return bytes.formatBytes()
    }

    override fun getAppVersion(): String {
        return BuildConfig.VERSION_NAME
    }
}

private fun File.deleteChildren() {
    listFiles()?.forEach { child ->
        child.deleteRecursively()
    }
}

private fun File.directorySize(): Long {
    if (!exists()) return 0L
    if (isFile) return length()
    return listFiles()?.sumOf { it.directorySize() } ?: 0L
}

private fun Long.formatBytes(): String {
    val kiloByte = 1024.0
    val megaByte = kiloByte * 1024.0
    val gigaByte = megaByte * 1024.0
    val formatter = DecimalFormat("0.0")
    return when {
        this >= gigaByte -> "${formatter.format(this / gigaByte)} GB"
        this >= megaByte -> "${formatter.format(this / megaByte)} MB"
        this >= kiloByte -> "${formatter.format(this / kiloByte)} KB"
        else -> "$this B"
    }
}
