package com.example.moneytrackerai.feature.settings.presentation.language

import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.shared.component.UiMessage

data class LanguageSelectionUiState(
    val selectedLanguage: AppLanguage = AppLanguage.English,
    val isSaving: Boolean = false,
    val errorMessage: UiMessage? = null,
)
