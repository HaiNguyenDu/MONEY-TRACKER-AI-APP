package com.example.moneytrackerai.feature.auth.presentation.signin

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SignInRoute(
    onNavigateToSignUp: () -> Unit,
    onForgotPassword: () -> Unit,
    onAuthSuccess: () -> Unit,
    viewModel: SignInViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SignInUiEffect.NavigateForgotPassword -> onForgotPassword()
                SignInUiEffect.NavigateHome -> onAuthSuccess()
                SignInUiEffect.NavigateToSignUp -> onNavigateToSignUp()
                is SignInUiEffect.ShowMessage -> Unit
            }
        }
    }

    SignInScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
