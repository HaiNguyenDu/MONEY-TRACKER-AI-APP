package com.example.moneytrackerai.feature.budget_report.presentation.add

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetPeriod
import com.example.moneytrackerai.feature.budget_report.domain.usecase.CreateBudgetUseCase
import com.example.moneytrackerai.feature.budget_report.domain.usecase.GetBudgetUseCase
import com.example.moneytrackerai.feature.budget_report.domain.usecase.UpdateBudgetUseCase
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiBudgetDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.GetAiBudgetDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.UpdateAiBudgetDraftUseCase
import com.example.moneytrackerai.feature.category.domain.usecase.GetCategoriesUseCase
import com.example.moneytrackerai.shared.component.UiMessage
import com.example.moneytrackerai.shared.component.category.CategoryPickerType
import com.example.moneytrackerai.shared.component.category.CategoryPickerUiModel
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerResult
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AddBudgetViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val createBudgetUseCase: CreateBudgetUseCase,
    private val updateBudgetUseCase: UpdateBudgetUseCase,
    private val getBudgetUseCase: GetBudgetUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val getAiBudgetDraftUseCase: GetAiBudgetDraftUseCase,
    private val updateAiBudgetDraftUseCase: UpdateAiBudgetDraftUseCase,
) : ViewModel() {

    private val budgetId: String = savedStateHandle.get<String>(AppRoute.EditBudget.BudgetIdArg).orEmpty()
    private val aiDraftId: String = savedStateHandle.get<String>(AppRoute.AiBudgetDraftEdit.DraftIdArg).orEmpty()
    private val mode: BudgetFormMode = when {
        aiDraftId.isNotBlank() -> BudgetFormMode.DraftEdit(aiDraftId)
        budgetId.isNotBlank() -> BudgetFormMode.Edit(budgetId)
        else -> BudgetFormMode.Create
    }

    private val _uiState = MutableStateFlow(
        defaultState().copy(
            mode = mode,
            budgetId = budgetId.takeIf { it.isNotBlank() },
            isInitialLoading = mode is BudgetFormMode.Edit || mode is BudgetFormMode.DraftEdit,
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<AddBudgetUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        loadExpenseCategories()
        when (mode) {
            BudgetFormMode.Create -> Unit
            is BudgetFormMode.Edit -> loadBudgetForEdit()
            is BudgetFormMode.DraftEdit -> loadAiBudgetDraft()
        }
    }

    fun onEvent(event: AddBudgetUiEvent) {
        when (event) {
            AddBudgetUiEvent.OnBackClick,
            AddBudgetUiEvent.OnCancelClick,
            -> sendEffect(AddBudgetUiEffect.NavigateBack)

            AddBudgetUiEvent.OnAiSuggestionIconClick -> {
                sendEffect(AddBudgetUiEffect.ShowMessage(UiMessage.BudgetAiSuggestionReady))
            }

            is AddBudgetUiEvent.OnBudgetNameChanged -> {
                _uiState.update {
                    it.copy(budgetName = event.value, nameError = null, generalError = null)
                }
            }

            is AddBudgetUiEvent.OnAmountChanged -> {
                _uiState.update {
                    it.copy(amount = event.value.sanitizeMoneyInput(), amountError = null, generalError = null)
                }
            }

            is AddBudgetUiEvent.OnCurrencyChanged -> {
                _uiState.update { it.copy(currencyCode = event.value, generalError = null) }
            }

            is AddBudgetUiEvent.OnBudgetScopeChanged -> {
                _uiState.update {
                    it.copy(
                        budgetScope = event.value,
                        selectedCategoryId = if (event.value == AddBudgetScope.Total) null else it.selectedCategoryId,
                        categoryError = null,
                        generalError = null,
                    )
                }
            }

            AddBudgetUiEvent.OnCategoryClick -> {
                if (_uiState.value.budgetScope == AddBudgetScope.Category) {
                    loadExpenseCategories()
                    _uiState.update { it.copy(isCategoryPickerVisible = true) }
                }
            }

            is AddBudgetUiEvent.OnCategorySelected -> {
                val category = _uiState.value.categories.flattenCategories()
                    .firstOrNull { it.id == event.categoryId && it.isSelectable }
                _uiState.update {
                    it.copy(
                        selectedCategoryId = category?.id,
                        budgetName = if (it.budgetName.isBlank() && category != null) {
                            "${category.name} Budget"
                        } else {
                            it.budgetName
                        },
                        isCategoryPickerVisible = false,
                        categoryError = null,
                        generalError = null,
                    )
                }
            }

            is AddBudgetUiEvent.OnPeriodSelected -> {
                _uiState.update { it.copy(periodType = event.value, generalError = null) }
            }

            AddBudgetUiEvent.OnChangePeriodClick -> {
                _uiState.update { it.copy(isTimePeriodPickerVisible = true) }
            }

            is AddBudgetUiEvent.OnTimePeriodSelected -> {
                _uiState.update { state ->
                    when (val result = event.result) {
                        is TimePeriodPickerResult.Month -> {
                            state.copy(
                                selectedMonth = BudgetPeriod(result.year, result.month),
                                isTimePeriodPickerVisible = false,
                                generalError = null,
                            )
                        }

                        is TimePeriodPickerResult.DateRange -> {
                            state.copy(
                                selectedRangeStart = result.startDate,
                                selectedRangeEnd = result.endDate,
                                isTimePeriodPickerVisible = false,
                                generalError = null,
                            )
                        }
                    }
                }
            }

            AddBudgetUiEvent.OnDismissCategoryPicker -> {
                _uiState.update { it.copy(isCategoryPickerVisible = false) }
            }

            AddBudgetUiEvent.OnRetryLoadCategories -> {
                loadExpenseCategories(force = true)
            }
            AddBudgetUiEvent.OnRetryLoadBudget -> {
                when (mode) {
                    is BudgetFormMode.Edit -> loadBudgetForEdit()
                    is BudgetFormMode.DraftEdit -> loadAiBudgetDraft()
                    BudgetFormMode.Create -> Unit
                }
            }

            AddBudgetUiEvent.OnDismissTimePeriodPicker -> {
                _uiState.update { it.copy(isTimePeriodPickerVisible = false) }
            }

            AddBudgetUiEvent.OnUseSuggestionClick -> applySuggestion()
            AddBudgetUiEvent.OnCreateBudgetClick -> submit()
            AddBudgetUiEvent.OnDismissError -> {
                _uiState.update { it.copy(generalError = null) }
            }
        }
    }

    private fun loadBudgetForEdit() {
        viewModelScope.launch {
            when (val result = getBudgetUseCase(budgetId)) {
                is AppResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            isInitialLoading = false,
                            budgetName = result.data.name,
                            amount = result.data.amount.stripTrailingZeros().toPlainString(),
                            currencyCode = result.data.currencyCode,
                            budgetScope = if (result.data.categoryId.isNullOrBlank()) AddBudgetScope.Total else AddBudgetScope.Category,
                            periodType = result.data.period.toPeriodType(),
                            selectedMonth = result.data.startDate.toBudgetPeriodOrCurrent(),
                            selectedRangeStart = result.data.startDate.toTimePeriodDateOrToday(),
                            selectedRangeEnd = result.data.endDate.toTimePeriodDateOrToday(),
                            selectedCategoryId = result.data.categoryId,
                            generalError = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            generalError = result.error,
                        )
                    }
                }
            }
        }
    }

    private fun loadAiBudgetDraft() {
        if (aiDraftId.isBlank()) {
            _uiState.update {
                it.copy(
                    isInitialLoading = false,
                    generalError = com.example.moneytrackerai.core.common.result.AppError.NotFound(),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isInitialLoading = true, generalError = null) }
            when (val result = getAiBudgetDraftUseCase(aiDraftId)) {
                is AppResult.Success -> {
                    val draft = result.data.draftBudget
                    if (draft == null) {
                        _uiState.update {
                            it.copy(
                                isInitialLoading = false,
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
                            generalError = result.error,
                        )
                    }
                }
            }
        }
    }

    private fun applySuggestion() {
        _uiState.update { state ->
            val suggestedCategory = state.selectedCategory
                ?: state.categories.flattenCategories().firstOrNull { it.isSelectable }
            state.copy(
                budgetScope = if (suggestedCategory != null) AddBudgetScope.Category else state.budgetScope,
                selectedCategoryId = suggestedCategory?.id,
                budgetName = suggestedCategory?.let { "Monthly ${it.name}" } ?: state.budgetName,
                amount = if (state.currencyCode == "VND") "1500000" else "800",
                nameError = null,
                amountError = null,
                categoryError = null,
                generalError = null,
            )
        }
    }

    private fun loadExpenseCategories(force: Boolean = false) {
        val state = _uiState.value
        if (!force && (state.categories.isNotEmpty() || state.isLoadingCategories)) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoadingCategories = true, categoriesError = null)
            }
            when (val result = getCategoriesUseCase(type = CategoryType.Expense, includeChildren = true)) {
                is AppResult.Success -> {
                    val categories = result.data.map { it.toBudgetPickerUiModel() }
                    _uiState.update { current ->
                        current.copy(
                            categories = categories,
                            selectedCategoryId = current.selectedCategoryId
                                ?.takeIf { selectedId -> categories.flattenCategories().any { it.id == selectedId && it.isSelectable } },
                            isLoadingCategories = false,
                            categoriesError = null,
                        )
                    }
                }

                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingCategories = false,
                            categoriesError = result.error,
                        )
                    }
                }
            }
        }
    }

    private fun submit() {
        val state = _uiState.value
        if (state.isLoading) return

        val parsedAmount = state.parsedAmount
        val nameError = if (state.budgetName.isBlank()) UiMessage.BudgetNameRequired else null
        val amountError = when {
            state.amount.isBlank() -> UiMessage.BudgetAmountRequired
            parsedAmount == null || parsedAmount <= BigDecimal.ZERO -> UiMessage.BudgetAmountInvalid
            else -> null
        }
        val categoryError = if (
            state.budgetScope == AddBudgetScope.Category &&
            state.selectedCategoryId == null
        ) {
            UiMessage.BudgetCategoryRequired
        } else {
            null
        }

        if (nameError != null || amountError != null || categoryError != null || parsedAmount == null) {
            _uiState.update {
                it.copy(
                    nameError = nameError,
                    amountError = amountError,
                    categoryError = categoryError,
                    generalError = null,
                )
            }
            return
        }

        val dateRange = state.toRequestDateRange()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            if (state.mode is BudgetFormMode.DraftEdit) {
                saveAiBudgetDraft(
                    draftId = state.mode.draftId,
                    state = state,
                    amount = parsedAmount,
                    dateRange = dateRange,
                )
                return@launch
            }
            when (
                val result = if (state.mode is BudgetFormMode.Edit && state.budgetId != null) {
                    updateBudgetUseCase(
                        id = state.budgetId,
                        name = state.budgetName,
                        amount = parsedAmount,
                        currencyCode = state.currencyCode,
                        period = state.periodType.apiValue,
                        startDate = dateRange.startIso,
                        endDate = dateRange.endIso,
                        categoryId = if (state.budgetScope == AddBudgetScope.Category) state.selectedCategoryId else null,
                    )
                } else {
                    createBudgetUseCase(
                        name = state.budgetName,
                        amount = parsedAmount,
                        currencyCode = state.currencyCode,
                        period = state.periodType.apiValue,
                        startDate = dateRange.startIso,
                        endDate = dateRange.endIso,
                        categoryId = if (state.budgetScope == AddBudgetScope.Category) {
                            state.selectedCategoryId
                        } else {
                            null
                        },
                    )
                }
            ) {
                is AppResult.Success -> {
                    _effect.send(
                        AddBudgetUiEffect.ShowMessage(
                            if (state.mode is BudgetFormMode.Edit) UiMessage.BudgetUpdated else UiMessage.BudgetCreated
                        )
                    )
                    _effect.send(AddBudgetUiEffect.BudgetSaved(result.data.id.ifBlank { state.budgetId.orEmpty() }))
                }

                is AppResult.Error -> {
                    _uiState.update { it.copy(generalError = result.error) }
                }
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private suspend fun saveAiBudgetDraft(
        draftId: String,
        state: AddBudgetUiState,
        amount: BigDecimal,
        dateRange: RequestDateRange,
    ) {
        when (
            val result = updateAiBudgetDraftUseCase(
                draftId = draftId,
                override = UpdateAiBudgetDraftOverride(
                    name = state.budgetName.trim(),
                    amount = amount.stripTrailingZeros().toPlainString(),
                    currencyCode = state.currencyCode.trim().takeIf { it.isNotEmpty() },
                    startDate = dateRange.startIso,
                    endDate = dateRange.endIso,
                    categoryId = if (state.budgetScope == AddBudgetScope.Category) {
                        state.selectedCategoryId
                    } else {
                        null
                    },
                ),
            )
        ) {
            is AppResult.Success -> {
                _effect.send(AddBudgetUiEffect.ShowMessage(UiMessage.AiChatDraftUpdated))
                _effect.send(AddBudgetUiEffect.BudgetSaved(draftId))
            }
            is AppResult.Error -> {
                _uiState.update { it.copy(generalError = result.error) }
            }
        }
        _uiState.update { it.copy(isLoading = false) }
    }

    private fun sendEffect(effect: AddBudgetUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private fun AddBudgetUiState.toRequestDateRange(): RequestDateRange {
        return when (periodType) {
            AddBudgetPeriodType.Monthly -> RequestDateRange(
                startIso = selectedMonth.startDateIso(),
                endIso = selectedMonth.endDateIso(),
            )

            AddBudgetPeriodType.Yearly -> RequestDateRange(
                startIso = dateToIso(year = selectedMonth.year, month = 1, day = 1, endOfDay = false),
                endIso = dateToIso(year = selectedMonth.year, month = 12, day = 31, endOfDay = true),
            )

            AddBudgetPeriodType.Weekly -> RequestDateRange(
                startIso = selectedRangeStart.toIso(endOfDay = false),
                endIso = selectedRangeEnd.toIso(endOfDay = true),
            )
        }
    }

    private fun String.sanitizeMoneyInput(): String {
        val builder = StringBuilder()
        var hasDecimal = false
        forEach { char ->
            when {
                char.isDigit() -> builder.append(char)
                char == '.' && !hasDecimal -> {
                    builder.append(char)
                    hasDecimal = true
                }
            }
        }
        return builder.toString()
    }

    private data class RequestDateRange(
        val startIso: String,
        val endIso: String,
    )

    private fun AddBudgetUiState.prefillFromAiDraft(draft: AiBudgetDraft): AddBudgetUiState {
        val categoryId = draft.categoryId?.takeIf { it.isNotBlank() }
        return copy(
            isInitialLoading = false,
            budgetName = draft.name,
            amount = draft.amount,
            currencyCode = draft.currencyCode.ifBlank { currencyCode },
            budgetScope = if (categoryId == null) AddBudgetScope.Total else AddBudgetScope.Category,
            periodType = draft.periodType.orEmpty().toPeriodType(),
            selectedMonth = draft.startDate.toBudgetPeriodOrCurrent(),
            selectedRangeStart = draft.startDate.toTimePeriodDateOrToday(),
            selectedRangeEnd = draft.endDate.toTimePeriodDateOrToday(),
            selectedCategoryId = categoryId,
            generalError = null,
        )
    }

    private fun Category.toBudgetPickerUiModel(): CategoryPickerUiModel {
        val childModels = children.map { it.toBudgetPickerUiModel() }
        val model = CategoryPickerUiModel(
            id = id,
            name = displayName,
            type = CategoryPickerType.Expense,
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

    private fun List<CategoryPickerUiModel>.flattenCategories(): List<CategoryPickerUiModel> {
        return flatMap { category ->
            listOf(category) + category.children.flattenCategories()
        }
    }

    private companion object {
        private val UtcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")

        fun defaultState(): AddBudgetUiState {
            val today = TimePeriodDate.today()
            val weekStart = today.startOfWeek()
            val weekEnd = weekStart.plusDays(6)
            return AddBudgetUiState(
                selectedRangeStart = weekStart,
                selectedRangeEnd = weekEnd,
            )
        }

        fun TimePeriodDate.startOfWeek(): TimePeriodDate {
            val calendar = toUtcCalendar()
            calendar.firstDayOfWeek = Calendar.MONDAY
            while (calendar.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
                calendar.add(Calendar.DAY_OF_MONTH, -1)
            }
            return calendar.toDate()
        }

        fun TimePeriodDate.plusDays(days: Int): TimePeriodDate {
            val calendar = toUtcCalendar()
            calendar.add(Calendar.DAY_OF_MONTH, days)
            return calendar.toDate()
        }

        fun TimePeriodDate.toIso(endOfDay: Boolean): String {
            return dateToIso(year = year, month = month, day = day, endOfDay = endOfDay)
        }

        fun dateToIso(year: Int, month: Int, day: Int, endOfDay: Boolean): String {
            val calendar = Calendar.getInstance(UtcTimeZone, Locale.US).apply {
                clear()
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, if (endOfDay) 23 else 0)
                set(Calendar.MINUTE, if (endOfDay) 59 else 0)
                set(Calendar.SECOND, if (endOfDay) 59 else 0)
                set(Calendar.MILLISECOND, if (endOfDay) 999 else 0)
            }
            return "%04d-%02d-%02dT%02d:%02d:%02d.%03dZ".format(
                Locale.US,
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH) + 1,
                calendar.get(Calendar.DAY_OF_MONTH),
                calendar.get(Calendar.HOUR_OF_DAY),
                calendar.get(Calendar.MINUTE),
                calendar.get(Calendar.SECOND),
                calendar.get(Calendar.MILLISECOND),
            )
        }

        fun TimePeriodDate.toUtcCalendar(): Calendar {
            return Calendar.getInstance(UtcTimeZone, Locale.US).apply {
                clear()
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, day)
            }
        }

        fun Calendar.toDate(): TimePeriodDate {
            return TimePeriodDate(
                year = get(Calendar.YEAR),
                month = get(Calendar.MONTH) + 1,
                day = get(Calendar.DAY_OF_MONTH),
            )
        }

        fun String?.toBudgetPeriodOrCurrent(): BudgetPeriod {
            val date = toTimePeriodDateOrToday()
            return BudgetPeriod(year = date.year, month = date.month)
        }

        fun String?.toTimePeriodDateOrToday(): TimePeriodDate {
            val value = this?.trim().orEmpty()
            if (value.isBlank()) return TimePeriodDate.today()
            val match = Regex("(\\d{4})-(\\d{2})-(\\d{2})").find(value) ?: return TimePeriodDate.today()
            return TimePeriodDate(
                year = match.groupValues[1].toIntOrNull() ?: TimePeriodDate.today().year,
                month = match.groupValues[2].toIntOrNull() ?: TimePeriodDate.today().month,
                day = match.groupValues[3].toIntOrNull() ?: TimePeriodDate.today().day,
            )
        }
    }

    private fun String.toPeriodType(): AddBudgetPeriodType {
        return when (trim().lowercase(Locale.US)) {
            "weekly" -> AddBudgetPeriodType.Weekly
            "yearly" -> AddBudgetPeriodType.Yearly
            else -> AddBudgetPeriodType.Monthly
        }
    }
}
