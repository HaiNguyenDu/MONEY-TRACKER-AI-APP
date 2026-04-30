package com.example.moneytrackerai.feature.budget_report.presentation.add

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.core.designsystem.component.MtSecondaryButton
import com.example.moneytrackerai.core.designsystem.component.MtTextField
import com.example.moneytrackerai.shared.component.CategoryIconView
import com.example.moneytrackerai.shared.component.SquareIconButton
import com.example.moneytrackerai.shared.component.InlineErrorBanner
import com.example.moneytrackerai.shared.component.localizedMessage
import com.example.moneytrackerai.shared.component.localizedString
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerBottomSheet
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerMode
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodSelection
import java.math.BigDecimal
import java.text.DateFormatSymbols
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AddBudgetScreen(
    uiState: AddBudgetUiState,
    onEvent: (AddBudgetUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AddBudgetBackgroundBrush),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = MtColors.Primary.copy(alpha = 0.18f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.05f),
            )
            drawCircle(
                color = MtColors.AccentBlue.copy(alpha = 0.14f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.2f, size.height * 0.9f),
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = MtSpacing.lg,
                end = MtSpacing.lg,
                top = MtSpacing.lg,
                bottom = MtSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        ) {
            item {
                AddBudgetHeader(
                    onBackClick = { onEvent(AddBudgetUiEvent.OnBackClick) },
                    onAiClick = { onEvent(AddBudgetUiEvent.OnAiSuggestionIconClick) },
                )
            }

            item {
                EnterSection(index = 0) {
                    BudgetPreviewCard(
                        amountText = formatBudgetAmount(
                            uiState.parsedAmount ?: BigDecimal.ZERO,
                            uiState.currencyCode
                        ),
                        typeText = when (uiState.budgetScope) {
                            AddBudgetScope.Total -> stringResourceCompat(R.string.add_budget_total_budget)
                            AddBudgetScope.Category -> uiState.selectedCategory?.name
                                ?: stringResourceCompat(R.string.add_budget_select_category)
                        },
                        periodText = periodPreviewText(uiState),
                    )
                }
            }

            item {
                EnterSection(index = 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                        SectionTitle(text = stringResourceCompat(R.string.add_budget_scope))
                        BudgetScopeSelector(
                            selectedScope = uiState.budgetScope,
                            onScopeSelected = { onEvent(AddBudgetUiEvent.OnBudgetScopeChanged(it)) },
                        )
                        BudgetInfoCard(scope = uiState.budgetScope)
                    }
                }
            }

            item {
                EnterSection(index = 2) {
                    AddBudgetFormCard(
                        uiState = uiState,
                        onEvent = onEvent,
                    )
                }
            }

            item {
                EnterSection(index = 3) {
                    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                        SectionTitle(text = stringResourceCompat(R.string.add_budget_time_period))
                        BudgetPeriodChipRow(
                            selected = uiState.periodType,
                            onSelected = { onEvent(AddBudgetUiEvent.OnPeriodSelected(it)) },
                        )
                        SelectedBudgetPeriodCard(
                            label = when (uiState.periodType) {
                                AddBudgetPeriodType.Monthly -> stringResourceCompat(R.string.add_budget_selected_month)
                                AddBudgetPeriodType.Weekly -> stringResourceCompat(R.string.add_budget_selected_week)
                                AddBudgetPeriodType.Yearly -> stringResourceCompat(R.string.add_budget_selected_year)
                            },
                            value = periodPreviewText(uiState),
                            onChangeClick = { onEvent(AddBudgetUiEvent.OnChangePeriodClick) },
                        )
                    }
                }
            }

            item {
                EnterSection(index = 4) {
                    BudgetAiSuggestionCard(
                        uiState = uiState,
                        onUseSuggestionClick = { onEvent(AddBudgetUiEvent.OnUseSuggestionClick) },
                    )
                }
            }

            item {
                EnterSection(index = 5) {
                    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                        InlineErrorBanner(
                            message = uiState.generalError?.localizedMessage(),
                        )
                        AddBudgetBottomActions(
                            isLoading = uiState.isLoading,
                            createEnabled = uiState.isCreateEnabled,
                            onCancelClick = { onEvent(AddBudgetUiEvent.OnCancelClick) },
                            onCreateClick = { onEvent(AddBudgetUiEvent.OnCreateBudgetClick) },
                        )
                    }
                }
            }
        }

        AddBudgetCategoryPickerSheet(
            visible = uiState.isCategoryPickerVisible,
            categories = uiState.categories,
            selectedCategoryId = uiState.selectedCategoryId,
            onDismissRequest = { onEvent(AddBudgetUiEvent.OnDismissCategoryPicker) },
            onCategorySelected = { onEvent(AddBudgetUiEvent.OnCategorySelected(it)) },
        )

        TimePeriodPickerBottomSheet(
            visible = uiState.isTimePeriodPickerVisible,
            mode = if (uiState.periodType == AddBudgetPeriodType.Weekly) {
                TimePeriodPickerMode.DateRange
            } else {
                TimePeriodPickerMode.Month
            },
            initialSelection = uiState.timePeriodInitialSelection(),
            onDismissRequest = { onEvent(AddBudgetUiEvent.OnDismissTimePeriodPicker) },
            onApply = { onEvent(AddBudgetUiEvent.OnTimePeriodSelected(it)) },
            onClear = { onEvent(AddBudgetUiEvent.OnDismissTimePeriodPicker) },
        )
    }
}

