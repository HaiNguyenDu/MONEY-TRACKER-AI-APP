package com.example.moneytrackerai.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {

    val sessionData: Flow<SessionData> = dataStore.data.map { preferences ->
        SessionData(
            accessToken = preferences[ACCESS_TOKEN_KEY],
            refreshToken = preferences[REFRESH_TOKEN_KEY],
            userId = preferences[USER_ID_KEY],
        )
    }

    suspend fun saveSession(sessionData: SessionData) {
        dataStore.edit { preferences ->
            sessionData.accessToken?.let { preferences[ACCESS_TOKEN_KEY] = it }
            sessionData.refreshToken?.let { preferences[REFRESH_TOKEN_KEY] = it }
            sessionData.userId?.let { preferences[USER_ID_KEY] = it }
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(ACCESS_TOKEN_KEY)
            preferences.remove(REFRESH_TOKEN_KEY)
            preferences.remove(USER_ID_KEY)
        }
    }

    private companion object {
        val ACCESS_TOKEN_KEY = stringPreferencesKey("access_token")
        val REFRESH_TOKEN_KEY = stringPreferencesKey("refresh_token")
        val USER_ID_KEY = stringPreferencesKey("user_id")
    }
}
