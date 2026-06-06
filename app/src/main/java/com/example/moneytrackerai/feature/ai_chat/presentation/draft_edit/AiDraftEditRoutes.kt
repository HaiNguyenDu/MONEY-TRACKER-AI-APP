package com.example.moneytrackerai.feature.ai_chat.presentation.draft_edit

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.core.designsystem.component.MtTextField
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiTransactionDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.ConfirmAiBudgetDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.ConfirmAiTransactionDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.GetAiBudgetDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.GetAiTransactionDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.UpdateAiBudgetDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.UpdateAiTransactionDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.presentation.toPlainMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
fun AiTransactionDraftEditRoute(
    onBackClick: () -> Unit,
    onNavigateToTransactionDetail: (String) -> Unit,
    onShowNotification: (AppNotification) -> Unit,
    viewModel: AiTransactionDraftEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AiDraftEditEffect.NavigateBack -> onBackClick()
                is AiDraftEditEffect.NavigateToDetail -> onNavigateToTransactionDetail(effect.id)
                is AiDraftEditEffect.DraftSaved -> onBackClick()
                is AiDraftEditEffect.ShowMessage -> {
                    onShowNotification(
                        AppNotification(
                            type = effect.type,
                            title = context.notificationTitle(effect.type),
                            message = effect.message,
                        )
                    )
                }
            }
        }
    }

    TransactionDraftEditScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}

@Composable
fun AiBudgetDraftEditRoute(
    onBackClick: () -> Unit,
    onNavigateToBudgetDetail: (String) -> Unit,
    onDraftSaved: (String) -> Unit,
    onShowNotification: (AppNotification) -> Unit,
    viewModel: AiBudgetDraftEditViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AiDraftEditEffect.NavigateBack -> onBackClick()
                is AiDraftEditEffect.NavigateToDetail -> onNavigateToBudgetDetail(effect.id)
                is AiDraftEditEffect.DraftSaved -> onDraftSaved(effect.draftId)
                is AiDraftEditEffect.ShowMessage -> {
                    onShowNotification(
                        AppNotification(
                            type = effect.type,
                            title = context.notificationTitle(effect.type),
                            message = effect.message,
                        )
                    )
                }
            }
        }
    }

    BudgetDraftEditScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}

