package com.example.moneytrackerai.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel
class AppStartViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase,
) : ViewModel() {

    val uiState = observeAuthSessionUseCase()
        .map { session ->
            if (session.isAuthenticated) {
                AppStartUiState.Authenticated
            } else {
                AppStartUiState.Unauthenticated
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppStartUiState.Loading,
        )
}
