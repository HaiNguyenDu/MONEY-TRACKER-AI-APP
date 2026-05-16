package com.example.moneytrackerai.feature.settings.domain.model

import com.example.moneytrackerai.core.model.AppLanguage

data class AppSettings(
    val language: AppLanguage = AppLanguage.English,
    val hasSelectedLanguage: Boolean = false,
)
