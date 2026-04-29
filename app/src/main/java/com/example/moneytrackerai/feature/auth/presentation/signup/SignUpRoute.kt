package com.example.moneytrackerai.feature.auth.presentation.signup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneytrackerai.shared.component.UiMessage

@Composable
fun SignUpRoute(
    onNavigateToSignIn: () -> Unit,
    onAuthSuccess: () -> Unit,
    onFirstWalletRequired: () -> Unit,
    onShowInfoMessage: (UiMessage) -> Unit = {},
    viewModel: SignUpViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SignUpUiEffect.NavigateHome -> onAuthSuccess()
                SignUpUiEffect.NavigateFirstWalletSetup -> onFirstWalletRequired()
                SignUpUiEffect.NavigateToSignIn -> onNavigateToSignIn()
                is SignUpUiEffect.ShowMessage -> onShowInfoMessage(effect.message)
            }
        }
    }

    SignUpScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
