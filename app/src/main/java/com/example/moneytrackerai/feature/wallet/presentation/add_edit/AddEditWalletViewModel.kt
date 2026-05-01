package com.example.moneytrackerai.feature.wallet.presentation.add_edit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletCurrency
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.domain.usecase.CreateWalletUseCase
import com.example.moneytrackerai.feature.wallet.domain.usecase.DeleteWalletUseCase
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletDetailUseCase
import com.example.moneytrackerai.feature.wallet.domain.usecase.UpdateWalletUseCase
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
class AddEditWalletViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createWalletUseCase: CreateWalletUseCase,
    private val updateWalletUseCase: UpdateWalletUseCase,
    private val getWalletDetailUseCase: GetWalletDetailUseCase,
    private val deleteWalletUseCase: DeleteWalletUseCase,
) : ViewModel() {

    private val walletId = savedStateHandle
        .get<String>(AppRoute.EditWallet.WalletIdArg)
        .orEmpty()
    private val isFirstWalletSetup = savedStateHandle
        .get<String>(AppRoute.AddWallet.SetupRequiredArg)
        ?.toBooleanStrictOrNull()
        ?: false

    private val _uiState = MutableStateFlow(
        AddEditWalletUiState(
            mode = if (walletId.isBlank()) WalletFormMode.Add else WalletFormMode.Edit,
            walletId = walletId.takeIf { it.isNotBlank() },
            isFirstWalletSetup = isFirstWalletSetup,
            isDefault = isFirstWalletSetup,
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<AddEditWalletUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        if (walletId.isNotBlank()) {
            loadWallet(walletId)
        }
    }

    fun onEvent(event: AddEditWalletUiEvent) {
        when (event) {
            AddEditWalletUiEvent.OnBackClick,
            AddEditWalletUiEvent.OnCancelClick,
            -> onBack()
            is AddEditWalletUiEvent.OnNameChanged -> {
                _uiState.update { it.copy(name = event.value, nameError = null, generalError = null) }
            }
            is AddEditWalletUiEvent.OnBalanceChanged -> {
                _uiState.update { it.copy(balance = event.value, balanceError = null, generalError = null) }
            }
            is AddEditWalletUiEvent.OnCurrencyChanged -> {
                _uiState.update { it.copy(currency = event.currency, generalError = null) }
            }
            is AddEditWalletUiEvent.OnDescriptionChanged -> {
                _uiState.update { it.copy(description = event.value, generalError = null) }
            }
            is AddEditWalletUiEvent.OnWalletTypeSelected -> {
                _uiState.update {
                    it.copy(
                        type = event.type,
                        selectedIcon = event.type.defaultIcon(),
                        generalError = null,
                    )
                }
            }
            is AddEditWalletUiEvent.OnColorSelected -> {
                _uiState.update { it.copy(selectedColorKey = event.colorKey, generalError = null) }
            }
            is AddEditWalletUiEvent.OnIconSelected -> {
                _uiState.update { it.copy(selectedIcon = event.icon, generalError = null) }
            }
            is AddEditWalletUiEvent.OnDefaultChanged -> {
                if (!_uiState.value.isFirstWalletSetup) {
                    _uiState.update { it.copy(isDefault = event.isDefault) }
                }
            }
            is AddEditWalletUiEvent.OnExcludedChanged -> {
                _uiState.update { it.copy(isExcluded = event.isExcluded) }
            }
            AddEditWalletUiEvent.OnSaveClick -> save()
            AddEditWalletUiEvent.OnDeleteClick -> {
                _uiState.update { it.copy(showDeleteConfirmDialog = true, inlineMessage = null) }
            }
            AddEditWalletUiEvent.OnConfirmDeleteClick -> delete()
            AddEditWalletUiEvent.OnDismissDeleteDialog -> {
                _uiState.update { it.copy(showDeleteConfirmDialog = false) }
            }
            AddEditWalletUiEvent.OnDismissError -> {
                _uiState.update { it.copy(generalError = null, inlineMessage = null) }
            }
        }
    }

    private fun loadWallet(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            when (val result = getWalletDetailUseCase(id)) {
                is AppResult.Success -> {
                    _uiState.update { result.data.toUiState(it) }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isLoading = false, generalError = result.error) }
                }
            }
        }
    }

    private fun save() {
        val state = _uiState.value
        if (!state.isSaveEnabled) return

        val parsedBalance = state.parsedBalance
        val nameError = if (state.name.isBlank()) UiMessage.WalletNameRequired else null
        val balanceError = when {
            state.balance.isBlank() -> UiMessage.WalletBalanceRequired
            parsedBalance == null || parsedBalance < BigDecimal.ZERO -> UiMessage.WalletBalanceInvalid
            else -> null
        }

        if (nameError != null || balanceError != null || parsedBalance == null) {
            _uiState.update {
                it.copy(nameError = nameError, balanceError = balanceError, generalError = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null, inlineMessage = null) }
            val result = if (state.isEditMode) {
                updateWalletUseCase(
                    id = state.walletId.orEmpty(),
                    name = state.name,
                    type = state.type,
                    icon = state.selectedIcon.key,
                    description = state.description,
                    balance = parsedBalance,
                    currencyCode = state.currency.code,
                    color = state.selectedColorKey,
                    isDefault = state.isDefault,
                    isExcludedFromReport = state.isExcluded,
                )
            } else {
                createWalletUseCase(
                    name = state.name,
                    type = state.type,
                    icon = state.selectedIcon.key,
                    description = state.description,
                    balance = parsedBalance,
                    currencyCode = state.currency.code,
                    color = state.selectedColorKey,
                    isDefault = state.isDefault || state.isFirstWalletSetup,
                    isExcludedFromReport = state.isExcluded,
                )
            }

            when (result) {
                is AppResult.Success -> {
                    val message = if (state.isEditMode) {
                        UiMessage.WalletUpdated
                    } else {
                        UiMessage.WalletCreated
                    }
                    _effect.send(AddEditWalletUiEffect.ShowSuccess(message))
                    _effect.send(
                        if (state.isFirstWalletSetup) {
                            AddEditWalletUiEffect.NavigateToMain
                        } else {
                            AddEditWalletUiEffect.WalletSaved
                        }
                    )
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(generalError = result.error) }
                }
            }
            _uiState.update { it.copy(isSaving = false) }
        }
    }

    private fun delete() {
        val state = _uiState.value
        val id = state.walletId ?: return
        if (state.isDefault) {
            _uiState.update {
                it.copy(
                    showDeleteConfirmDialog = false,
                    inlineMessage = UiMessage.WalletDeleteDefaultBlocked,
                )
            }
            sendEffect(AddEditWalletUiEffect.ShowError(UiMessage.WalletDeleteDefaultBlocked))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, generalError = null, inlineMessage = null) }
            when (val result = deleteWalletUseCase(id)) {
                is AppResult.Success -> {
                    _effect.send(AddEditWalletUiEffect.ShowSuccess(UiMessage.WalletDeleted))
                    _effect.send(AddEditWalletUiEffect.WalletDeleted)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(generalError = result.error) }
                }
            }
            _uiState.update { it.copy(isDeleting = false, showDeleteConfirmDialog = false) }
        }
    }

    private fun onBack() {
        if (!_uiState.value.isFirstWalletSetup) {
            sendEffect(AddEditWalletUiEffect.NavigateBack)
        }
    }

    private fun Wallet.toUiState(current: AddEditWalletUiState): AddEditWalletUiState {
        val icon = WalletIcon.fromKey(icon)
        return current.copy(
            isLoading = false,
            name = name,
            balance = balance.stripTrailingZeros().toPlainString(),
            currency = WalletCurrency.fromCode(currencyCode),
            description = description.orEmpty(),
            type = type,
            selectedColorKey = color,
            selectedIcon = icon,
            isDefault = isDefault,
            isExcluded = isExcludedFromReport,
            generalError = null,
        )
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

    private fun sendEffect(effect: AddEditWalletUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
