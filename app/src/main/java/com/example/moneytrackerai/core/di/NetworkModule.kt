package com.example.moneytrackerai.core.di

import com.example.moneytrackerai.BuildConfig
import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.core.datastore.SessionDataStore
import com.example.moneytrackerai.core.network.AcceptLanguageInterceptor
import com.example.moneytrackerai.core.network.AuthInterceptor
import com.example.moneytrackerai.core.network.RetrofitFactory
import com.example.moneytrackerai.core.network.SafeHttpLogger
import com.example.moneytrackerai.core.network.SessionTokenProvider
import com.example.moneytrackerai.core.network.TokenAuthenticator
import com.example.moneytrackerai.core.network.TokenProvider
import com.example.moneytrackerai.feature.auth.data.remote.AuthApi
import com.example.moneytrackerai.feature.auth.data.remote.AuthRefreshApi
import com.example.moneytrackerai.feature.ai_chat.data.remote.AiApi
import com.example.moneytrackerai.feature.budget_report.data.remote.BudgetApi
import com.example.moneytrackerai.feature.category.data.remote.CategoryApi
import com.example.moneytrackerai.feature.location.data.remote.PlacesApi
import com.example.moneytrackerai.feature.report.data.remote.ReportsApi
import com.example.moneytrackerai.feature.transaction.data.remote.TransactionApi
import com.example.moneytrackerai.feature.upload.data.remote.UploadApi
import com.example.moneytrackerai.feature.wallet.data.remote.WalletApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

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
    fun provideAcceptLanguageInterceptor(
        appPreferencesDataStore: AppPreferencesDataStore,
    ): AcceptLanguageInterceptor {
        return AcceptLanguageInterceptor(appPreferencesDataStore)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        acceptLanguageInterceptor: AcceptLanguageInterceptor,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        httpLoggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(acceptLanguageInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(httpLoggingInterceptor)
            .authenticator(tokenAuthenticator)
            .build()
    }

    @Provides
    @Singleton
    @Named(AI_UPLOAD_OKHTTP_CLIENT)
    fun provideAiUploadOkHttpClient(
        acceptLanguageInterceptor: AcceptLanguageInterceptor,
        authInterceptor: AuthInterceptor,
        tokenAuthenticator: TokenAuthenticator,
        httpLoggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .callTimeout(130, TimeUnit.SECONDS)
            .addInterceptor(acceptLanguageInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(httpLoggingInterceptor)
            .authenticator(tokenAuthenticator)
            .build()
    }

    @Provides
    @Singleton
    @Named(PUBLIC_OKHTTP_CLIENT)
    fun providePublicOkHttpClient(
        acceptLanguageInterceptor: AcceptLanguageInterceptor,
        httpLoggingInterceptor: HttpLoggingInterceptor,
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(acceptLanguageInterceptor)
            .addInterceptor(httpLoggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideHttpLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor(SafeHttpLogger()).apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.HEADERS
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
            redactHeader("Authorization")
            redactHeader("Cookie")
            redactHeader("Set-Cookie")
        }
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
    @Named(AI_UPLOAD_RETROFIT)
    fun provideAiUploadRetrofit(
        @Named(AI_UPLOAD_OKHTTP_CLIENT) okHttpClient: OkHttpClient,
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
    fun provideBudgetApi(retrofit: Retrofit): BudgetApi {
        return retrofit.create(BudgetApi::class.java)
    }

    @Provides
    @Singleton
    fun provideCategoryApi(retrofit: Retrofit): CategoryApi {
        return retrofit.create(CategoryApi::class.java)
    }

    @Provides
    @Singleton
    fun provideReportsApi(retrofit: Retrofit): ReportsApi {
        return retrofit.create(ReportsApi::class.java)
    }

    @Provides
    @Singleton
    fun provideTransactionApi(retrofit: Retrofit): TransactionApi {
        return retrofit.create(TransactionApi::class.java)
    }

    @Provides
    @Singleton
    fun providePlacesApi(retrofit: Retrofit): PlacesApi {
        return retrofit.create(PlacesApi::class.java)
    }

    @Provides
    @Singleton
    fun provideAiApi(
        @Named(AI_UPLOAD_RETROFIT) retrofit: Retrofit,
    ): AiApi {
        return retrofit.create(AiApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUploadApi(
        @Named(AI_UPLOAD_RETROFIT) retrofit: Retrofit,
    ): UploadApi {
        return retrofit.create(UploadApi::class.java)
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
    private const val AI_UPLOAD_OKHTTP_CLIENT = "ai_upload_okhttp_client"
    private const val AI_UPLOAD_RETROFIT = "ai_upload_retrofit"
}