@HiltViewModel
class AiTransactionDraftEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDraft: GetAiTransactionDraftUseCase,
    private val updateDraft: UpdateAiTransactionDraftUseCase,
    private val confirmDraft: ConfirmAiTransactionDraftUseCase,
) : ViewModel() {
    private val draftId = savedStateHandle.get<String>(AppRoute.AiTransactionDraftEdit.DraftIdArg).orEmpty()
    private val _uiState = MutableStateFlow(AiTransactionDraftEditUiState(draftId = draftId))
    val uiState = _uiState.asStateFlow()
    private val _effect = Channel<AiDraftEditEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadDraft()
    }

    fun onEvent(event: AiTransactionDraftEditEvent) {
        when (event) {
            AiTransactionDraftEditEvent.OnBackClick -> sendEffect(AiDraftEditEffect.NavigateBack)
            AiTransactionDraftEditEvent.OnRetryClick -> loadDraft()
            is AiTransactionDraftEditEvent.OnTitleChanged -> updateField { it.copy(title = event.value, errorMessage = null) }
            is AiTransactionDraftEditEvent.OnAmountChanged -> updateField { it.copy(amount = event.value, errorMessage = null) }
            is AiTransactionDraftEditEvent.OnCurrencyChanged -> updateField { it.copy(currencyCode = event.value, errorMessage = null) }
            is AiTransactionDraftEditEvent.OnWalletChanged -> updateField { it.copy(walletId = event.value, errorMessage = null) }
            is AiTransactionDraftEditEvent.OnCategoryChanged -> updateField { it.copy(categoryId = event.value, errorMessage = null) }
            is AiTransactionDraftEditEvent.OnDateChanged -> updateField { it.copy(transactionDate = event.value, errorMessage = null) }
            is AiTransactionDraftEditEvent.OnNoteChanged -> updateField { it.copy(note = event.value, errorMessage = null) }
            AiTransactionDraftEditEvent.OnSaveClick -> saveDraft(confirmAfterSave = false)
            AiTransactionDraftEditEvent.OnConfirmClick -> saveDraft(confirmAfterSave = true)
        }
    }

    private fun loadDraft() {
        if (draftId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Draft id is missing.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = getDraft(draftId)) {
                is AppResult.Success -> {
                    val draft = result.data.draftTransaction
                    if (draft == null) {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Transaction draft was not found.") }
                        return@launch
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            title = draft.title.orEmpty(),
                            amount = draft.amount,
                            currencyCode = draft.currencyCode,
                            walletId = draft.walletId.orEmpty(),
                            categoryId = draft.categoryId.orEmpty(),
                            transactionDate = draft.date.orEmpty(),
                            note = draft.note.orEmpty(),
                            itemSummaries = draft.items.map {
                                AiDraftItemSummary(name = it.name.orEmpty().ifBlank { "Item" }, amount = it.amount.orEmpty())
                            },
                            canConfirm = result.data.draftState?.canConfirm == true,
                            errorMessage = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.toPlainMessage("Unable to load this draft."),
                        )
                    }
                }
            }
        }
    }

    private fun saveDraft(confirmAfterSave: Boolean) {
        val current = _uiState.value
        val validationError = validateTransaction(current)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }
        _uiState.update {
            it.copy(
                isSaving = !confirmAfterSave,
                isConfirming = confirmAfterSave,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            when (
                val result = updateDraft(
                    draftId = draftId,
                    override = UpdateAiTransactionDraftOverride(
                        walletId = current.walletId.trim().takeIf { it.isNotEmpty() },
                        categoryId = current.categoryId.trim().takeIf { it.isNotEmpty() },
                        title = current.title,
                        merchantName = current.title,
                        amount = current.amount,
                        currencyCode = current.currencyCode,
                        transactionDate = current.transactionDate.trim().takeIf { it.isNotEmpty() },
                        note = current.note.trim().takeIf { it.isNotEmpty() },
                    ),
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            canConfirm = result.data.draftState?.canConfirm ?: it.canConfirm,
                        )
                    }
                    if (confirmAfterSave) {
                        confirmTransactionDraft()
                    } else {
                        sendEffect(AiDraftEditEffect.ShowMessage("Draft saved.", AppNotificationType.Success))
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isConfirming = false,
                            errorMessage = result.error.toPlainMessage("Unable to update this draft."),
                        )
                    }
                }
            }
        }
    }

    private suspend fun confirmTransactionDraft() {
        when (val result = confirmDraft(draftId = draftId, override = ConfirmAiDraftOverride())) {
            is AppResult.Success -> {
                _uiState.update { it.copy(isConfirming = false) }
                sendEffect(AiDraftEditEffect.ShowMessage("Transaction created.", AppNotificationType.Success))
                result.data.transactionId?.takeIf { it.isNotBlank() }?.let {
                    sendEffect(AiDraftEditEffect.NavigateToDetail(it))
                } ?: sendEffect(AiDraftEditEffect.NavigateBack)
            }
            is AppResult.Error -> {
                _uiState.update {
                    it.copy(
                        isConfirming = false,
                        errorMessage = result.error.toPlainMessage("Unable to confirm this draft."),
                    )
                }
            }
        }
    }

    private fun updateField(reducer: (AiTransactionDraftEditUiState) -> AiTransactionDraftEditUiState) {
        _uiState.update(reducer)
    }

    private fun sendEffect(effect: AiDraftEditEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

@HiltViewModel
class AiBudgetDraftEditViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getDraft: GetAiBudgetDraftUseCase,
    private val updateDraft: UpdateAiBudgetDraftUseCase,
    private val confirmDraft: ConfirmAiBudgetDraftUseCase,
) : ViewModel() {
    private val draftId = savedStateHandle.get<String>(AppRoute.AiBudgetDraftEdit.DraftIdArg).orEmpty()
    private val _uiState = MutableStateFlow(AiBudgetDraftEditUiState(draftId = draftId))
    val uiState = _uiState.asStateFlow()
    private val _effect = Channel<AiDraftEditEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadDraft()
    }

    fun onEvent(event: AiBudgetDraftEditEvent) {
        when (event) {
            AiBudgetDraftEditEvent.OnBackClick -> sendEffect(AiDraftEditEffect.NavigateBack)
            AiBudgetDraftEditEvent.OnRetryClick -> loadDraft()
            is AiBudgetDraftEditEvent.OnNameChanged -> updateField { it.copy(name = event.value, errorMessage = null) }
            is AiBudgetDraftEditEvent.OnAmountChanged -> updateField { it.copy(amount = event.value, errorMessage = null) }
            is AiBudgetDraftEditEvent.OnCurrencyChanged -> updateField { it.copy(currencyCode = event.value, errorMessage = null) }
            is AiBudgetDraftEditEvent.OnCategoryChanged -> updateField { it.copy(categoryId = event.value, errorMessage = null) }
            is AiBudgetDraftEditEvent.OnStartDateChanged -> updateField { it.copy(startDate = event.value, errorMessage = null) }
            is AiBudgetDraftEditEvent.OnEndDateChanged -> updateField { it.copy(endDate = event.value, errorMessage = null) }
            AiBudgetDraftEditEvent.OnSaveClick -> saveDraft(confirmAfterSave = false)
            AiBudgetDraftEditEvent.OnConfirmClick -> saveDraft(confirmAfterSave = true)
        }
    }

    private fun loadDraft() {
        if (draftId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, errorMessage = "Draft id is missing.") }
            return
        }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            when (val result = getDraft(draftId)) {
                is AppResult.Success -> {
                    val draft = result.data.draftBudget
                    if (draft == null) {
                        _uiState.update { it.copy(isLoading = false, errorMessage = "Budget draft was not found.") }
                        return@launch
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            name = draft.name,
                            amount = draft.amount,
                            currencyCode = draft.currencyCode,
                            categoryId = draft.categoryId.orEmpty(),
                            startDate = draft.startDate.orEmpty(),
                            endDate = draft.endDate.orEmpty(),
                            canConfirm = result.data.draftState?.canConfirm ?: draft.canConfirm,
                            errorMessage = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.toPlainMessage("Unable to load this draft."),
                        )
                    }
                }
            }
        }
    }

    private fun saveDraft(confirmAfterSave: Boolean) {
        val current = _uiState.value
        val validationError = validateBudget(current)
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }
        _uiState.update {
            it.copy(
                isSaving = !confirmAfterSave,
                isConfirming = confirmAfterSave,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            when (
                val result = updateDraft(
                    draftId = draftId,
                    override = UpdateAiBudgetDraftOverride(
                        name = current.name,
                        amount = current.amount,
                        currencyCode = current.currencyCode,
                        startDate = current.startDate.trim().takeIf { it.isNotEmpty() },
                        endDate = current.endDate.trim().takeIf { it.isNotEmpty() },
                        categoryId = current.categoryId.trim().takeIf { it.isNotEmpty() },
                    ),
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            canConfirm = result.data.draftState?.canConfirm ?: it.canConfirm,
                        )
                    }
                    if (confirmAfterSave) {
                        confirmBudgetDraft()
                    } else {
                        sendEffect(AiDraftEditEffect.ShowMessage("Draft saved.", AppNotificationType.Success))
                        sendEffect(AiDraftEditEffect.DraftSaved(draftId))
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isConfirming = false,
                            errorMessage = result.error.toPlainMessage("Unable to update this draft."),
                        )
                    }
                }
            }
        }
    }

    private suspend fun confirmBudgetDraft() {
        when (val result = confirmDraft(draftId = draftId)) {
            is AppResult.Success -> {
                _uiState.update { it.copy(isConfirming = false) }
                sendEffect(AiDraftEditEffect.ShowMessage("Budget created.", AppNotificationType.Success))
                result.data.budgetId?.takeIf { it.isNotBlank() }?.let {
                    sendEffect(AiDraftEditEffect.NavigateToDetail(it))
                } ?: sendEffect(AiDraftEditEffect.NavigateBack)
            }
            is AppResult.Error -> {
                _uiState.update {
                    it.copy(
                        isConfirming = false,
                        errorMessage = result.error.toPlainMessage("Unable to confirm this draft."),
                    )
                }
            }
        }
    }

    private fun updateField(reducer: (AiBudgetDraftEditUiState) -> AiBudgetDraftEditUiState) {
        _uiState.update(reducer)
    }

    private fun sendEffect(effect: AiDraftEditEffect) {
        viewModelScope.launch { _effect.send(effect) }
    }
}