@Composable
private fun EnterSection(
    index: Int,
    content: @Composable () -> Unit,
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = true,
        enter = fadeIn(animationSpec = tween(220 + index * 35)) +
                slideInVertically(animationSpec = tween(260 + index * 35)) { it / 8 },
        exit = fadeOut() + slideOutVertically { it / 12 },
    ) {
        content()
    }
}

@Composable
private fun AddBudgetHeader(
    onBackClick: () -> Unit,
    onAiClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        SquareIconButton(
            onClick = onBackClick,
            emphasized = true,
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResourceCompat(R.string.add_budget_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResourceCompat(R.string.add_budget_subtitle),
                color = MtColors.TextSecondary.copy(alpha = 0.72f),
                style = MoneyTrackerTypography.bodySmall,
            )
        }

        RoundIconTextButton(
            text = "AI",
            onClick = onAiClick,
            containerColor = MtColors.Primary.copy(alpha = 0.12f),
            contentColor = MtColors.Primary,
        )
    }
}

@Composable
private fun RoundIconTextButton(
    text: String,
    onClick: () -> Unit,
    containerColor: Color,
    contentColor: Color,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        label = "roundButtonScale"
    )
    Box(
        modifier = Modifier
            .size(56.dp)
            .clip(MtShapes.large)
            .background(containerColor)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = contentColor,
            style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun BudgetPreviewCard(
    amountText: String,
    typeText: String,
    periodText: String,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.34f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.14f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(MtShapes.pill)
                        .background(MtColors.Primary.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "$",
                        color = MtColors.Primary,
                        style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                    )
                }
                Spacer(modifier = Modifier.width(MtSpacing.sm))
                Text(
                    text = stringResourceCompat(R.string.add_budget_preview),
                    color = MtColors.TextPrimary.copy(alpha = 0.8f),
                    style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                )
            }

            AnimatedContent(targetState = amountText, label = "budgetPreviewAmount") { text ->
                Text(
                    text = text,
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.displayMedium.copy(fontWeight = FontWeight.Bold),
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MtColors.TextPrimary.copy(alpha = 0.14f)),
            )

            PreviewInfoRow(label = stringResourceCompat(R.string.add_budget_type), value = typeText)
            PreviewInfoRow(
                label = stringResourceCompat(R.string.add_budget_period),
                value = periodText
            )
        }
    }
}

