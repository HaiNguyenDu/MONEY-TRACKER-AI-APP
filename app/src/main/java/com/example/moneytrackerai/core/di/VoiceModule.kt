package com.example.moneytrackerai.core.di

import com.example.moneytrackerai.core.voice.AndroidVoiceToTextHelper
import com.example.moneytrackerai.core.voice.VoiceToTextHelper
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class VoiceModule {

    @Binds
    abstract fun bindVoiceToTextHelper(
        androidVoiceToTextHelper: AndroidVoiceToTextHelper,
    ): VoiceToTextHelper
}
