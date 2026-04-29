package com.example.moneytrackerai.core.network

import com.example.moneytrackerai.core.datastore.SessionDataStore
import javax.inject.Inject
import kotlinx.coroutines.runBlocking

interface TokenProvider {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
}

class SessionTokenProvider @Inject constructor(
    private val sessionDataStore: SessionDataStore,
) : TokenProvider {

    override fun getAccessToken(): String? {
        return runBlocking {
            sessionDataStore.getAccessToken()
        }
    }

    override fun getRefreshToken(): String? {
        return runBlocking {
            sessionDataStore.getRefreshToken()
        }
    }
}
