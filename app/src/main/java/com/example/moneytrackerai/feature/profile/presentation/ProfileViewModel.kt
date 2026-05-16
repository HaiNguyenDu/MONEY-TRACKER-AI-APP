package com.example.moneytrackerai.feature.profile.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.feature.auth.domain.model.User
import com.example.moneytrackerai.feature.auth.domain.usecase.GetCurrentUserUseCase
import com.example.moneytrackerai.feature.auth.domain.usecase.LogoutUseCase
import com.example.moneytrackerai.feature.auth.domain.usecase.ObserveAuthSessionUseCase
import com.example.moneytrackerai.feature.profile.domain.usecase.ClearProfileCacheUseCase
import com.example.moneytrackerai.feature.profile.domain.usecase.GetProfileMetaUseCase
import com.example.moneytrackerai.feature.profile.domain.usecase.ObserveProfilePreferencesUseCase
import com.example.moneytrackerai.feature.profile.domain.usecase.UpdateProfilePreferencesUseCase
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletsUseCase
import com.example.moneytrackerai.shared.component.UiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    observeAuthSessionUseCase: ObserveAuthSessionUseCase,
    observeProfilePreferencesUseCase: ObserveProfilePreferencesUseCase,
    private val getCurrentUserUseCase: GetCurrentUserUseCase,
    private val getWalletsUseCase: GetWalletsUseCase,
    private val getProfileMetaUseCase: GetProfileMetaUseCase,
    private val updateProfilePreferencesUseCase: UpdateProfilePreferencesUseCase,
    private val clearProfileCacheUseCase: ClearProfileCacheUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        ProfileUiState(
            appVersion = getProfileMetaUseCase.getAppVersion(),
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<ProfileUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        viewModelScope.launch {
            combine(
                observeAuthSessionUseCase(),
                observeProfilePreferencesUseCase(),
            ) { authSession, preferences ->
                authSession.user to preferences
            }.collect { (user, preferences) ->
                _uiState.update { current ->
                    current.copy(
                        isLoading = false,
                        userName = user.displayUserName(),
                        email = user?.email.orEmpty(),
                        avatarUrl = user?.avatar,
                        initials = user.displayInitials(),
                        language = preferences.language,
                        languageLabel = preferences.language.nativeName,
                        aiBillScanEnabled = preferences.aiBillScanEnabled,
                        aiCategorySuggestionsEnabled = preferences.aiCategorySuggestionsEnabled,
                        smartSpendingInsightsEnabled = preferences.smartSpendingInsightsEnabled,
                        biometricLoginEnabled = preferences.biometricLoginEnabled,
                        appLockEnabled = preferences.appLockEnabled,
                        numberFormatLabel = preferences.language.numberFormatLabel(),
                    )
                }
            }
        }
        refreshRemoteProfile()
        loadWalletAndCacheInfo()
    }

    fun onEvent(event: ProfileUiEvent) {
        when (event) {
            ProfileUiEvent.OnHeaderActionClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileNotificationsComingSoon))
            ProfileUiEvent.OnEditProfileClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileEditComingSoon))
            ProfileUiEvent.OnUpgradePlanClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileUpgradeComingSoon))
            ProfileUiEvent.OnMyWalletsClick,
            ProfileUiEvent.OnDefaultWalletClick,
            -> sendEffect(ProfileUiEffect.NavigateToWallets)
            ProfileUiEvent.OnDefaultCurrencyClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileCurrencyComingSoon))
            ProfileUiEvent.OnBudgetWarningClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileBudgetWarningComingSoon))
            ProfileUiEvent.OnLanguageClick -> _uiState.update { it.copy(isLanguageSheetVisible = true) }
            ProfileUiEvent.OnLanguagePickerDismiss -> _uiState.update { it.copy(isLanguageSheetVisible = false) }
            is ProfileUiEvent.OnLanguageApplied -> applyLanguage(event.language)
            ProfileUiEvent.OnThemeClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileThemeComingSoon))
            ProfileUiEvent.OnDateFormatClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileDateFormatComingSoon))
            ProfileUiEvent.OnNumberFormatClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileNumberFormatComingSoon))
            is ProfileUiEvent.OnAiBillScanChanged -> updateAiBillScan(event.enabled)
            is ProfileUiEvent.OnAiCategorySuggestionsChanged -> updateAiCategorySuggestions(event.enabled)
            is ProfileUiEvent.OnSmartSpendingInsightsChanged -> updateSmartInsights(event.enabled)
            is ProfileUiEvent.OnBiometricLoginChanged -> updateBiometricLogin(event.enabled)
            is ProfileUiEvent.OnAppLockChanged -> updateAppLock(event.enabled)
            ProfileUiEvent.OnChangePasswordClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileChangePasswordComingSoon))
            ProfileUiEvent.OnManageSessionsClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileManageSessionsComingSoon))
            ProfileUiEvent.OnExportDataClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileExportComingSoon))
            ProfileUiEvent.OnPrivacyPolicyClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfilePrivacyComingSoon))
            ProfileUiEvent.OnTermsClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileTermsComingSoon))
            ProfileUiEvent.OnClearCacheClick -> clearCache()
            ProfileUiEvent.OnHelpCenterClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileHelpCenterComingSoon))
            ProfileUiEvent.OnSendFeedbackClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileFeedbackComingSoon))
            ProfileUiEvent.OnRateAppClick -> sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileRateAppComingSoon))
            ProfileUiEvent.OnLogoutClick -> _uiState.update { it.copy(showLogoutDialog = true) }
            ProfileUiEvent.OnConfirmLogout -> logout()
            ProfileUiEvent.OnDismissLogoutDialog -> _uiState.update { it.copy(showLogoutDialog = false) }
            ProfileUiEvent.OnDeleteAccountClick -> _uiState.update { it.copy(showDeleteAccountDialog = true) }
            ProfileUiEvent.OnConfirmDeleteAccount -> {
                _uiState.update { it.copy(showDeleteAccountDialog = false) }
                sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileDeleteAccountComingSoon))
            }
            ProfileUiEvent.OnDismissDeleteAccountDialog -> _uiState.update { it.copy(showDeleteAccountDialog = false) }
        }
    }

    private fun refreshRemoteProfile() {
        viewModelScope.launch {
            when (val result = getCurrentUserUseCase()) {
                is AppResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            userName = result.data.displayUserName(),
                            email = result.data.email.orEmpty(),
                            avatarUrl = result.data.avatar,
                            initials = result.data.displayInitials(),
                        )
                    }
                }
                is AppResult.Error -> Unit
            }
        }
    }

    private fun loadWalletAndCacheInfo() {
        viewModelScope.launch {
            val cacheSizeText = getProfileMetaUseCase.getCacheSizeText()
            _uiState.update { it.copy(cacheSizeText = cacheSizeText) }
        }
        viewModelScope.launch {
            when (val result = getWalletsUseCase(page = 1, limit = 20)) {
                is AppResult.Success -> {
                    val defaultWallet = result.data.firstOrNull { it.isDefault } ?: result.data.firstOrNull()
                    _uiState.update { current ->
                        current.copy(
                            defaultWalletName = defaultWallet?.name?.takeIf { it.isNotBlank() } ?: "Not set",
                            currencyLabel = defaultWallet.currencyLabel(),
                        )
                    }
                }
                is AppResult.Error -> Unit
            }
        }
    }

    private fun applyLanguage(language: AppLanguage) {
        viewModelScope.launch {
            _uiState.update { it.copy(isApplyingLanguage = true) }
            runCatching {
                updateProfilePreferencesUseCase.updateLanguage(language)
            }.onSuccess {
                _uiState.update {
                    it.copy(
                        isLanguageSheetVisible = false,
                        isApplyingLanguage = false,
                        language = language,
                        languageLabel = language.nativeName,
                        numberFormatLabel = language.numberFormatLabel(),
                    )
                }
                sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileLanguageApplied))
            }.onFailure {
                _uiState.update { it.copy(isApplyingLanguage = false) }
                sendEffect(ProfileUiEffect.ShowMessage(UiMessage.LanguageSelectionSaveFailed))
            }
        }
    }

    private fun updateAiBillScan(enabled: Boolean) {
        viewModelScope.launch {
            updateProfilePreferencesUseCase.updateAiBillScanEnabled(enabled)
        }
    }

    private fun updateAiCategorySuggestions(enabled: Boolean) {
        viewModelScope.launch {
            updateProfilePreferencesUseCase.updateAiCategorySuggestionsEnabled(enabled)
        }
    }

    private fun updateSmartInsights(enabled: Boolean) {
        viewModelScope.launch {
            updateProfilePreferencesUseCase.updateSmartSpendingInsightsEnabled(enabled)
        }
    }

    private fun updateBiometricLogin(enabled: Boolean) {
        viewModelScope.launch {
            updateProfilePreferencesUseCase.updateBiometricLoginEnabled(enabled)
            sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileBiometricInformational))
        }
    }

    private fun updateAppLock(enabled: Boolean) {
        viewModelScope.launch {
            updateProfilePreferencesUseCase.updateAppLockEnabled(enabled)
            sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileAppLockInformational))
        }
    }

    private fun clearCache() {
        viewModelScope.launch {
            val updatedCacheSize = clearProfileCacheUseCase()
            _uiState.update { it.copy(cacheSizeText = updatedCacheSize) }
            sendEffect(ProfileUiEffect.ShowMessage(UiMessage.ProfileCacheCleared))
        }
    }

    private fun logout() {
        viewModelScope.launch {
            logoutUseCase()
            _uiState.update { it.copy(showLogoutDialog = false) }
            sendEffect(ProfileUiEffect.NavigateToAuth)
        }
    }

    private fun sendEffect(effect: ProfileUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}

private fun User?.displayUserName(): String {
    return this?.displayName
        ?.substringBefore('@')
        ?.takeIf { it.isNotBlank() }
        ?: this?.email?.substringBefore('@')?.takeIf { it.isNotBlank() }
        ?: "User"
}

private fun User?.displayInitials(): String {
    val name = this?.displayName.orEmpty().trim()
    if (name.isBlank()) return "U"
    val words = name.split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        words.size >= 2 -> "${words.first().first()}${words.last().first()}".uppercase()
        else -> words.first().take(2).uppercase()
    }
}

private fun Wallet?.currencyLabel(): String {
    val code = this?.currencyCode?.uppercase().orEmpty()
    return when (code) {
        "USD" -> "USD ($)"
        "VND" -> "VND (₫)"
        "" -> "VND (₫)"
        else -> code
    }
}

private fun AppLanguage.numberFormatLabel(): String {
    return when (this) {
        AppLanguage.English -> "1,000.00"
        AppLanguage.Vietnamese -> "1.000,00"
    }
}
