package com.example.moneytrackerai.feature.settings.presentation.language

sealed interface LanguageSelectionUiEffect {
    data object ContinueToApp : LanguageSelectionUiEffect
}
