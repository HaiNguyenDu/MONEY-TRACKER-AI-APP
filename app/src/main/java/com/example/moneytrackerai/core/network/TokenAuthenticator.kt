package com.example.moneytrackerai.core.network

import com.example.moneytrackerai.core.common.auth.AuthSessionExpiredNotifier
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.SessionData
import com.example.moneytrackerai.core.datastore.SessionDataStore
import javax.inject.Inject
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

class TokenAuthenticator @Inject constructor(
    private val tokenProvider: TokenProvider,
    private val tokenRefresher: TokenRefresher,
    private val sessionDataStore: SessionDataStore,
    private val sessionExpiredNotifier: AuthSessionExpiredNotifier,
) : Authenticator {

    private val refreshLock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val request = response.request
        if (request.isAuthEndpoint() || response.responseCount() >= MaxResponseCount) {
            return null
        }

        val requestToken = request.bearerToken()

        synchronized(refreshLock) {
            val latestAccessToken = tokenProvider.getAccessToken()
            if (!latestAccessToken.isNullOrBlank() && latestAccessToken != requestToken) {
                return request.withBearerToken(latestAccessToken)
            }

            val refreshToken = tokenProvider.getRefreshToken()
            if (refreshToken.isNullOrBlank()) {
                expireSession()
                return null
            }

            return runBlocking {
                val currentSession = sessionDataStore.getSessionData()
                when (val result = tokenRefresher.refresh(refreshToken)) {
                    is AppResult.Success -> {
                        val refreshedSession = currentSession.mergeRefreshResult(result.data)
                        if (refreshedSession.accessToken.isNullOrBlank() || refreshedSession.refreshToken.isNullOrBlank()) {
                            expireSessionInCurrentScope()
                            null
                        } else {
                            sessionDataStore.saveSession(refreshedSession)
                            request.withBearerToken(refreshedSession.accessToken)
                        }
                    }
                    is AppResult.Error -> {
                        if (result.error.shouldClearSession()) {
                            expireSessionInCurrentScope()
                        }
                        null
                    }
                }
            }
        }
    }

    private fun expireSession() {
        runBlocking {
            expireSessionInCurrentScope()
        }
    }

    private suspend fun expireSessionInCurrentScope() {
        sessionDataStore.clearSession()
        sessionExpiredNotifier.notifySessionExpired()
    }

    private fun SessionData.mergeRefreshResult(refreshResult: SessionData): SessionData {
        return copy(
            accessToken = refreshResult.accessToken,
            refreshToken = refreshResult.refreshToken ?: refreshToken,
            userId = refreshResult.userId ?: userId,
            email = refreshResult.email ?: email,
            username = refreshResult.username ?: username,
            firstName = refreshResult.firstName ?: firstName,
            lastName = refreshResult.lastName ?: lastName,
            avatar = refreshResult.avatar ?: avatar,
        )
    }

    private fun AppError.shouldClearSession(): Boolean {
        return when (this) {
            is AppError.Unauthorized,
            is AppError.Forbidden,
            is AppError.Validation,
            is AppError.Unknown -> true
            AppError.Network,
            AppError.Timeout,
            is AppError.NotFound,
            is AppError.Server -> false
        }
    }

    private fun Response.responseCount(): Int {
        var count = 1
        var priorResponse = priorResponse
        while (priorResponse != null) {
            count++
            priorResponse = priorResponse.priorResponse
        }
        return count
    }

    private fun Request.bearerToken(): String? {
        return header(AuthorizationHeader)
            ?.removePrefix(BearerPrefix)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
    }

    private fun Request.withBearerToken(accessToken: String): Request {
        return newBuilder()
            .header(AuthorizationHeader, "$BearerPrefix$accessToken")
            .build()
    }

    private fun Request.isAuthEndpoint(): Boolean {
        val path = url.encodedPath
        return path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
    }

    private companion object {
        const val MaxResponseCount = 2
        const val AuthorizationHeader = "Authorization"
        const val BearerPrefix = "Bearer "
    }
}
