package com.example.moneytrackerai.feature.settings.presentation.language

import com.example.moneytrackerai.core.model.AppLanguage

sealed interface LanguageSelectionUiEvent {
    data class OnLanguageSelected(val language: AppLanguage) : LanguageSelectionUiEvent
    data object OnContinueClick : LanguageSelectionUiEvent
    data object OnRetryClick : LanguageSelectionUiEvent
}
