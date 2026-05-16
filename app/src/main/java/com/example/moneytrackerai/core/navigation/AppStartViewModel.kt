package com.example.moneytrackerai.core.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.moneytrackerai.feature.settings.domain.usecase.ObserveAppSettingsUseCase
import com.example.moneytrackerai.feature.wallet.domain.usecase.HasWalletsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
@HiltViewModel
class AppStartViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    observeAppSettingsUseCase: ObserveAppSettingsUseCase,
    private val hasWalletsUseCase: HasWalletsUseCase,
) : ViewModel() {

    val uiState = combine(
        observeAppSettingsUseCase(),
        observeAuthSessionUseCase(),
    ) { appSettings, session ->
        appSettings to session
    }.flatMapLatest { (appSettings, session) ->
            when {
                !appSettings.hasSelectedLanguage -> flowOf(AppStartUiState.LanguageSelectionRequired)
                session.isAuthenticated -> checkWalletSetup()
                else -> flowOf(AppStartUiState.Unauthenticated)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AppStartUiState.Loading,
        )

    private fun checkWalletSetup(): Flow<AppStartUiState> = flow {
        emit(AppStartUiState.Loading)
        when (val result = hasWalletsUseCase()) {
            is AppResult.Success -> {
                emit(
                    if (result.data) {
                        AppStartUiState.Authenticated
                    } else {
                        AppStartUiState.FirstWalletRequired
                    }
                )
            }
            is AppResult.Error -> emit(AppStartUiState.Authenticated)
        }
    }
}