@Composable
private fun PreviewInfoRow(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            color = MtColors.TextSecondary.copy(alpha = 0.72f),
            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.width(96.dp),
        )
        Text(
            text = value,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier
                .clip(MtShapes.pill)
                .background(MtColors.TextPrimary.copy(alpha = 0.08f))
                .border(1.dp, MtColors.TextPrimary.copy(alpha = 0.12f), MtShapes.pill)
                .padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
        )
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = MtColors.TextPrimary,
        style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun BudgetScopeSelector(
    selectedScope: AddBudgetScope,
    onScopeSelected: (AddBudgetScope) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt)
            .padding(MtSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        AddBudgetScope.entries.forEach { scope ->
            val selected = selectedScope == scope
            val color = if (selected) MtColors.Primary.copy(alpha = 0.34f) else Color.Transparent
            Text(
                text = when (scope) {
                    AddBudgetScope.Total -> stringResourceCompat(R.string.add_budget_total_budget)
                    AddBudgetScope.Category -> stringResourceCompat(R.string.add_budget_category_budget)
                },
                modifier = Modifier
                    .weight(1f)
                    .clip(MtShapes.large)
                    .background(color)
                    .clickable { onScopeSelected(scope) }
                    .padding(vertical = MtSpacing.md),
                textAlign = TextAlign.Center,
                color = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun BudgetInfoCard(scope: AddBudgetScope) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.Primary.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.34f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "i",
                color = MtColors.Primary,
                style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .size(24.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.Primary.copy(alpha = 0.18f))
                    .padding(top = 1.dp),
                textAlign = TextAlign.Center,
            )
            Text(
                text = when (scope) {
                    AddBudgetScope.Total -> stringResourceCompat(R.string.add_budget_total_info)
                    AddBudgetScope.Category -> stringResourceCompat(R.string.add_budget_category_info)
                },
                color = MtColors.TextPrimary.copy(alpha = 0.82f),
                style = MoneyTrackerTypography.caption,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun AddBudgetFormCard(
    uiState: AddBudgetUiState,
    onEvent: (AddBudgetUiEvent) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.5f),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            FormLabel(text = stringResourceCompat(R.string.add_budget_name))
            MtTextField(
                value = uiState.budgetName,
                onValueChange = { onEvent(AddBudgetUiEvent.OnBudgetNameChanged(it)) },
                placeholder = stringResourceCompat(R.string.add_budget_name_placeholder),
                isError = uiState.nameError != null,
                supportingText = uiState.nameError?.localizedString(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                Column(
                    modifier = Modifier.weight(1.35f),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)
                ) {
                    FormLabel(text = stringResourceCompat(R.string.add_budget_amount))
                    MtTextField(
                        value = uiState.amount,
                        onValueChange = { onEvent(AddBudgetUiEvent.OnAmountChanged(it)) },
                        placeholder = "0",
                        leadingIcon = {
                            Text(
                                text = currencySymbol(uiState.currencyCode),
                                color = MtColors.TextSecondary,
                                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            )
                        },
                        isError = uiState.amountError != null,
                        supportingText = uiState.amountError?.localizedString(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal,
                            imeAction = ImeAction.Next,
                        ),
                    )
                }
                Column(
                    modifier = Modifier.weight(0.85f),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)
                ) {
                    FormLabel(text = stringResourceCompat(R.string.add_budget_currency))
                    CurrencySelector(
                        currencyCode = uiState.currencyCode,
                        onCurrencyChanged = { onEvent(AddBudgetUiEvent.OnCurrencyChanged(it)) },
                    )
                }
            }

            AnimatedVisibility(visible = uiState.budgetScope == AddBudgetScope.Category) {
                Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
                    FormLabel(text = stringResourceCompat(R.string.add_budget_select_category_required))
                    BudgetCategorySelector(
                        selectedCategory = uiState.selectedCategory,
                        error = uiState.categoryError?.localizedString(),
                        onClick = { onEvent(AddBudgetUiEvent.OnCategoryClick) },
                    )
                }
            }
        }
    }
}

