package com.example.moneytrackerai.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AppPreferencesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    val preferences: Flow<AppPreferencesData> = dataStore.data.map { preferences ->
        AppPreferencesData(
            languageTag = preferences[LANGUAGE_TAG_KEY] ?: DefaultLanguageTag,
            aiBillScanEnabled = preferences[AI_BILL_SCAN_ENABLED_KEY] ?: true,
            aiCategorySuggestionsEnabled = preferences[AI_CATEGORY_SUGGESTIONS_ENABLED_KEY] ?: true,
            smartSpendingInsightsEnabled = preferences[SMART_SPENDING_INSIGHTS_ENABLED_KEY] ?: true,
            biometricLoginEnabled = preferences[BIOMETRIC_LOGIN_ENABLED_KEY] ?: false,
            appLockEnabled = preferences[APP_LOCK_ENABLED_KEY] ?: false,
        )
    }

    fun observePreferences(): Flow<AppPreferencesData> = preferences

    suspend fun setLanguageTag(languageTag: String) {
        dataStore.edit { preferences ->
            preferences[LANGUAGE_TAG_KEY] = languageTag
        }
    }

    suspend fun setAiBillScanEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[AI_BILL_SCAN_ENABLED_KEY] = enabled
        }
    }

    suspend fun setAiCategorySuggestionsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[AI_CATEGORY_SUGGESTIONS_ENABLED_KEY] = enabled
        }
    }

    suspend fun setSmartSpendingInsightsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[SMART_SPENDING_INSIGHTS_ENABLED_KEY] = enabled
        }
    }

    suspend fun setBiometricLoginEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[BIOMETRIC_LOGIN_ENABLED_KEY] = enabled
        }
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[APP_LOCK_ENABLED_KEY] = enabled
        }
    }

    private companion object {
        const val DefaultLanguageTag = "en"
        val LANGUAGE_TAG_KEY = stringPreferencesKey("profile_language_tag")
        val AI_BILL_SCAN_ENABLED_KEY = booleanPreferencesKey("profile_ai_bill_scan_enabled")
        val AI_CATEGORY_SUGGESTIONS_ENABLED_KEY = booleanPreferencesKey("profile_ai_category_suggestions_enabled")
        val SMART_SPENDING_INSIGHTS_ENABLED_KEY = booleanPreferencesKey("profile_smart_spending_insights_enabled")
        val BIOMETRIC_LOGIN_ENABLED_KEY = booleanPreferencesKey("profile_biometric_login_enabled")
        val APP_LOCK_ENABLED_KEY = booleanPreferencesKey("profile_app_lock_enabled")
    }
}

data class AppPreferencesData(
    val languageTag: String,
    val aiBillScanEnabled: Boolean,
    val aiCategorySuggestionsEnabled: Boolean,
    val smartSpendingInsightsEnabled: Boolean,
    val biometricLoginEnabled: Boolean,
    val appLockEnabled: Boolean,
)
