package com.example.moneytrackerai.feature.transaction.presentation.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionItemDraft
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.presentation.add.component.TransactionItemFormResult
import com.example.moneytrackerai.feature.transaction.domain.usecase.CreateTransactionUseCase
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletsUseCase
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
class AddTransactionViewModel @Inject constructor(
    private val createTransactionUseCase: CreateTransactionUseCase,
    private val getWalletsUseCase: GetWalletsUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val initialType = TransactionType.fromKey(savedStateHandle[AddTransactionTypeArg])

    private val _uiState = MutableStateFlow(
        AddTransactionUiState(
            type = initialType,
            categories = categoriesFor(initialType),
            selectedCategory = categoriesFor(initialType).firstOrNull(),
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<AddTransactionUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadWallets()
    }

    fun onEvent(event: AddTransactionUiEvent) {
        when (event) {
            AddTransactionUiEvent.OnBackClick,
            AddTransactionUiEvent.OnCancelClick,
            -> sendEffect(AddTransactionUiEffect.NavigateBack)
            is AddTransactionUiEvent.OnTypeSelected -> selectType(event.type)
            is AddTransactionUiEvent.OnAmountChanged -> updateAmount(event.amount)
            AddTransactionUiEvent.OnCurrencyClick -> sendEffect(AddTransactionUiEffect.OpenCurrencyPicker)
            is AddTransactionUiEvent.OnCurrencyChanged -> _uiState.update { it.copy(currencyCode = event.currencyCode) }
            is AddTransactionUiEvent.OnTitleChanged -> _uiState.update { it.copy(title = event.title) }
            AddTransactionUiEvent.OnWalletClick -> _uiState.update { it.copy(showWalletPicker = true) }
            is AddTransactionUiEvent.OnWalletSelected -> {
                _uiState.update {
                    it.copy(
                        selectedWallet = event.wallet,
                        currencyCode = event.wallet.currencyCode,
                        showWalletPicker = false,
                        fieldErrors = it.fieldErrors - AddTransactionField.Wallet,
                    )
                }
            }
            AddTransactionUiEvent.OnDismissWalletPicker -> _uiState.update { it.copy(showWalletPicker = false) }
            AddTransactionUiEvent.OnCategoryClick -> _uiState.update { it.copy(showCategoryPicker = true) }
            is AddTransactionUiEvent.OnCategorySelected -> {
                _uiState.update { it.copy(selectedCategory = event.category, showCategoryPicker = false) }
            }
            AddTransactionUiEvent.OnDismissCategoryPicker -> _uiState.update { it.copy(showCategoryPicker = false) }
            AddTransactionUiEvent.OnDateTimeClick -> sendEffect(AddTransactionUiEffect.OpenDateTimePicker)
            is AddTransactionUiEvent.OnNoteChanged -> _uiState.update { it.copy(note = event.note) }
            AddTransactionUiEvent.OnConfirmAiSuggestion -> {
                _uiState.update {
                    it.copy(
                        selectedCategory = it.aiSuggestionCategory,
                        aiSuggestionVisible = false,
                    )
                }
            }
            AddTransactionUiEvent.OnAddItemClick -> _uiState.update { it.copy(itemEditor = TransactionItemEditorUiState()) }
            is AddTransactionUiEvent.OnEditItemClick -> editItem(event.itemId)
            is AddTransactionUiEvent.OnDeleteItemClick -> {
                _uiState.update { state -> state.copy(items = state.items.filterNot { it.id == event.itemId }) }
            }
            is AddTransactionUiEvent.OnItemFormSaved -> saveItem(event.result)
            AddTransactionUiEvent.OnDismissItemEditor -> _uiState.update { it.copy(itemEditor = null) }
            AddTransactionUiEvent.OnAddAttachmentClick,
            AddTransactionUiEvent.OnRetakePhotoClick,
            AddTransactionUiEvent.OnUploadNewAttachmentClick,
            -> sendEffect(AddTransactionUiEffect.OpenAttachmentOptions)
            AddTransactionUiEvent.OnLocationClick -> sendEffect(AddTransactionUiEffect.OpenLocationPicker)
            is AddTransactionUiEvent.OnExcludeFromReportChanged -> {
                _uiState.update { it.copy(isExcludedFromReport = event.excluded) }
            }
            AddTransactionUiEvent.OnSaveClick -> saveTransaction()
            AddTransactionUiEvent.OnDismissError -> _uiState.update { it.copy(generalError = null) }
        }
    }

    private fun loadWallets() {
        viewModelScope.launch {
            when (val result = getWalletsUseCase(page = 1, limit = 50)) {
                is AppResult.Success -> {
                    val walletOptions = result.data.map { it.toOptionUiModel() }
                    val selected = walletOptions.firstOrNull { it.isDefault } ?: walletOptions.firstOrNull()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            wallets = walletOptions,
                            selectedWallet = selected,
                            currencyCode = selected?.currencyCode ?: it.currencyCode,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, generalError = result.error)
                    }
                    sendEffect(AddTransactionUiEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun selectType(type: TransactionType) {
        val categories = categoriesFor(type)
        _uiState.update {
            it.copy(
                type = type,
                categories = categories,
                selectedCategory = categories.firstOrNull(),
                aiSuggestionCategory = categories.firstOrNull() ?: it.aiSuggestionCategory,
            )
        }
    }

    private fun updateAmount(amount: String) {
        val sanitized = amount.filter { it.isDigit() || it == '.' || it == ',' }
        _uiState.update {
            it.copy(
                amountText = sanitized,
                fieldErrors = it.fieldErrors - AddTransactionField.Amount,
            )
        }
    }

    private fun editItem(itemId: String) {
        val item = uiState.value.items.firstOrNull { it.id == itemId } ?: return
        _uiState.update {
            it.copy(
                itemEditor = TransactionItemEditorUiState(
                    editingItemId = item.id,
                    name = item.name,
                    quantity = item.quantity.toString(),
                    unitPrice = item.unitPriceText,
                )
            )
        }
    }

    private fun saveItem(result: TransactionItemFormResult) {
        val state = uiState.value
        val editor = state.itemEditor ?: return
        val name = result.name.trim()
        val quantity = result.quantity.toBigDecimalOrNull()?.toInt()
        val amount = result.amount.toMoneyOrNull()
        if (name.isBlank() || quantity == null || quantity <= 0 || amount == null || amount <= BigDecimal.ZERO) {
            _uiState.update {
                it.copy(itemEditor = editor.copy(error = "Enter item name, quantity, and amount."))
            }
            return
        }
        val unitPrice = result.unitPrice?.toMoneyOrNull()
            ?: amount.divide(BigDecimal(quantity), 6, java.math.RoundingMode.HALF_UP)

        val item = TransactionItemUiModel(
            id = editor.editingItemId ?: "item-${System.nanoTime()}",
            name = name,
            quantity = quantity,
            unitPriceText = unitPrice?.stripTrailingZeros()?.toPlainString().orEmpty(),
            amount = amount,
            currencyCode = result.currencyCode,
            categoryId = result.categoryId,
            categoryName = result.categoryName,
            categoryIconKey = result.categoryIconKey,
            note = result.note,
            isExcludedFromReport = result.isExcludedFromReport,
            isAutoGenerated = result.isAutoGenerated,
            isAiDetection = result.isAiDetection,
        )

        _uiState.update {
            val nextItems = if (editor.editingItemId == null) {
                it.items + item
            } else {
                it.items.map { current -> if (current.id == editor.editingItemId) item else current }
            }
            it.copy(items = nextItems, itemEditor = null)
        }
    }

    private fun saveTransaction() {
        val state = uiState.value
        val errors = buildMap {
            if (state.amount == null || state.amount!! <= BigDecimal.ZERO) {
                put(AddTransactionField.Amount, AddTransactionField.Amount.errorStringRes())
            }
            if (state.selectedWallet == null) {
                put(AddTransactionField.Wallet, AddTransactionField.Wallet.errorStringRes())
            }
            if (state.selectedDateIso.isBlank()) {
                put(AddTransactionField.Date, AddTransactionField.Date.errorStringRes())
            }
        }
        if (errors.isNotEmpty()) {
            _uiState.update { it.copy(fieldErrors = errors) }
            return
        }
        val wallet = state.selectedWallet ?: return
        val amount = state.amount ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null) }
            val draft = CreateTransactionDraft(
                title = state.title.trim().takeIf { it.isNotEmpty() },
                description = state.note.trim().takeIf { it.isNotEmpty() },
                type = state.type,
                amount = amount,
                currencyCode = state.currencyCode,
                date = state.selectedDateIso,
                note = state.note.trim().takeIf { it.isNotEmpty() },
                imageUrls = state.attachments.map { it.url },
                isAiDetection = state.aiSuggestionVisible,
                isExcludedFromReport = state.isExcludedFromReport,
                exchangeRate = null,
                rawAmount = null,
                rawCurrencyCode = null,
                walletId = wallet.id,
                categoryId = state.selectedCategory?.id,
                locationId = state.selectedLocation?.id,
                placeId = state.selectedLocation?.placeId,
                items = state.items.map { item ->
                    CreateTransactionItemDraft(
                        name = item.name,
                        quantity = item.quantity,
                        unitPrice = item.unitPriceText.toMoneyOrNull() ?: BigDecimal.ZERO,
                        amount = item.amount,
                        currencyCode = item.currencyCode,
                        type = state.type,
                        note = item.note,
                        isAutoGenerated = item.isAutoGenerated,
                        isAiDetection = item.isAiDetection,
                        isExcludedFromReport = item.isExcludedFromReport || state.isExcludedFromReport,
                        categoryId = item.categoryId ?: state.selectedCategory?.id,
                        walletId = wallet.id,
                    )
                },
            )
            when (val result = createTransactionUseCase(draft)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    sendEffect(AddTransactionUiEffect.ShowSuccess)
                    sendEffect(AddTransactionUiEffect.NavigateAfterSave)
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, generalError = result.error) }
                    sendEffect(AddTransactionUiEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun Wallet.toOptionUiModel(): TransactionWalletOptionUiModel {
        return TransactionWalletOptionUiModel(
            id = id,
            name = name,
            currencyCode = currencyCode,
            typeLabel = type.label(),
            iconKey = icon,
            isDefault = isDefault,
        )
    }

    private fun WalletType.label(): String {
        return when (this) {
            WalletType.Cash -> "Cash"
            WalletType.BankAccount -> "Bank Account"
            WalletType.EWallet -> "E-Wallet"
            WalletType.Savings -> "Savings"
            WalletType.CreditCard -> "Credit Card"
        }
    }

    private fun String.toMoneyOrNull(): BigDecimal? {
        return replace(",", "")
            .trim()
            .takeIf { it.isNotBlank() }
            ?.let { runCatching { BigDecimal(it) }.getOrNull() }
    }

    private fun String.toBigDecimalOrNull(): BigDecimal? {
        return replace(",", "")
            .trim()
            .takeIf { it.isNotBlank() }
            ?.let { runCatching { BigDecimal(it) }.getOrNull() }
    }

    private fun sendEffect(effect: AddTransactionUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    companion object {
        const val AddTransactionTypeArg = "type"

        private fun categoriesFor(type: TransactionType): List<TransactionCategoryOptionUiModel> {
            return when (type) {
                TransactionType.Income -> defaultIncomeCategories()
                TransactionType.Expense,
                TransactionType.Transfer,
                -> defaultExpenseCategories()
            }
        }
    }
}
