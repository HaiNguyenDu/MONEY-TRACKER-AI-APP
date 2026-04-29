package com.example.moneytrackerai.core.di

import com.example.moneytrackerai.core.datastore.SessionDataStore
import com.example.moneytrackerai.core.network.AuthInterceptor
import com.example.moneytrackerai.core.network.RetrofitFactory
import com.example.moneytrackerai.core.network.SessionTokenProvider
import com.example.moneytrackerai.core.network.TokenProvider
import com.example.moneytrackerai.feature.auth.data.remote.AuthApi
import com.example.moneytrackerai.feature.wallet.data.remote.WalletApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import okhttp3.OkHttpClient
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideTokenProvider(
        sessionDataStore: SessionDataStore,
    ): TokenProvider {
        return SessionTokenProvider(sessionDataStore)
    }

    @Provides
    @Singleton
    fun provideAuthInterceptor(
        tokenProvider: TokenProvider,
    ): AuthInterceptor {
        return AuthInterceptor(tokenProvider)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authInterceptor: AuthInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
    ): Retrofit {
        return RetrofitFactory.create(okHttpClient)
    }

    @Provides
    @Singleton
    fun provideAuthApi(retrofit: Retrofit): AuthApi {
        return retrofit.create(AuthApi::class.java)
    }

    @Provides
    @Singleton
    fun provideWalletApi(retrofit: Retrofit): WalletApi {
        return retrofit.create(WalletApi::class.java)
    }
}
