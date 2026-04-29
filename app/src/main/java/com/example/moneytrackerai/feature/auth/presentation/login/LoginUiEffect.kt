package com.example.moneytrackerai.feature.auth.presentation.login

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface LoginUiEffect {
    data object NavigateHome : LoginUiEffect
    data class ShowMessage(val message: UiMessage) : LoginUiEffect
}