@Composable
private fun TransactionDraftEditScreen(
    uiState: AiTransactionDraftEditUiState,
    onEvent: (AiTransactionDraftEditEvent) -> Unit,
) {
    DraftEditScaffold(
        title = "Edit transaction draft",
        subtitle = "Review AI values before creating the transaction.",
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage,
        onBackClick = { onEvent(AiTransactionDraftEditEvent.OnBackClick) },
        onRetryClick = { onEvent(AiTransactionDraftEditEvent.OnRetryClick) },
        footer = {
            DraftEditFooter(
                saveLabel = "Save draft",
                confirmLabel = "Confirm",
                isSaving = uiState.isSaving,
                isConfirming = uiState.isConfirming,
                canConfirm = uiState.canConfirm,
                onSaveClick = { onEvent(AiTransactionDraftEditEvent.OnSaveClick) },
                onConfirmClick = { onEvent(AiTransactionDraftEditEvent.OnConfirmClick) },
            )
        },
    ) {
        MtTextField(
            value = uiState.title,
            onValueChange = { onEvent(AiTransactionDraftEditEvent.OnTitleChanged(it)) },
            placeholder = "Merchant or title",
            label = "Title",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.amount,
            onValueChange = { onEvent(AiTransactionDraftEditEvent.OnAmountChanged(it)) },
            placeholder = "0",
            label = "Amount",
            keyboardType = KeyboardType.Number,
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.currencyCode,
            onValueChange = { onEvent(AiTransactionDraftEditEvent.OnCurrencyChanged(it.uppercase())) },
            placeholder = "VND",
            label = "Currency",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.walletId,
            onValueChange = { onEvent(AiTransactionDraftEditEvent.OnWalletChanged(it)) },
            placeholder = "Wallet id",
            label = "Wallet",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.categoryId,
            onValueChange = { onEvent(AiTransactionDraftEditEvent.OnCategoryChanged(it)) },
            placeholder = "Category id",
            label = "Category",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.transactionDate,
            onValueChange = { onEvent(AiTransactionDraftEditEvent.OnDateChanged(it)) },
            placeholder = "2026-06-03T00:00:00.000Z",
            label = "Date",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.note,
            onValueChange = { onEvent(AiTransactionDraftEditEvent.OnNoteChanged(it)) },
            placeholder = "Note",
            label = "Note",
            singleLine = false,
            minHeight = 84.dp,
        )
        DraftItemsCard(items = uiState.itemSummaries)
    }
}

