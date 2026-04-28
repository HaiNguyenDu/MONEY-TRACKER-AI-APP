package com.example.moneytrackerai.feature.auth.presentation.signup

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun SignUpRoute(
    onNavigateToSignIn: () -> Unit,
    onAuthSuccess: () -> Unit,
    viewModel: SignUpViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                SignUpUiEffect.NavigateHome -> onAuthSuccess()
                SignUpUiEffect.NavigateToSignIn -> onNavigateToSignIn()
                is SignUpUiEffect.ShowMessage -> Unit
            }
        }
    }

    SignUpScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
