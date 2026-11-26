package com.example.moneytrackerai.feature.transaction.presentation.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.category.domain.usecase.GetCategoriesUseCase
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocation
import com.example.moneytrackerai.feature.location.domain.model.TransactionLocationSource
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraftLocation
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiTransactionDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.GetAiTransactionDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.UpdateAiTransactionDraftUseCase
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionItemDraft
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.domain.model.UpdateTransactionDraft
import com.example.moneytrackerai.feature.transaction.presentation.add.component.TransactionItemFormResult
import com.example.moneytrackerai.feature.transaction.domain.usecase.CreateTransactionUseCase
import com.example.moneytrackerai.feature.transaction.domain.usecase.GetTransactionDetailUseCase
import com.example.moneytrackerai.feature.transaction.domain.usecase.UpdateTransactionUseCase
import com.example.moneytrackerai.feature.upload.domain.usecase.UploadBillImageUseCase
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletsUseCase
import com.example.moneytrackerai.shared.component.category.CategoryPickerType
import com.example.moneytrackerai.shared.component.category.CategoryPickerUiModel
import com.example.moneytrackerai.shared.component.datetime.DateTimePickerResult
import com.example.moneytrackerai.shared.component.location.TransactionLocationSourceUi
import com.example.moneytrackerai.shared.component.location.TransactionLocationUiModel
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
    private val updateTransactionUseCase: UpdateTransactionUseCase,
    private val getTransactionDetailUseCase: GetTransactionDetailUseCase,
    private val getWalletsUseCase: GetWalletsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getAiTransactionDraftUseCase: GetAiTransactionDraftUseCase,
    private val updateAiTransactionDraftUseCase: UpdateAiTransactionDraftUseCase,
    private val uploadBillImageUseCase: UploadBillImageUseCase,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val editTransactionId: String = savedStateHandle
        .get<String>(AppRoute.EditTransaction.TransactionIdArg)
        .orEmpty()
    private val aiDraftId: String = savedStateHandle
        .get<String>(AppRoute.AiTransactionDraftEdit.DraftIdArg)
        .orEmpty()
    private val initialWalletId: String = savedStateHandle
        .get<String>(AppRoute.AddTransaction.WalletIdArg)
        .orEmpty()
    private val mode: TransactionFormMode = when {
        aiDraftId.isNotBlank() -> TransactionFormMode.DraftEdit(aiDraftId)
        editTransactionId.isNotBlank() -> TransactionFormMode.Edit(editTransactionId)
        else -> TransactionFormMode.Create
    }
    private val initialType = TransactionType.fromKey(savedStateHandle[AddTransactionTypeArg])

    private val _uiState = MutableStateFlow(
        AddTransactionUiState(
            mode = mode,
            transactionId = editTransactionId.takeIf { it.isNotBlank() },
            isInitialLoading = mode is TransactionFormMode.Edit || mode is TransactionFormMode.DraftEdit,
            type = initialType,
            aiSuggestionVisible = mode == TransactionFormMode.Create,
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<AddTransactionUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadWallets()
        loadCategories()
        if (mode is TransactionFormMode.Edit) {
            loadTransaction()
        } else if (mode is TransactionFormMode.DraftEdit) {
            loadAiTransactionDraft()
        }
    }

    fun onEvent(event: AddTransactionUiEvent) {
        when (event) {
            AddTransactionUiEvent.OnBackClick,
            AddTransactionUiEvent.OnCancelClick,
            -> handleExitRequest()
            is AddTransactionUiEvent.OnTypeSelected -> selectType(event.type)
            is AddTransactionUiEvent.OnAmountChanged -> updateAmount(event.amount)
            AddTransactionUiEvent.OnCurrencyClick -> sendEffect(AddTransactionUiEffect.OpenCurrencyPicker)
            is AddTransactionUiEvent.OnCurrencyChanged -> _uiState.update { it.copy(currencyCode = event.currencyCode, hasUnsavedChanges = true) }
            is AddTransactionUiEvent.OnTitleChanged -> _uiState.update { it.copy(title = event.title, hasUnsavedChanges = true) }
            is AddTransactionUiEvent.OnDescriptionChanged -> _uiState.update { it.copy(description = event.description, hasUnsavedChanges = true) }
            AddTransactionUiEvent.OnWalletClick -> _uiState.update { it.copy(showWalletPicker = true) }
            is AddTransactionUiEvent.OnWalletSelected -> {
                _uiState.update {
                    it.copy(
                        selectedWallet = event.wallet,
                        currencyCode = event.wallet.currencyCode,
                        showWalletPicker = false,
                        fieldErrors = it.fieldErrors - AddTransactionField.Wallet,
                        hasUnsavedChanges = true,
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
                _uiState.update {
                    it.copy(
                        selectedCategory = event.category,
                        showCategoryPicker = false,
                        fieldErrors = it.fieldErrors - AddTransactionField.Category,
                        hasUnsavedChanges = true,
                    )
                }
            }
            AddTransactionUiEvent.OnDismissCategoryPicker -> _uiState.update { it.copy(showCategoryPicker = false) }
            AddTransactionUiEvent.OnDateTimeClick -> _uiState.update { it.copy(showDateTimePicker = true) }
            is AddTransactionUiEvent.OnDateTimeSelected -> updateDateTime(event.result)
            AddTransactionUiEvent.OnDismissDateTimePicker -> _uiState.update { it.copy(showDateTimePicker = false) }
            is AddTransactionUiEvent.OnNoteChanged -> _uiState.update { it.copy(note = event.note, hasUnsavedChanges = true) }
            AddTransactionUiEvent.OnConfirmAiSuggestion -> {
                _uiState.update {
                    val suggestion = it.aiSuggestionCategory ?: return@update it
                    it.copy(
                        selectedCategory = suggestion,
                        aiSuggestionVisible = false,
                        hasUnsavedChanges = true,
                    )
                }
            }
            AddTransactionUiEvent.OnAddItemClick -> _uiState.update { it.copy(itemEditor = TransactionItemEditorUiState()) }
            is AddTransactionUiEvent.OnEditItemClick -> editItem(event.itemId)
            is AddTransactionUiEvent.OnDeleteItemClick -> {
                _uiState.update { state ->
                    state.copy(
                        items = state.items.filterNot { it.id == event.itemId },
                        hasUnsavedChanges = true,
                    )
                }
            }
            is AddTransactionUiEvent.OnItemFormSaved -> saveItem(event.result)
            AddTransactionUiEvent.OnDismissItemEditor -> _uiState.update { it.copy(itemEditor = null) }
            AddTransactionUiEvent.OnAddAttachmentClick,
            AddTransactionUiEvent.OnRetakePhotoClick,
            AddTransactionUiEvent.OnUploadNewAttachmentClick,
            -> sendEffect(AddTransactionUiEffect.OpenAttachmentOptions)
            is AddTransactionUiEvent.OnImageSelected -> uploadBillImage(event.uri.toString())
            is AddTransactionUiEvent.OnRemoveImageClick -> {
                _uiState.update { state ->
                    state.copy(
                        attachments = state.attachments.filterNot { it.url == event.url },
                        uploadIds = emptyList(),
                        hasUnsavedChanges = true,
                    )
                }
            }
            AddTransactionUiEvent.OnLocationClick -> _uiState.update { it.copy(showPlaceSearchSheet = true) }
            is AddTransactionUiEvent.OnLocationSelected -> {
                _uiState.update {
                    it.copy(
                        selectedLocation = event.location,
                        showPlaceSearchSheet = false,
                        isLocationTouched = true,
                        hasUnsavedChanges = true,
                    )
                }
            }
            AddTransactionUiEvent.OnLocationCleared -> {
                _uiState.update {
                    it.copy(
                        selectedLocation = null,
                        showPlaceSearchSheet = false,
                        isLocationTouched = true,
                        hasUnsavedChanges = true,
                    )
                }
            }
            AddTransactionUiEvent.OnDismissLocationPicker -> {
                _uiState.update { it.copy(showPlaceSearchSheet = false) }
            }
            is AddTransactionUiEvent.OnExcludeFromReportChanged -> {
                _uiState.update { it.copy(isExcludedFromReport = event.excluded, hasUnsavedChanges = true) }
            }
            AddTransactionUiEvent.OnSaveClick -> saveTransaction()
            AddTransactionUiEvent.OnRetryClick -> {
                when (mode) {
                    is TransactionFormMode.Edit -> loadTransaction()
                    is TransactionFormMode.DraftEdit -> loadAiTransactionDraft()
                    TransactionFormMode.Create -> {
                        loadWallets()
                        loadCategories(force = true)
                    }
                }
            }
            AddTransactionUiEvent.OnDismissDiscardDialog -> _uiState.update { it.copy(showDiscardDialog = false) }
            AddTransactionUiEvent.OnConfirmDiscard -> {
                _uiState.update { it.copy(showDiscardDialog = false) }
                sendEffect(AddTransactionUiEffect.NavigateBack)
            }
            AddTransactionUiEvent.OnDismissError -> _uiState.update { it.copy(generalError = null) }
        }
    }

    private fun uploadBillImage(uriString: String) {
        if (uiState.value.isUploadingAttachment) return
        viewModelScope.launch {
            _uiState.update { it.copy(isUploadingAttachment = true) }
            when (val result = uploadBillImageUseCase(uriString)) {
                is AppResult.Success -> {
                    val uploaded = result.data
                    val url = uploaded.url?.takeIf { it.isNotBlank() }
                    if (url == null) {
                        _uiState.update { it.copy(isUploadingAttachment = false) }
                        sendEffect(
                            AddTransactionUiEffect.ShowError(
                                com.example.moneytrackerai.core.common.result.AppError.Validation(
                                    message = "Upload response is missing a download URL.",
                                )
                            )
                        )
                    } else {
                        _uiState.update {
                            it.copy(
                                isUploadingAttachment = false,
                                attachments = listOf(
                                    TransactionAttachmentUiModel(
                                        url = url,
                                        label = "Bill image",
                                    )
                                ),
                                uploadIds = listOf(uploaded.id).filter { id -> id.isNotBlank() },
                                hasUnsavedChanges = true,
                            )
                        }
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isUploadingAttachment = false) }
                    sendEffect(AddTransactionUiEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun handleExitRequest() {
        val state = uiState.value
        if ((state.mode is TransactionFormMode.Edit || state.mode is TransactionFormMode.DraftEdit) && state.hasUnsavedChanges) {
            _uiState.update { it.copy(showDiscardDialog = true) }
        } else {
            sendEffect(AddTransactionUiEffect.NavigateBack)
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
                            selectedCategory = it.selectedCategory?.let { selected ->
                                typedCategories.firstOrNull { category -> category.id == selected.id }
                                    ?: selected.takeIf { selected.type == currentType }
                            },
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
                    _uiState.update {
                        val selected = when {
                            it.selectedWallet != null -> walletOptions.firstOrNull { wallet -> wallet.id == it.selectedWallet.id } ?: it.selectedWallet
                            it.mode is TransactionFormMode.Edit -> null
                            initialWalletId.isNotBlank() -> {
                                walletOptions.firstOrNull { wallet -> wallet.id == initialWalletId }
                                    ?: walletOptions.firstOrNull { wallet -> wallet.isDefault }
                                    ?: walletOptions.firstOrNull()
                            }
                            else -> walletOptions.firstOrNull { wallet -> wallet.isDefault } ?: walletOptions.firstOrNull()
                        }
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

    private fun loadTransaction() {
        if (editTransactionId.isBlank()) {
            _uiState.update {
                it.copy(
                    isInitialLoading = false,
                    isLoading = false,
                    generalError = com.example.moneytrackerai.core.common.result.AppError.NotFound(),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isInitialLoading = true, generalError = null) }
            when (val result = getTransactionDetailUseCase(editTransactionId)) {
                is AppResult.Success -> {
                    _uiState.update { current ->
                        current.prefillFromTransaction(result.data)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            isLoading = false,
                            generalError = result.error,
                        )
                    }
                    sendEffect(AddTransactionUiEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun loadAiTransactionDraft() {
        if (aiDraftId.isBlank()) {
            _uiState.update {
                it.copy(
                    isInitialLoading = false,
                    isLoading = false,
                    generalError = com.example.moneytrackerai.core.common.result.AppError.NotFound(),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isInitialLoading = true, generalError = null) }
            when (val result = getAiTransactionDraftUseCase(aiDraftId)) {
                is AppResult.Success -> {
                    val draft = result.data.draftTransaction
                    if (draft == null) {
                        _uiState.update {
                            it.copy(
                                isInitialLoading = false,
                                isLoading = false,
                                generalError = com.example.moneytrackerai.core.common.result.AppError.NotFound(),
                            )
                        }
                    } else {
                        _uiState.update { current -> current.prefillFromAiDraft(draft) }
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            isLoading = false,
                            generalError = result.error,
                        )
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
                hasUnsavedChanges = true,
            )
        }
    }

    private fun updateAmount(amount: String) {
        val sanitized = amount.filter { it.isDigit() || it == '.' || it == ',' }
        _uiState.update {
            it.copy(
                amountText = sanitized,
                fieldErrors = it.fieldErrors - AddTransactionField.Amount,
                hasUnsavedChanges = true,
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
            it.copy(
                items = nextItems,
                itemEditor = null,
                hasUnsavedChanges = true,
            )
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
            if (state.selectedCategory == null) {
                put(AddTransactionField.Category, AddTransactionField.Category.errorStringRes())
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
            val result = when (val currentMode = state.mode) {
                TransactionFormMode.Create -> createTransactionUseCase(state.toCreateDraft(wallet, amount))
                is TransactionFormMode.Edit -> updateTransactionUseCase(state.toUpdateDraft(currentMode.transactionId, wallet, amount))
                is TransactionFormMode.DraftEdit -> {
                    saveAiTransactionDraft(currentMode.draftId, state)
                    return@launch
                }
            }
            when (result) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isSaving = false, hasUnsavedChanges = false) }
                    sendEffect(AddTransactionUiEffect.ShowSuccess)
                    when (state.mode) {
                        TransactionFormMode.Create -> sendEffect(AddTransactionUiEffect.NavigateAfterSave)
                        is TransactionFormMode.Edit -> sendEffect(AddTransactionUiEffect.NavigateToTransactionDetail(result.data.id.ifBlank { state.transactionId.orEmpty() }))
                        is TransactionFormMode.DraftEdit -> sendEffect(AddTransactionUiEffect.NavigateAfterSave)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isSaving = false, generalError = result.error) }
                    sendEffect(AddTransactionUiEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun AddTransactionUiState.toCreateDraft(
        wallet: TransactionWalletOptionUiModel,
        amount: BigDecimal,
    ): CreateTransactionDraft {
        return CreateTransactionDraft(
            title = title.cleanOrNull(),
            description = description.cleanOrNull(),
            type = type,
            amount = amount,
            currencyCode = currencyCode,
            date = selectedDateIso,
            note = note.cleanOrNull(),
            imageUrls = attachments.map { it.url },
            isAiDetection = aiSuggestionVisible,
            isExcludedFromReport = isExcludedFromReport,
            exchangeRate = null,
            rawAmount = null,
            rawCurrencyCode = null,
            walletId = wallet.id,
            categoryId = selectedCategory?.id,
            locationId = selectedLocation?.id,
            placeId = selectedLocation?.placeId,
            location = selectedLocation?.toDomainLocation(),
            items = toItemDrafts(wallet.id),
        )
    }

    private suspend fun saveAiTransactionDraft(
        draftId: String,
        state: AddTransactionUiState,
    ) {
        val location = if (state.isLocationTouched) state.selectedLocation else null
        when (
            val result = updateAiTransactionDraftUseCase(
                draftId = draftId,
                override = UpdateAiTransactionDraftOverride(
                    walletId = state.selectedWallet?.id,
                    categoryId = state.selectedCategory?.id,
                    title = state.title.cleanOrNull(),
                    merchantName = state.title.cleanOrNull(),
                    amount = state.amountText.cleanOrNull(),
                    currencyCode = state.currencyCode.cleanOrNull(),
                    transactionDate = state.selectedDateIso.cleanOrNull(),
                    note = state.note.cleanOrNull(),
                    location = location?.toAiDraftLocation(),
                    clearLocation = state.isLocationTouched && state.selectedLocation == null,
                ),
            )
        ) {
            is AppResult.Success -> {
                _uiState.update { it.copy(isSaving = false, hasUnsavedChanges = false) }
                sendEffect(AddTransactionUiEffect.ShowSuccess)
                sendEffect(AddTransactionUiEffect.NavigateAfterSave)
            }
            is AppResult.Error -> {
                _uiState.update { it.copy(isSaving = false, generalError = result.error) }
                sendEffect(AddTransactionUiEffect.ShowError(result.error))
            }
        }
    }

    private fun updateDateTime(result: DateTimePickerResult) {
        val iso = result.toUtcIsoString()
        val dateLabels = iso.toDateLabels()
        _uiState.update {
            it.copy(
                selectedDateIso = iso,
                selectedDateLabel = dateLabels.first,
                selectedTimeLabel = dateLabels.second,
                showDateTimePicker = false,
                fieldErrors = it.fieldErrors - AddTransactionField.Date,
                hasUnsavedChanges = true,
            )
        }
    }

    private fun AddTransactionUiState.toUpdateDraft(
        transactionId: String,
        wallet: TransactionWalletOptionUiModel,
        amount: BigDecimal,
    ): UpdateTransactionDraft {
        return UpdateTransactionDraft(
            transactionId = transactionId,
            title = title.cleanOrNull(),
            description = description.cleanOrNull(),
            type = type,
            amount = amount,
            currencyCode = currencyCode,
            date = selectedDateIso,
            note = note.cleanOrNull(),
            imageUrls = attachments.map { it.url },
            uploadIds = uploadIds,
            isAiDetection = isAiDetection,
            isExcludedFromReport = isExcludedFromReport,
            walletId = wallet.id,
            categoryId = selectedCategory?.id,
            locationId = if (isLocationTouched) selectedLocation?.id else null,
            placeId = if (isLocationTouched) selectedLocation?.placeId else null,
            location = if (isLocationTouched) selectedLocation?.toDomainLocation() else null,
            isLocationTouched = isLocationTouched,
            items = toItemDrafts(wallet.id),
        )
    }

    private fun AddTransactionUiState.toItemDrafts(walletId: String): List<CreateTransactionItemDraft> {
        return items.map { item ->
            CreateTransactionItemDraft(
                name = item.name,
                quantity = item.quantity,
                unitPrice = item.unitPriceText.toMoneyOrNull() ?: BigDecimal.ZERO,
                amount = item.amount,
                currencyCode = item.currencyCode,
                type = type,
                note = item.note,
                isAutoGenerated = item.isAutoGenerated,
                isAiDetection = item.isAiDetection,
                isExcludedFromReport = item.isExcludedFromReport || isExcludedFromReport,
                categoryId = item.categoryId ?: selectedCategory?.id,
                walletId = walletId,
            )
        }
    }

    private fun AddTransactionUiState.prefillFromTransaction(transaction: Transaction): AddTransactionUiState {
        val dateLabels = transaction.occurredAt.toDateLabels()
        val matchingWallet = transaction.walletId?.let { walletId ->
            wallets.firstOrNull { it.id == walletId }
        }
        val fallbackWallet = transaction.walletId?.let { walletId ->
            TransactionWalletOptionUiModel(
                id = walletId,
                name = transaction.walletName ?: "Selected wallet",
                currencyCode = transaction.currencyCode.ifBlank { "VND" },
                typeLabel = transaction.walletType ?: "Wallet",
                iconKey = null,
                isDefault = false,
            )
        }
        val transactionType = transaction.type
        val matchingCategory = transaction.categoryId?.let { categoryId ->
            categoryTree.selectableChildrenFor(transactionType).firstOrNull { it.id == categoryId }
        }
        val fallbackCategory = transaction.categoryId?.let { categoryId ->
            TransactionCategoryOptionUiModel(
                id = categoryId,
                name = transaction.categoryName ?: "Selected category",
                iconKey = transaction.categoryIcon.orEmpty(),
                type = transactionType,
            )
        }
        return copy(
            isInitialLoading = false,
            isLoading = false,
            generalError = null,
            type = transactionType,
            amountText = transaction.amount.abs().stripTrailingZeros().toPlainString(),
            currencyCode = transaction.currencyCode.ifBlank { "VND" },
            selectedWallet = matchingWallet ?: fallbackWallet,
            categories = categoryTree.selectableChildrenFor(transactionType),
            selectedCategory = matchingCategory ?: fallbackCategory,
            selectedDateIso = transaction.occurredAt.cleanOrNull() ?: selectedDateIso,
            selectedDateLabel = dateLabels.first,
            selectedTimeLabel = dateLabels.second,
            title = transaction.title,
            description = transaction.description.orEmpty(),
            note = transaction.note.orEmpty(),
            items = transaction.items.map { item ->
                val quantity = item.quantity.toIntOrSafe()
                TransactionItemUiModel(
                    id = item.id.ifBlank { "item-${item.name}-${item.amount}" },
                    name = item.name.ifBlank { "Item" },
                    quantity = quantity,
                    unitPriceText = item.unitPrice.stripTrailingZeros().toPlainString(),
                    amount = item.amount.abs(),
                    currencyCode = item.currencyCode.ifBlank { transaction.currencyCode.ifBlank { "VND" } },
                    categoryId = item.categoryId,
                    categoryName = item.categoryName,
                    categoryIconKey = item.categoryIcon,
                    note = item.note,
                    isExcludedFromReport = item.isExcludedFromReport,
                    isAutoGenerated = item.isAutoGenerated,
                    isAiDetection = item.isAiDetection,
                )
            },
            attachments = transaction.imageUrls.mapIndexed { index, url ->
                TransactionAttachmentUiModel(
                    url = url,
                    label = "Image ${index + 1}",
                )
            },
            selectedLocation = transaction.location?.let { location ->
                TransactionLocationUiModel(
                    id = transaction.locationId ?: location.id.takeIf { it.isNotBlank() },
                    placeId = transaction.placeId,
                    name = location.name ?: location.address ?: "Selected location",
                    address = location.address.orEmpty(),
                    latitude = location.latitude,
                    longitude = location.longitude,
                    source = TransactionLocationSourceUi.UNKNOWN,
                )
            },
            originalLocation = transaction.location?.let { location ->
                TransactionLocationUiModel(
                    id = transaction.locationId ?: location.id.takeIf { it.isNotBlank() },
                    placeId = transaction.placeId,
                    name = location.name ?: location.address ?: "Selected location",
                    address = location.address.orEmpty(),
                    latitude = location.latitude,
                    longitude = location.longitude,
                    source = TransactionLocationSourceUi.UNKNOWN,
                )
            },
            isLocationTouched = false,
            isExcludedFromReport = transaction.isExcludedFromReport,
            aiSuggestionVisible = false,
            isAiDetection = transaction.isAiDetection,
            fieldErrors = emptyMap(),
            itemEditor = null,
            showWalletPicker = false,
            showCategoryPicker = false,
            showDiscardDialog = false,
            hasUnsavedChanges = false,
        )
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
            name = displayName,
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

    private fun String?.cleanOrNull(): String? {
        return this?.trim()?.takeIf { it.isNotEmpty() }
    }

    private fun String?.toDateLabels(): Pair<String, String> {
        val cleaned = cleanOrNull()
        val parsed = cleaned?.let { value ->
            listOf(
                "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                "yyyy-MM-dd'T'HH:mm:ss'Z'",
                "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
                "yyyy-MM-dd'T'HH:mm:ssXXX",
                "yyyy-MM-dd",
            ).firstNotNullOfOrNull { pattern ->
                runCatching {
                    java.text.SimpleDateFormat(pattern, java.util.Locale.US).apply {
                        timeZone = java.util.TimeZone.getTimeZone("UTC")
                    }.parse(value)
                }.getOrNull()
            }
        }
        if (parsed == null) {
            val timeText = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US)
                .format(java.util.Calendar.getInstance().time)
            return "Hôm nay" to timeText
        }
        val dateText = java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.US).format(parsed)
        val timeText = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.US).format(parsed)
        return dateText to timeText
    }

    private fun DateTimePickerResult.toUtcIsoString(): String {
        val localCalendar = java.util.Calendar.getInstance().apply {
            clear()
            set(java.util.Calendar.YEAR, date.year)
            set(java.util.Calendar.MONTH, date.month - 1)
            set(java.util.Calendar.DAY_OF_MONTH, date.day)
            set(java.util.Calendar.HOUR_OF_DAY, hour.coerceIn(0, 23))
            set(java.util.Calendar.MINUTE, minute.coerceIn(0, 59))
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }.format(localCalendar.time)
    }

    private fun BigDecimal.toIntOrSafe(): Int {
        return runCatching { toInt() }.getOrDefault(1).coerceAtLeast(1)
    }

    private fun TransactionLocationUiModel.toDomainLocation(): TransactionLocation? {
        val lat = latitude ?: return null
        val lng = longitude ?: return null
        if (lat !in -90.0..90.0 || lng !in -180.0..180.0) return null
        return TransactionLocation(
            latitude = lat,
            longitude = lng,
            placeName = name.cleanOrNull(),
            address = address.cleanOrNull(),
            externalPlaceId = externalPlaceId.cleanOrNull() ?: placeId.cleanOrNull(),
            provider = provider.cleanOrNull(),
            source = when (source) {
                TransactionLocationSourceUi.MANUAL_SEARCH -> TransactionLocationSource.MANUAL_SEARCH
                TransactionLocationSourceUi.AI_TEXT_EXTRACTED -> TransactionLocationSource.AI_TEXT_EXTRACTED
                TransactionLocationSourceUi.BILL_EXTRACTED -> TransactionLocationSource.BILL_EXTRACTED
                TransactionLocationSourceUi.CURRENT_LOCATION -> TransactionLocationSource.CURRENT_LOCATION
                TransactionLocationSourceUi.MANUAL_PICK -> TransactionLocationSource.MANUAL_PICK
                TransactionLocationSourceUi.MERCHANT_INFERRED -> TransactionLocationSource.MERCHANT_INFERRED
                TransactionLocationSourceUi.UNKNOWN -> TransactionLocationSource.UNKNOWN
            },
        )
    }

    private fun TransactionLocationUiModel.toAiDraftLocation(): AiTransactionDraftLocation? {
        return AiTransactionDraftLocation(
            placeName = name.cleanOrNull(),
            address = address.cleanOrNull(),
            latitude = latitude,
            longitude = longitude,
            externalPlaceId = externalPlaceId.cleanOrNull() ?: placeId.cleanOrNull(),
            provider = provider.cleanOrNull(),
            source = when (source) {
                TransactionLocationSourceUi.MANUAL_SEARCH -> "MANUAL_SEARCH"
                TransactionLocationSourceUi.AI_TEXT_EXTRACTED -> "AI_TEXT_EXTRACTED"
                TransactionLocationSourceUi.BILL_EXTRACTED -> "BILL_EXTRACTED"
                TransactionLocationSourceUi.CURRENT_LOCATION -> "CURRENT_LOCATION"
                TransactionLocationSourceUi.MANUAL_PICK -> "MANUAL_PICK"
                TransactionLocationSourceUi.MERCHANT_INFERRED -> "MERCHANT_INFERRED"
                TransactionLocationSourceUi.UNKNOWN -> "MANUAL_SEARCH"
            },
        )
    }

    private fun String?.toBigDecimalOrNullSafe(): BigDecimal? {
        return this
            ?.replace(",", "")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.let { runCatching { BigDecimal(it) }.getOrNull() }
    }

    private fun AddTransactionUiState.prefillFromAiDraft(draft: AiTransactionDraft): AddTransactionUiState {
        val dateLabels = draft.date.toDateLabels()
        val draftType = TransactionType.fromKey(draft.type)
        val matchingWallet = draft.walletId?.let { walletId ->
            wallets.firstOrNull { it.id == walletId }
        }
        val fallbackWallet = draft.walletId?.let { walletId ->
            TransactionWalletOptionUiModel(
                id = walletId,
                name = draft.walletName ?: "Selected wallet",
                currencyCode = draft.currencyCode.ifBlank { "VND" },
                typeLabel = "Wallet",
                iconKey = null,
                isDefault = false,
            )
        }
        val matchingCategory = draft.categoryId?.let { categoryId ->
            categoryTree.selectableChildrenFor(draftType).firstOrNull { it.id == categoryId }
        }
        val fallbackCategory = draft.categoryId?.let { categoryId ->
            TransactionCategoryOptionUiModel(
                id = categoryId,
                name = draft.categoryDisplayName ?: draft.categoryName ?: "Selected category",
                iconKey = "",
                type = draftType,
            )
        }
        val draftLocation = draft.toTransactionLocationUiModel()
        return copy(
            isInitialLoading = false,
            isLoading = false,
            generalError = null,
            type = draftType,
            amountText = draft.amount,
            currencyCode = draft.currencyCode.ifBlank { "VND" },
            selectedWallet = matchingWallet ?: fallbackWallet ?: selectedWallet,
            categories = categoryTree.selectableChildrenFor(draftType),
            selectedCategory = matchingCategory ?: fallbackCategory ?: selectedCategory,
            selectedDateIso = draft.date.cleanOrNull() ?: selectedDateIso,
            selectedDateLabel = dateLabels.first,
            selectedTimeLabel = dateLabels.second,
            title = draft.title ?: draft.merchantName ?: "",
            description = "",
            note = draft.note.orEmpty(),
            items = draft.items.map { item ->
                val quantity = item.quantity.toBigDecimalOrNullSafe()?.toIntOrSafe() ?: 1
                val amount = item.amount?.toMoneyOrNull() ?: BigDecimal.ZERO
                TransactionItemUiModel(
                    id = "draft-item-${item.name}-${item.amount}",
                    name = item.name ?: "Item",
                    quantity = quantity,
                    unitPriceText = item.unitPrice?.toMoneyOrNull()
                        ?.stripTrailingZeros()
                        ?.toPlainString()
                        .orEmpty(),
                    amount = amount.abs(),
                    currencyCode = draft.currencyCode.ifBlank { "VND" },
                    categoryId = item.categoryId,
                    categoryName = item.categoryDisplayName ?: item.categoryName,
                    categoryIconKey = null,
                    note = null,
                    isExcludedFromReport = false,
                    isAutoGenerated = item.isAutoGenerated,
                    isAiDetection = item.isAiDetection,
                )
            },
            attachments = draft.imageUrls.mapIndexed { index, url ->
                TransactionAttachmentUiModel(
                    url = url,
                    label = "Image ${index + 1}",
                )
            },
            selectedLocation = draftLocation,
            originalLocation = draftLocation,
            isLocationTouched = false,
            isExcludedFromReport = false,
            aiSuggestionVisible = false,
            isAiDetection = draft.isAiDetection,
            fieldErrors = emptyMap(),
            itemEditor = null,
            showWalletPicker = false,
            showCategoryPicker = false,
            showPlaceSearchSheet = false,
            showDiscardDialog = false,
            hasUnsavedChanges = false,
        )
    }

    private fun AiTransactionDraft.toTransactionLocationUiModel(): TransactionLocationUiModel? {
        val resolvedLatitude = location?.latitude ?: latitude
        val resolvedLongitude = location?.longitude ?: longitude
        val resolvedName = location?.placeName ?: placeName ?: merchantName
        val resolvedAddress = location?.address ?: address
        if (resolvedName.isNullOrBlank() && resolvedAddress.isNullOrBlank() && resolvedLatitude == null && resolvedLongitude == null) {
            return null
        }
        return TransactionLocationUiModel(
            id = null,
            placeId = null,
            name = resolvedName ?: resolvedAddress ?: "Selected location",
            address = resolvedAddress.orEmpty(),
            latitude = resolvedLatitude,
            longitude = resolvedLongitude,
            externalPlaceId = location?.externalPlaceId,
            provider = location?.provider,
            source = TransactionLocationSourceUi.AI_TEXT_EXTRACTED,
        )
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
