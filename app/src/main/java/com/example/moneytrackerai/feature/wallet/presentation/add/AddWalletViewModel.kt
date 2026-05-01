package com.example.moneytrackerai.feature.wallet.presentation.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.domain.model.WalletCurrency
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.domain.usecase.CreateWalletUseCase
import com.example.moneytrackerai.shared.component.UiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddWalletViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createWalletUseCase: CreateWalletUseCase,
) : ViewModel() {

    private val isFirstWalletSetup = savedStateHandle
        .get<String>("setupRequired")
        ?.toBooleanStrictOrNull()
        ?: false

    private val _uiState = MutableStateFlow(
        AddWalletUiState(
            isFirstWalletSetup = isFirstWalletSetup,
            isDefault = isFirstWalletSetup,
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<AddWalletUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onEvent(event: AddWalletUiEvent) {
        when (event) {
            is AddWalletUiEvent.OnNameChanged -> {
                _uiState.update {
                    it.copy(name = event.value, nameError = null, generalError = null)
                }
            }
            is AddWalletUiEvent.OnTypeSelected -> {
                _uiState.update {
                    it.copy(
                        selectedType = event.type,
                        selectedIcon = event.type.defaultIcon(),
                    )
                }
            }
            is AddWalletUiEvent.OnCurrencySelected -> {
                _uiState.update { it.copy(selectedCurrency = event.currency) }
            }
            is AddWalletUiEvent.OnInitialBalanceChanged -> {
                _uiState.update {
                    it.copy(initialBalance = event.value, balanceError = null, generalError = null)
                }
            }
            is AddWalletUiEvent.OnIconSelected -> {
                _uiState.update { it.copy(selectedIcon = event.icon) }
            }
            is AddWalletUiEvent.OnColorSelected -> {
                _uiState.update { it.copy(selectedColorKey = event.colorKey) }
            }
            is AddWalletUiEvent.OnDefaultChanged -> {
                if (!_uiState.value.isFirstWalletSetup) {
                    _uiState.update { it.copy(isDefault = event.isDefault) }
                }
            }
            is AddWalletUiEvent.OnExcludeFromReportChanged -> {
                _uiState.update { it.copy(isExcludedFromReport = event.isExcluded) }
            }
            is AddWalletUiEvent.OnDescriptionChanged -> {
                _uiState.update { it.copy(description = event.value) }
            }
            AddWalletUiEvent.OnSubmitClick -> submit()
            AddWalletUiEvent.OnBackClick -> {
                if (!_uiState.value.isFirstWalletSetup) {
                    sendEffect(AddWalletUiEffect.NavigateBack)
                }
            }
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        val parsedBalance = state.parsedBalance
        val nameError = if (state.name.isBlank()) UiMessage.WalletNameRequired else null
        val balanceError = when {
            state.initialBalance.isBlank() -> UiMessage.WalletBalanceRequired
            parsedBalance == null || parsedBalance < BigDecimal.ZERO -> UiMessage.WalletBalanceInvalid
            else -> null
        }

        if (nameError != null || balanceError != null || parsedBalance == null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    balanceError = balanceError,
                    generalError = null,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (
                val result = createWalletUseCase(
                    name = state.name,
                    type = state.selectedType,
                    icon = state.selectedIcon.key,
                    description = state.description,
                    balance = parsedBalance,
                    currencyCode = state.selectedCurrency.code,
                    isDefault = state.isDefault || state.isFirstWalletSetup,
                    color = state.selectedColorKey,
                    isExcludedFromReport = state.isExcludedFromReport,
                )
            ) {
                is AppResult.Success -> {
                    _effect.send(AddWalletUiEffect.ShowMessage(UiMessage.WalletCreated))
                    _effect.send(
                        if (state.isFirstWalletSetup) {
                            AddWalletUiEffect.NavigateToMain
                        } else {
                            AddWalletUiEffect.NavigateBack
                        }
                    )
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(generalError = result.error) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun sendEffect(effect: AddWalletUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private fun WalletType.defaultIcon(): WalletIcon {
        return when (this) {
            WalletType.Cash -> WalletIcon.Cash
            WalletType.BankAccount -> WalletIcon.Bank
            WalletType.EWallet -> WalletIcon.EWallet
            WalletType.Savings -> WalletIcon.Savings
            WalletType.CreditCard -> WalletIcon.CreditCard
        }
    }
}