@Composable
private fun FormLabel(text: String) {
    Text(
        text = text,
        color = MtColors.TextPrimary.copy(alpha = 0.82f),
        style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun CurrencySelector(
    currencyCode: String,
    onCurrencyChanged: (String) -> Unit,
) {
    val currencies = listOf("VND", "USD")
    val currentIndex = currencies.indexOf(currencyCode).takeIf { it >= 0 } ?: 0
    val next = currencies[(currentIndex + 1) % currencies.size]
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt)
            .border(1.dp, MtColors.Stroke, MtShapes.large)
            .clickable { onCurrencyChanged(next) }
            .padding(horizontal = MtSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "$currencyCode v",
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun BudgetCategorySelector(
    selectedCategory: AddBudgetCategoryOption?,
    error: String?,
    onClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCardAlt)
                .border(
                    1.dp,
                    if (error != null) MtColors.Danger else MtColors.Stroke.copy(alpha = 0.35f),
                    MtShapes.large,
                )
                .clickable(onClick = onClick)
                .padding(MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            CategoryIconView(
                iconKey = selectedCategory?.iconKey,
                selected = selectedCategory != null,
                size = 48.dp,
                backgroundColor = MtColors.Primary.copy(alpha = 0.15f),
                accentColor = MtColors.SecondaryAccent,
            )
            Text(
                text = selectedCategory?.name
                    ?: stringResourceCompat(R.string.add_budget_select_category),
                color = if (selectedCategory != null) MtColors.TextPrimary else MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = ">",
                color = MtColors.Primary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
        if (error != null) {
            Text(text = error, color = MtColors.Danger, style = MoneyTrackerTypography.caption)
        }
    }
}

@Composable
private fun BudgetPeriodChipRow(
    selected: AddBudgetPeriodType,
    onSelected: (AddBudgetPeriodType) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
        AddBudgetPeriodType.entries.forEach { type ->
            PeriodChip(
                text = when (type) {
                    AddBudgetPeriodType.Monthly -> stringResourceCompat(R.string.add_budget_monthly)
                    AddBudgetPeriodType.Weekly -> stringResourceCompat(R.string.add_budget_weekly)
                    AddBudgetPeriodType.Yearly -> stringResourceCompat(R.string.add_budget_yearly)
                },
                selected = selected == type,
                onClick = { onSelected(type) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PeriodChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor =
        if (selected) MtColors.Primary.copy(alpha = 0.32f) else MtColors.SurfaceCardAlt
    Text(
        text = text,
        modifier = modifier
            .clip(MtShapes.pill)
            .background(containerColor)
            .border(
                1.dp,
                if (selected) MtColors.Primary.copy(alpha = 0.45f) else MtColors.Stroke.copy(alpha = 0.2f),
                MtShapes.pill
            )
            .clickable(onClick = onClick)
            .padding(vertical = MtSpacing.md),
        textAlign = TextAlign.Center,
        color = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
        style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun SelectedBudgetPeriodCard(
    label: String,
    value: String,
    onChangeClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt)
            .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label.uppercase(Locale.getDefault()),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = value,
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
        Text(
            text = stringResourceCompat(R.string.add_budget_change).uppercase(Locale.getDefault()),
            color = MtColors.Primary,
            style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier
                .clip(MtShapes.pill)
                .clickable(onClick = onChangeClick)
                .padding(MtSpacing.sm),
        )
    }
}

@Composable
private fun BudgetAiSuggestionCard(
    uiState: AddBudgetUiState,
    onUseSuggestionClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.TextPrimary.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, MtColors.SecondaryAccent.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.lg),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.SecondaryAccent.copy(alpha = 0.18f)),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                Text(
                    text = stringResourceCompat(R.string.add_budget_ai_suggestion),
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = stringResourceCompat(
                        R.string.add_budget_ai_suggestion_text,
                        uiState.selectedCategory?.name ?: "Food",
                        if (uiState.currencyCode == "VND") "1,500,000 VND" else "$800",
                    ),
                    color = MtColors.TextPrimary.copy(alpha = 0.72f),
                    style = MoneyTrackerTypography.caption,
                )
                MtSecondaryButton(
                    text = stringResourceCompat(R.string.add_budget_use_suggestion),
                    onClick = onUseSuggestionClick,
                    modifier = Modifier.width(190.dp),
                    contentPadding = PaddingValues(
                        horizontal = MtSpacing.md,
                        vertical = MtSpacing.sm
                    ),
                )
            }
        }
    }
}

@Composable
private fun AddBudgetBottomActions(
    isLoading: Boolean,
    createEnabled: Boolean,
    onCancelClick: () -> Unit,
    onCreateClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        MtOutlinedButton(
            text = stringResourceCompat(R.string.add_budget_cancel),
            onClick = onCancelClick,
            modifier = Modifier.weight(0.8f),
            enabled = !isLoading,
        )
        MtPrimaryButton(
            text = stringResourceCompat(R.string.add_budget_create_budget),
            onClick = onCreateClick,
            modifier = Modifier.weight(1.55f),
            enabled = createEnabled,
            isLoading = isLoading,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddBudgetCategoryPickerSheet(
    visible: Boolean,
    categories: List<AddBudgetCategoryOption>,
    selectedCategoryId: String?,
    onDismissRequest: () -> Unit,
    onCategorySelected: (String) -> Unit,
) {
    if (!visible) return

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MtColors.SurfaceCardAlt,
        contentColor = MtColors.TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = MtSpacing.sm, bottom = MtSpacing.xs)
                    .size(width = 42.dp, height = 4.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.TextSecondary.copy(alpha = 0.32f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Text(
                text = stringResourceCompat(R.string.add_budget_select_category),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            )
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                contentPadding = PaddingValues(bottom = MtSpacing.lg),
            ) {
                items(categories, key = { it.id }) { category ->
                    val selected = selectedCategoryId == category.id
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MtShapes.large)
                            .background(if (selected) MtColors.Primary.copy(alpha = 0.2f) else MtColors.SurfaceCard)
                            .clickable { onCategorySelected(category.id) }
                            .padding(MtSpacing.md),
                        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CategoryIconView(
                            iconKey = category.iconKey,
                            selected = selected,
                            size = 44.dp,
                            accentColor = if (selected) MtColors.TextPrimary else MtColors.SecondaryAccent,
                        )
                        Text(
                            text = category.name,
                            color = MtColors.TextPrimary,
                            style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

private fun AddBudgetUiState.timePeriodInitialSelection(): TimePeriodSelection {
    return if (periodType == AddBudgetPeriodType.Weekly) {
        TimePeriodSelection.DateRange(
            startDate = selectedRangeStart,
            endDate = selectedRangeEnd,
        )
    } else {
        TimePeriodSelection.Month(
            year = selectedMonth.year,
            month = selectedMonth.month,
        )
    }
}

@Composable
private fun periodPreviewText(uiState: AddBudgetUiState): String {
    return when (uiState.periodType) {
        AddBudgetPeriodType.Monthly -> "${stringResourceCompat(R.string.add_budget_monthly)} (${uiState.selectedMonth.displayLabel()})"
        AddBudgetPeriodType.Yearly -> "${stringResourceCompat(R.string.add_budget_yearly)} (${uiState.selectedMonth.year})"
        AddBudgetPeriodType.Weekly -> "${stringResourceCompat(R.string.add_budget_weekly)} (${uiState.selectedRangeStart.shortLabel()} - ${uiState.selectedRangeEnd.shortLabel()})"
    }
}

private fun TimePeriodDate.shortLabel(): String {
    val month =
        DateFormatSymbols.getInstance(Locale.ENGLISH).shortMonths.getOrNull(month - 1).orEmpty()
    return "$month $day"
}

@Composable
private fun formatBudgetAmount(amount: BigDecimal, currencyCode: String): String {
    val formatter = remember(currencyCode) {
        NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = if (currencyCode == "VND") 0 else 2
            maximumFractionDigits = if (currencyCode == "VND") 0 else 2
        }
    }
    return when (currencyCode) {
        "USD" -> "$${formatter.format(amount)}"
        "VND" -> "${formatter.format(amount)} VND"
        else -> "${formatter.format(amount)} $currencyCode"
    }
}

private fun currencySymbol(currencyCode: String): String {
    return when (currencyCode) {
        "USD" -> "$"
        "VND" -> "VND"
        else -> currencyCode
    }
}

private val AddBudgetBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        MtColors.Primary.copy(alpha = 0.72f),
        MtColors.Background,
        MtColors.AccentBlue.copy(alpha = 0.32f),
    ),
)

@Composable
private fun stringResourceCompat(id: Int): String = androidx.compose.ui.res.stringResource(id = id)

@Composable
private fun stringResourceCompat(id: Int, vararg formatArgs: Any): String {
    return androidx.compose.ui.res.stringResource(id = id, *formatArgs)
}