@Composable
private fun BudgetDraftEditScreen(
    uiState: AiBudgetDraftEditUiState,
    onEvent: (AiBudgetDraftEditEvent) -> Unit,
) {
    DraftEditScaffold(
        title = "Edit budget draft",
        subtitle = "Patch the draft first, then confirm when it is complete.",
        isLoading = uiState.isLoading,
        errorMessage = uiState.errorMessage,
        onBackClick = { onEvent(AiBudgetDraftEditEvent.OnBackClick) },
        onRetryClick = { onEvent(AiBudgetDraftEditEvent.OnRetryClick) },
        footer = {
            DraftEditFooter(
                saveLabel = "Save draft",
                confirmLabel = "Confirm",
                isSaving = uiState.isSaving,
                isConfirming = uiState.isConfirming,
                canConfirm = uiState.canConfirm,
                onSaveClick = { onEvent(AiBudgetDraftEditEvent.OnSaveClick) },
                onConfirmClick = { onEvent(AiBudgetDraftEditEvent.OnConfirmClick) },
            )
        },
    ) {
        MtTextField(
            value = uiState.name,
            onValueChange = { onEvent(AiBudgetDraftEditEvent.OnNameChanged(it)) },
            placeholder = "Budget name",
            label = "Name",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.amount,
            onValueChange = { onEvent(AiBudgetDraftEditEvent.OnAmountChanged(it)) },
            placeholder = "0",
            label = "Amount",
            keyboardType = KeyboardType.Number,
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.currencyCode,
            onValueChange = { onEvent(AiBudgetDraftEditEvent.OnCurrencyChanged(it.uppercase())) },
            placeholder = "VND",
            label = "Currency",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.categoryId,
            onValueChange = { onEvent(AiBudgetDraftEditEvent.OnCategoryChanged(it)) },
            placeholder = "Category id or leave empty",
            label = "Category",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.startDate,
            onValueChange = { onEvent(AiBudgetDraftEditEvent.OnStartDateChanged(it)) },
            placeholder = "2026-06-01T00:00:00.000Z",
            label = "Start date",
            minHeight = 56.dp,
        )
        MtTextField(
            value = uiState.endDate,
            onValueChange = { onEvent(AiBudgetDraftEditEvent.OnEndDateChanged(it)) },
            placeholder = "2026-06-30T23:59:59.999Z",
            label = "End date",
            minHeight = 56.dp,
        )
    }
}

