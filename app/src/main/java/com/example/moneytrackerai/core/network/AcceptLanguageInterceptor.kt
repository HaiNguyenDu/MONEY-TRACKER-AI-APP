package com.example.moneytrackerai.core.network

import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.core.locale.BackendLocale
import javax.inject.Inject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AcceptLanguageInterceptor @Inject constructor(
    private val appPreferencesDataStore: AppPreferencesDataStore,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val locale = runBlocking {
            BackendLocale.fromLanguageCode(
                appPreferencesDataStore.observePreferences().first().selectedLanguageCode,
            )
        }
        val request = chain.request()
            .newBuilder()
            .header("Accept-Language", locale)
            .build()
        return chain.proceed(request)
    }
}
