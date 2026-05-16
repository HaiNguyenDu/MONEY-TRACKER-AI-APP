package com.example.moneytrackerai.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.feature.settings.domain.usecase.ObserveAppSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AppSettingsViewModel @Inject constructor(
    observeAppSettingsUseCase: ObserveAppSettingsUseCase,
) : ViewModel() {

    val uiState = observeAppSettingsUseCase()
        .map { settings ->
            AppSettingsUiState(
                language = settings.language,
                hasSelectedLanguage = settings.hasSelectedLanguage,
                isLoading = false,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppSettingsUiState(),
        )
}

data class AppSettingsUiState(
    val language: AppLanguage = AppLanguage.English,
    val hasSelectedLanguage: Boolean = false,
    val isLoading: Boolean = true,
)
