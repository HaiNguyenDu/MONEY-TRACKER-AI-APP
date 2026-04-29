package com.example.moneytrackerai.core.di

import com.example.moneytrackerai.core.network.TokenRefresher
import com.example.moneytrackerai.feature.auth.data.remote.AuthTokenRefresher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class NetworkBindingModule {

    @Binds
    @Singleton
    abstract fun bindTokenRefresher(
        authTokenRefresher: AuthTokenRefresher,
    ): TokenRefresher
}
