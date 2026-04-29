package com.example.moneytrackerai.core.di

import com.example.moneytrackerai.core.datastore.SessionDataStore
import com.example.moneytrackerai.core.network.AuthInterceptor
import com.example.moneytrackerai.core.network.RetrofitFactory
import com.example.moneytrackerai.core.network.SessionTokenProvider
import com.example.moneytrackerai.core.network.TokenAuthenticator
import com.example.moneytrackerai.core.network.TokenProvider
import com.example.moneytrackerai.feature.auth.data.remote.AuthApi
import com.example.moneytrackerai.feature.auth.data.remote.AuthRefreshApi
import com.example.moneytrackerai.feature.wallet.data.remote.WalletApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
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
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .authenticator(tokenAuthenticator)
            .build()
    }

    @Provides
    @Singleton
    @Named(PUBLIC_OKHTTP_CLIENT)
    fun providePublicOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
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
    @Named(PUBLIC_RETROFIT)
    fun providePublicRetrofit(
        @Named(PUBLIC_OKHTTP_CLIENT) okHttpClient: OkHttpClient,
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

    @Provides
    @Singleton
    fun provideAuthRefreshApi(
        @Named(PUBLIC_RETROFIT) retrofit: Retrofit,
    ): AuthRefreshApi {
        return retrofit.create(AuthRefreshApi::class.java)
    }

    private const val PUBLIC_OKHTTP_CLIENT = "public_okhttp_client"
    private const val PUBLIC_RETROFIT = "public_retrofit"
}
