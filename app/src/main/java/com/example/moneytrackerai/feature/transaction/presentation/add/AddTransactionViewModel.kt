package com.example.moneytrackerai.feature.transaction.presentation.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.category.domain.usecase.GetCategoriesUseCase
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionItemDraft
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.presentation.add.component.TransactionItemFormResult
import com.example.moneytrackerai.feature.transaction.domain.usecase.CreateTransactionUseCase
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletsUseCase
import com.example.moneytrackerai.shared.component.category.CategoryPickerType
import com.example.moneytrackerai.shared.component.category.CategoryPickerUiModel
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
    private val getCategoriesUseCase: GetCategoriesUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val initialType = TransactionType.fromKey(savedStateHandle[AddTransactionTypeArg])

    private val _uiState = MutableStateFlow(
        AddTransactionUiState(
            type = initialType,
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<AddTransactionUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadWallets()
        loadCategories()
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
            AddTransactionUiEvent.OnCategoryClick -> {
                _uiState.update { it.copy(showCategoryPicker = true) }
                loadCategories()
            }
            AddTransactionUiEvent.OnRetryCategoriesClick -> loadCategories(force = true)
            is AddTransactionUiEvent.OnCategorySelected -> {
                _uiState.update { it.copy(selectedCategory = event.category, showCategoryPicker = false) }
            }
            AddTransactionUiEvent.OnDismissCategoryPicker -> _uiState.update { it.copy(showCategoryPicker = false) }
            AddTransactionUiEvent.OnDateTimeClick -> sendEffect(AddTransactionUiEffect.OpenDateTimePicker)
            is AddTransactionUiEvent.OnNoteChanged -> _uiState.update { it.copy(note = event.note) }
            AddTransactionUiEvent.OnConfirmAiSuggestion -> {
                _uiState.update {
                    val suggestion = it.aiSuggestionCategory ?: return@update it
                    it.copy(
                        selectedCategory = suggestion,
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

    private fun loadCategories(force: Boolean = false) {
        val state = uiState.value
        if (!force && (state.categoryTree.isNotEmpty() || state.isCategoryLoading)) return
        viewModelScope.launch {
            _uiState.update { it.copy(isCategoryLoading = true, categoryError = null) }
            when (val result = getCategoriesUseCase(includeChildren = true)) {
                is AppResult.Success -> {
                    val tree = result.data.map { it.toPickerUiModel() }
                    val currentType = _uiState.value.type
                    val typedCategories = tree.selectableChildrenFor(currentType)
                    _uiState.update {
                        it.copy(
                            categoryTree = tree,
                            categories = typedCategories,
                            selectedCategory = it.selectedCategory
                                ?.takeIf { selected -> selected.type == currentType && typedCategories.any { category -> category.id == selected.id } },
                            aiSuggestionCategory = typedCategories.firstOrNull() ?: it.aiSuggestionCategory,
                            isCategoryLoading = false,
                            categoryError = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isCategoryLoading = false,
                            categoryError = result.error,
                        )
                    }
                    sendEffect(AddTransactionUiEffect.ShowError(result.error))
                }
            }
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
        val categories = uiState.value.categoryTree.selectableChildrenFor(type)
        _uiState.update {
            it.copy(
                type = type,
                categories = categories,
                selectedCategory = null,
                aiSuggestionCategory = categories.firstOrNull(),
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

    private fun Category.toPickerUiModel(): CategoryPickerUiModel {
        val childModels = children.map { it.toPickerUiModel() }
        val model = CategoryPickerUiModel(
            id = id,
            name = name,
            type = type.toPickerType(),
            iconKey = iconKey,
            parentId = parentId,
            color = color,
            isSystem = isSystem,
            children = childModels,
        )
        return if (parentId == null && childModels.isEmpty()) {
            model.copy(children = listOf(model.asSelfChild()))
        } else {
            model
        }
    }

    private fun CategoryPickerUiModel.asSelfChild(): CategoryPickerUiModel {
        return copy(
            parentId = id,
            children = emptyList(),
        )
    }

    private fun CategoryType.toPickerType(): CategoryPickerType {
        return when (this) {
            CategoryType.Income -> CategoryPickerType.Income
            CategoryType.Expense -> CategoryPickerType.Expense
        }
    }

    private fun List<CategoryPickerUiModel>.selectableChildrenFor(
        type: TransactionType,
    ): List<TransactionCategoryOptionUiModel> {
        val pickerType = type.toPickerType()
        return filter { it.type == pickerType }
            .flatMap { it.flattenChildren() }
            .filter { it.parentId != null }
            .distinctBy { it.id }
            .map { it.toCategoryOption() }
    }

    private fun CategoryPickerUiModel.flattenChildren(): List<CategoryPickerUiModel> {
        return children + children.flatMap { it.flattenChildren() }
    }

    private fun CategoryPickerUiModel.toCategoryOption(): TransactionCategoryOptionUiModel {
        return TransactionCategoryOptionUiModel(
            id = id,
            name = name,
            iconKey = iconKey.orEmpty(),
            type = type.toTransactionType(),
        )
    }

    private fun TransactionType.toPickerType(): CategoryPickerType {
        return when (this) {
            TransactionType.Income -> CategoryPickerType.Income
            TransactionType.Expense,
            TransactionType.Transfer,
            -> CategoryPickerType.Expense
        }
    }

    private fun CategoryPickerType.toTransactionType(): TransactionType {
        return when (this) {
            CategoryPickerType.Income -> TransactionType.Income
            CategoryPickerType.Expense -> TransactionType.Expense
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
    }
}
