package com.example.moneytrackerai.core.datastore

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

class SessionDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    val sessionData: Flow<SessionData> = dataStore.data.map { preferences ->
        SessionData(
            accessToken = preferences[ACCESS_TOKEN_KEY],
            refreshToken = preferences[REFRESH_TOKEN_KEY],
            userId = preferences[USER_ID_KEY],
            email = preferences[EMAIL_KEY],
            username = preferences[USERNAME_KEY],
            firstName = preferences[FIRST_NAME_KEY],
            lastName = preferences[LAST_NAME_KEY],
            avatar = preferences[AVATAR_KEY],
        )
    }

    fun observeSession(): Flow<SessionData> = sessionData

    suspend fun getSessionData(): SessionData {
        return sessionData.first()
    }

    suspend fun saveSession(sessionData: SessionData) {
        dataStore.edit { preferences ->
            preferences.saveOrRemove(ACCESS_TOKEN_KEY, sessionData.accessToken)
            preferences.saveOrRemove(REFRESH_TOKEN_KEY, sessionData.refreshToken)
            preferences.saveOrRemove(USER_ID_KEY, sessionData.userId)
            preferences.saveOrRemove(EMAIL_KEY, sessionData.email)
            preferences.saveOrRemove(USERNAME_KEY, sessionData.username)
            preferences.saveOrRemove(FIRST_NAME_KEY, sessionData.firstName)
            preferences.saveOrRemove(LAST_NAME_KEY, sessionData.lastName)
            preferences.saveOrRemove(AVATAR_KEY, sessionData.avatar)
        }
    }

    suspend fun getAccessToken(): String? {
        Log.d("token", sessionData.first().accessToken.toString())
        return sessionData.first().accessToken
    }

    suspend fun getRefreshToken(): String? {
        return sessionData.first().refreshToken
    }

    suspend fun saveTokens(
        accessToken: String,
        refreshToken: String,
    ) {
        dataStore.edit { preferences ->
            preferences.saveOrRemove(ACCESS_TOKEN_KEY, accessToken)
            preferences.saveOrRemove(REFRESH_TOKEN_KEY, refreshToken)
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
            preferences.remove(EMAIL_KEY)
            preferences.remove(USERNAME_KEY)
            preferences.remove(FIRST_NAME_KEY)
            preferences.remove(LAST_NAME_KEY)
            preferences.remove(AVATAR_KEY)
        }
    }

    private companion object {
        val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        val USER_ID_KEY = stringPreferencesKey("user_id")
        val EMAIL_KEY = stringPreferencesKey("email")
        val USERNAME_KEY = stringPreferencesKey("username")
        val FIRST_NAME_KEY = stringPreferencesKey("first_name")
        val LAST_NAME_KEY = stringPreferencesKey("last_name")
        val AVATAR_KEY = stringPreferencesKey("avatar")
    }
}

private fun androidx.datastore.preferences.core.MutablePreferences.saveOrRemove(
    key: Preferences.Key<String>,
    value: String?,
) {
    if (value.isNullOrBlank()) {
        remove(key)
    } else {
        this[key] = value
    }
}
