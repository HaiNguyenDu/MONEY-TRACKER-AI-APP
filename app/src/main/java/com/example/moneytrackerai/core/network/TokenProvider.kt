package com.example.moneytrackerai.core.network

import com.example.moneytrackerai.core.datastore.SessionDataStore
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

interface TokenProvider {
    fun getAccessToken(): String?
}

class SessionTokenProvider @Inject constructor(
    private val sessionDataStore: SessionDataStore,
) : TokenProvider {

    override fun getAccessToken(): String? {
        return runBlocking {
            sessionDataStore.sessionData.first().accessToken
        }
    }
}