@Composable
private fun DraftEditScaffold(
    title: String,
    subtitle: String,
    isLoading: Boolean,
    errorMessage: String?,
    onBackClick: () -> Unit,
    onRetryClick: () -> Unit,
    footer: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DraftEditBackgroundBrush)
            .statusBarsPadding()
            .imePadding(),
    ) {
        DraftEditHeader(title = title, subtitle = subtitle, onBackClick = onBackClick)
        when {
            isLoading -> DraftEditLoading()
            else -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                ) {
                    AnimatedVisibility(visible = !errorMessage.isNullOrBlank()) {
                        DraftEditErrorCard(
                            message = errorMessage.orEmpty(),
                            onRetryClick = onRetryClick,
                        )
                    }
                    content()
                    Spacer(modifier = Modifier.height(MtSpacing.md))
                }
                footer()
            }
        }
    }
}

@Composable
private fun DraftEditHeader(
    title: String,
    subtitle: String,
    onBackClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            onClick = onBackClick,
            shape = MtShapes.pill,
            color = MtColors.SurfaceCardAlt.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.38f)),
            modifier = Modifier.size(40.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.ArrowBackIosNew,
                    contentDescription = null,
                    tint = MtColors.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = MtColors.TextPrimary,
                style = MtTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = MtColors.TextSecondary,
                style = MtTypography.caption,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DraftEditFooter(
    saveLabel: String,
    confirmLabel: String,
    isSaving: Boolean,
    isConfirming: Boolean,
    canConfirm: Boolean,
    onSaveClick: () -> Unit,
    onConfirmClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.26f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MtOutlinedButton(
                text = saveLabel,
                onClick = onSaveClick,
                enabled = !isConfirming,
                isLoading = isSaving,
                modifier = Modifier.weight(1f),
            )
            MtPrimaryButton(
                text = confirmLabel,
                onClick = onConfirmClick,
                enabled = canConfirm && !isSaving,
                isLoading = isConfirming,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DraftEditLoading() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 360.dp),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            color = MtColors.Primary,
            strokeWidth = 2.dp,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun DraftEditErrorCard(
    message: String,
    onRetryClick: () -> Unit,
) {
    Surface(
        shape = MtShapes.large,
        color = MtColors.Danger.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = message,
                color = MtColors.TextPrimary,
                style = MtTypography.caption,
                modifier = Modifier.weight(1f),
            )
            Surface(
                onClick = onRetryClick,
                shape = MtShapes.pill,
                color = MtColors.SurfaceCardAlt,
                modifier = Modifier.size(36.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = MtColors.TextPrimary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DraftItemsCard(items: List<AiDraftItemSummary>) {
    if (items.isEmpty()) return
    Surface(
        shape = MtShapes.large,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.24f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = MtColors.Success,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "Detected items",
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            items.take(4).forEach { item ->
                Text(
                    text = listOf(item.name, item.amount).filter { it.isNotBlank() }.joinToString("  "),
                    color = MtColors.TextSecondary,
                    style = MtTypography.smallCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private fun validateTransaction(state: AiTransactionDraftEditUiState): String? {
    return when {
        state.title.isBlank() -> "Title is required."
        (state.amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO) <= BigDecimal.ZERO -> {
            "Amount must be greater than 0."
        }
        state.currencyCode.isBlank() -> "Currency is required."
        else -> null
    }
}

private fun validateBudget(state: AiBudgetDraftEditUiState): String? {
    return when {
        state.name.isBlank() -> "Name is required."
        (state.amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO) <= BigDecimal.ZERO -> {
            "Amount must be greater than 0."
        }
        state.currencyCode.isBlank() -> "Currency is required."
        state.startDate.isBlank() -> "Start date is required."
        state.endDate.isBlank() -> "End date is required."
        else -> null
    }
}

private fun String.toBigDecimalOrNullSafe(): BigDecimal? {
    return trim().takeIf { it.isNotEmpty() }?.let {
        runCatching { BigDecimal(it) }.getOrNull()
    }
}

private fun android.content.Context.notificationTitle(type: AppNotificationType): String {
    return getString(
        when (type) {
            AppNotificationType.Success -> R.string.notification_success_title
            AppNotificationType.Error -> R.string.notification_error_title
            AppNotificationType.Warning -> R.string.notification_warning_title
            AppNotificationType.Info -> R.string.notification_info_title
        }
    )
}

data class AiTransactionDraftEditUiState(
    val draftId: String,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isConfirming: Boolean = false,
    val canConfirm: Boolean = false,
    val title: String = "",
    val amount: String = "",
    val currencyCode: String = "VND",
    val walletId: String = "",
    val categoryId: String = "",
    val transactionDate: String = "",
    val note: String = "",
    val itemSummaries: List<AiDraftItemSummary> = emptyList(),
    val errorMessage: String? = null,
)

data class AiBudgetDraftEditUiState(
    val draftId: String,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val isConfirming: Boolean = false,
    val canConfirm: Boolean = false,
    val name: String = "",
    val amount: String = "",
    val currencyCode: String = "VND",
    val categoryId: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val errorMessage: String? = null,
)

data class AiDraftItemSummary(
    val name: String,
    val amount: String,
)

sealed interface AiTransactionDraftEditEvent {
    data object OnBackClick : AiTransactionDraftEditEvent
    data object OnRetryClick : AiTransactionDraftEditEvent
    data class OnTitleChanged(val value: String) : AiTransactionDraftEditEvent
    data class OnAmountChanged(val value: String) : AiTransactionDraftEditEvent
    data class OnCurrencyChanged(val value: String) : AiTransactionDraftEditEvent
    data class OnWalletChanged(val value: String) : AiTransactionDraftEditEvent
    data class OnCategoryChanged(val value: String) : AiTransactionDraftEditEvent
    data class OnDateChanged(val value: String) : AiTransactionDraftEditEvent
    data class OnNoteChanged(val value: String) : AiTransactionDraftEditEvent
    data object OnSaveClick : AiTransactionDraftEditEvent
    data object OnConfirmClick : AiTransactionDraftEditEvent
}

sealed interface AiBudgetDraftEditEvent {
    data object OnBackClick : AiBudgetDraftEditEvent
    data object OnRetryClick : AiBudgetDraftEditEvent
    data class OnNameChanged(val value: String) : AiBudgetDraftEditEvent
    data class OnAmountChanged(val value: String) : AiBudgetDraftEditEvent
    data class OnCurrencyChanged(val value: String) : AiBudgetDraftEditEvent
    data class OnCategoryChanged(val value: String) : AiBudgetDraftEditEvent
    data class OnStartDateChanged(val value: String) : AiBudgetDraftEditEvent
    data class OnEndDateChanged(val value: String) : AiBudgetDraftEditEvent
    data object OnSaveClick : AiBudgetDraftEditEvent
    data object OnConfirmClick : AiBudgetDraftEditEvent
}

sealed interface AiDraftEditEffect {
    data object NavigateBack : AiDraftEditEffect
    data class NavigateToDetail(val id: String) : AiDraftEditEffect
    data class DraftSaved(val draftId: String) : AiDraftEditEffect
    data class ShowMessage(
        val message: String,
        val type: AppNotificationType,
    ) : AiDraftEditEffect
}

private val DraftEditBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        MtColors.Background,
        MtColors.SurfaceCardAlt.copy(alpha = 0.98f),
        MtColors.SurfaceCard.copy(alpha = 0.82f),
        Color(0xFF20224A),
    ),
)
