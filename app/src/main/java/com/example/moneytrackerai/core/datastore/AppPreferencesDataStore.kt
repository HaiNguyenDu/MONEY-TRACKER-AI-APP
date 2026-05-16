package com.example.moneytrackerai.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

class AppPreferencesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    val preferences: Flow<AppPreferencesData> = dataStore.data.catch { throwable ->
        if (throwable is IOException) {
            emit(emptyPreferences())
        } else {
            throw throwable
        }
    }.map { preferences ->
        val selectedLanguageCode = preferences[SELECTED_LANGUAGE_CODE_KEY]
            ?: preferences[LEGACY_LANGUAGE_TAG_KEY]
            ?: DefaultLanguageCode
        AppPreferencesData(
            selectedLanguageCode = selectedLanguageCode,
            hasSelectedLanguage = preferences[HAS_SELECTED_LANGUAGE_KEY] ?: false,
            aiBillScanEnabled = preferences[AI_BILL_SCAN_ENABLED_KEY] ?: true,
            aiCategorySuggestionsEnabled = preferences[AI_CATEGORY_SUGGESTIONS_ENABLED_KEY] ?: true,
            smartSpendingInsightsEnabled = preferences[SMART_SPENDING_INSIGHTS_ENABLED_KEY] ?: true,
            biometricLoginEnabled = preferences[BIOMETRIC_LOGIN_ENABLED_KEY] ?: false,
            appLockEnabled = preferences[APP_LOCK_ENABLED_KEY] ?: false,
        )
    }

    fun observePreferences(): Flow<AppPreferencesData> = preferences

    suspend fun setLanguage(
        languageCode: String,
        hasSelectedLanguage: Boolean = true,
    ) {
        dataStore.edit { preferences ->
            preferences[SELECTED_LANGUAGE_CODE_KEY] = languageCode
            preferences[HAS_SELECTED_LANGUAGE_KEY] = hasSelectedLanguage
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
        const val DefaultLanguageCode = "en"
        val SELECTED_LANGUAGE_CODE_KEY = stringPreferencesKey("selected_language_code")
        val HAS_SELECTED_LANGUAGE_KEY = booleanPreferencesKey("has_selected_language")
        val LEGACY_LANGUAGE_TAG_KEY = stringPreferencesKey("profile_language_tag")
        val AI_BILL_SCAN_ENABLED_KEY = booleanPreferencesKey("profile_ai_bill_scan_enabled")
        val AI_CATEGORY_SUGGESTIONS_ENABLED_KEY = booleanPreferencesKey("profile_ai_category_suggestions_enabled")
        val SMART_SPENDING_INSIGHTS_ENABLED_KEY = booleanPreferencesKey("profile_smart_spending_insights_enabled")
        val BIOMETRIC_LOGIN_ENABLED_KEY = booleanPreferencesKey("profile_biometric_login_enabled")
        val APP_LOCK_ENABLED_KEY = booleanPreferencesKey("profile_app_lock_enabled")
    }
}

data class AppPreferencesData(
    val selectedLanguageCode: String,
    val hasSelectedLanguage: Boolean,
    val aiBillScanEnabled: Boolean,
    val aiCategorySuggestionsEnabled: Boolean,
    val smartSpendingInsightsEnabled: Boolean,
    val biometricLoginEnabled: Boolean,
    val appLockEnabled: Boolean,
)
