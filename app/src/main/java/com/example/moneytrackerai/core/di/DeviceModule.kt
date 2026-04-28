package com.example.moneytrackerai.core.di

import com.example.moneytrackerai.core.device.AndroidDeviceIdProvider
import com.example.moneytrackerai.core.device.DeviceIdProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DeviceModule {

    @Binds
    @Singleton
    abstract fun bindDeviceIdProvider(
        androidDeviceIdProvider: AndroidDeviceIdProvider,
    ): DeviceIdProvider
}
