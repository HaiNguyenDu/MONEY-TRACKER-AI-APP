package com.example.moneytrackerai.feature.profile.presentation

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface ProfileUiEffect {
    data object NavigateToWallets : ProfileUiEffect
    data object NavigateToEditProfile : ProfileUiEffect
    data object NavigateToAuth : ProfileUiEffect
    data class OpenUrl(val url: String) : ProfileUiEffect
    data class ShowMessage(val message: UiMessage) : ProfileUiEffect
}
