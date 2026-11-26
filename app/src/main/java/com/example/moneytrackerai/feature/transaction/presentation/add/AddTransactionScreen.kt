package com.example.moneytrackerai.feature.transaction.presentation.add

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Title
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.presentation.add.component.AddTransactionItemBottomSheet
import com.example.moneytrackerai.feature.transaction.presentation.add.component.TransactionItemCategoryUiModel
import com.example.moneytrackerai.feature.transaction.presentation.add.component.TransactionItemFormState
import com.example.moneytrackerai.feature.transaction.presentation.add.component.TransactionItemSheetMode
import com.example.moneytrackerai.shared.component.category.CategoryPickerBottomSheet
import com.example.moneytrackerai.shared.component.category.CategoryPickerType
import com.example.moneytrackerai.shared.component.category.CategoryPickerUiModel
import com.example.moneytrackerai.shared.component.CategoryIconView
import com.example.moneytrackerai.shared.component.datetime.DateTimePickerBottomSheet
import com.example.moneytrackerai.shared.component.datetime.DateTimePickerResult
import com.example.moneytrackerai.shared.component.location.LocationMapPreview
import com.example.moneytrackerai.shared.component.location.LocationMapPreviewUiModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.example.moneytrackerai.shared.component.location.PlaceSearchBottomSheet
import com.example.moneytrackerai.shared.component.location.TransactionLocationUiModel
import com.example.moneytrackerai.shared.component.location.hasValidCoordinates
import com.example.moneytrackerai.shared.component.localizedMessage
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@Composable
fun AddTransactionScreen(
    uiState: AddTransactionUiState,
    onEvent: (AddTransactionUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AddTransactionBackground),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = MtColors.Primary.copy(alpha = 0.17f),
                radius = size.minDimension * 0.62f,
                center = Offset(size.width * 0.96f, size.height * 0.03f),
            )
            drawCircle(
                color = MtColors.AccentBlue.copy(alpha = 0.12f),
                radius = size.minDimension * 0.72f,
                center = Offset(size.width * 0.42f, size.height * 0.98f),
            )
        }

        val showInitialError = (uiState.mode is TransactionFormMode.Edit || uiState.mode is TransactionFormMode.DraftEdit) &&
            uiState.generalError != null &&
            uiState.amountText.isBlank() &&
            !uiState.hasUnsavedChanges

        if (uiState.isInitialLoading) {
            TransactionFormLoadingState()
        } else if (showInitialError) {
            TransactionFormErrorState(
                message = uiState.generalError?.localizedMessage()
                    ?: stringResource(id = R.string.edit_transaction_load_error),
                onRetryClick = { onEvent(AddTransactionUiEvent.OnRetryClick) },
                onBackClick = { onEvent(AddTransactionUiEvent.OnConfirmDiscard) },
            )
        } else {
            LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(
                start = MtSpacing.lg,
                end = MtSpacing.lg,
                top = MtSpacing.xl,
                bottom = 40.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xl),
        ) {
            item {
                AddTransactionHeader(
                    mode = uiState.mode,
                    onBackClick = { onEvent(AddTransactionUiEvent.OnBackClick) },
                    onAiClick = { onEvent(AddTransactionUiEvent.OnAddAttachmentClick) },
                )
            }
            item {
                TransactionTypeSelector(
                    selectedType = uiState.type,
                    onTypeSelected = { onEvent(AddTransactionUiEvent.OnTypeSelected(it)) },
                )
            }
            item {
                TransactionAmountHeroCard(
                    uiState = uiState,
                    onAmountChanged = { onEvent(AddTransactionUiEvent.OnAmountChanged(it)) },
                    onCurrencyClick = { onEvent(AddTransactionUiEvent.OnCurrencyClick) },
                )
            }
            item {
                uiState.generalError?.let { error ->
                    InlineErrorCard(
                        message = error.localizedMessage(),
                        onDismiss = { onEvent(AddTransactionUiEvent.OnDismissError) },
                    )
                }
            }
            item {
                TransactionMainInfoCard(uiState = uiState, onEvent = onEvent)
            }
            item {
                AnimatedVisibility(
                    visible = uiState.aiSuggestionVisible &&
                        uiState.type == TransactionType.Expense &&
                        uiState.aiSuggestionCategory != null,
                    enter = fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 5 },
                    exit = fadeOut(tween(160)),
                ) {
                    TransactionAiDetectedCard(
                        categoryName = uiState.aiSuggestionCategory?.name.orEmpty(),
                        onConfirmClick = { onEvent(AddTransactionUiEvent.OnConfirmAiSuggestion) },
                    )
                }
            }
            item {
                TransactionItemsSection(uiState = uiState, onEvent = onEvent)
            }
            item {
                TransactionAttachmentSection(uiState = uiState, onEvent = onEvent)
            }
            item {
                TransactionLocationSection(uiState = uiState, onEvent = onEvent)
            }
            item {
                TransactionAdvancedOptionsCard(uiState = uiState, onEvent = onEvent)
            }
            item {
                TransactionBottomActions(uiState = uiState, onEvent = onEvent)
            }
        }
        }

        if (uiState.showWalletPicker) {
            WalletPickerSheet(
                wallets = uiState.wallets,
                selectedWalletId = uiState.selectedWallet?.id,
                onWalletSelected = { onEvent(AddTransactionUiEvent.OnWalletSelected(it)) },
                onDismiss = { onEvent(AddTransactionUiEvent.OnDismissWalletPicker) },
            )
        }

        if (uiState.showCategoryPicker) {
            val categoryErrorMessage = uiState.categoryError?.localizedMessage()
            CategoryPickerBottomSheet(
                visible = true,
                categories = uiState.categoryTree,
                selectedCategoryId = uiState.selectedCategory?.pickerId,
                initialType = uiState.type.toCategoryPickerType(),
                allowedType = uiState.type.toCategoryPickerType(),
                isLoading = uiState.isCategoryLoading,
                errorMessage = categoryErrorMessage,
                closeOnSelect = false,
                onDismissRequest = { onEvent(AddTransactionUiEvent.OnDismissCategoryPicker) },
                onCategorySelected = { },
                onRetryClick = { onEvent(AddTransactionUiEvent.OnRetryCategoriesClick) },
                onApply = { category ->
                    onEvent(AddTransactionUiEvent.OnCategorySelected(category.toTransactionCategoryOption(uiState.categories)))
                },
            )
        }

        AddTransactionItemBottomSheet(
            visible = uiState.itemEditor != null,
            mode = if (uiState.itemEditor?.editingItemId == null) TransactionItemSheetMode.Add else TransactionItemSheetMode.Edit,
            initialItem = uiState.itemEditor?.toItemFormState(uiState),
            currencyCode = uiState.currencyCode,
            transactionType = uiState.type,
            categories = uiState.categories.map { it.toItemCategoryUiModel() },
            onDismissRequest = { onEvent(AddTransactionUiEvent.OnDismissItemEditor) },
            onSaveItem = { onEvent(AddTransactionUiEvent.OnItemFormSaved(it)) },
            onCategoryClick = { },
        )

        DateTimePickerBottomSheet(
            visible = uiState.showDateTimePicker,
            initialSelection = remember(uiState.selectedDateIso) { uiState.toDateTimePickerResult() },
            onDismissRequest = { onEvent(AddTransactionUiEvent.OnDismissDateTimePicker) },
            onApply = { onEvent(AddTransactionUiEvent.OnDateTimeSelected(it)) },
        )

        PlaceSearchBottomSheet(
            visible = uiState.showPlaceSearchSheet,
            currentLocation = uiState.selectedLocation,
            onDismiss = { onEvent(AddTransactionUiEvent.OnDismissLocationPicker) },
            onLocationSelected = { onEvent(AddTransactionUiEvent.OnLocationSelected(it)) },
            onLocationCleared = { onEvent(AddTransactionUiEvent.OnLocationCleared) },
        )

        if (uiState.showDiscardDialog) {
            DiscardChangesDialog(
                onKeepEditing = { onEvent(AddTransactionUiEvent.OnDismissDiscardDialog) },
                onDiscard = { onEvent(AddTransactionUiEvent.OnConfirmDiscard) },
            )
        }
    }
}

@Composable
private fun TransactionFormLoadingState() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(MtSpacing.xl),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MtShapes.xLarge,
            color = MtColors.SurfaceCard.copy(alpha = 0.64f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.26f)),
        ) {
            Column(
                modifier = Modifier.padding(MtSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                CircularProgressIndicator(
                    color = MtColors.Primary,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(34.dp),
                )
                Text(
                    text = stringResource(id = R.string.edit_transaction_loading),
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = stringResource(id = R.string.edit_transaction_loading_description),
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.caption,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun TransactionFormErrorState(
    message: String,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(MtSpacing.xl),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = MtShapes.xLarge,
            color = MtColors.SurfaceCard.copy(alpha = 0.64f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.26f)),
        ) {
            Column(
                modifier = Modifier.padding(MtSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                Text(
                    text = stringResource(id = R.string.edit_transaction_load_error),
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.SemiBold),
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = message,
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    MtOutlinedButton(
                        text = stringResource(id = R.string.common_back),
                        onClick = onBackClick,
                    )
                    MtPrimaryButton(
                        text = stringResource(id = R.string.common_retry),
                        onClick = onRetryClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun DiscardChangesDialog(
    onKeepEditing: () -> Unit,
    onDiscard: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onKeepEditing,
        containerColor = MtColors.SurfaceCardAlt,
        titleContentColor = MtColors.TextPrimary,
        textContentColor = MtColors.TextSecondary,
        title = {
            Text(
                text = stringResource(id = R.string.edit_transaction_discard_title),
                style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.SemiBold),
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.edit_transaction_discard_message),
                style = MoneyTrackerTypography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(onClick = onDiscard) {
                Text(
                    text = stringResource(id = R.string.edit_transaction_discard_confirm),
                    color = MtColors.Danger,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onKeepEditing) {
                Text(
                    text = stringResource(id = R.string.edit_transaction_keep_editing),
                    color = MtColors.Primary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        },
    )
}

@Composable
private fun AddTransactionHeader(
    mode: TransactionFormMode,
    onBackClick: () -> Unit,
    onAiClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        IconCircleButton(
            icon = Icons.Rounded.ArrowBackIosNew,
            contentDescription = stringResource(id = R.string.common_back),
            onClick = onBackClick,
        )
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(
                    id = when (mode) {
                        TransactionFormMode.Create -> R.string.add_transaction_title
                        is TransactionFormMode.Edit -> R.string.edit_transaction_title
                        is TransactionFormMode.DraftEdit -> R.string.edit_transaction_title
                    }
                ),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(
                    id = when (mode) {
                        TransactionFormMode.Create -> R.string.add_transaction_subtitle
                        is TransactionFormMode.Edit -> R.string.edit_transaction_subtitle
                        is TransactionFormMode.DraftEdit -> R.string.edit_transaction_subtitle
                    }
                ),
                color = MtColors.TextSecondary.copy(alpha = 0.78f),
                style = MoneyTrackerTypography.caption,
                textAlign = TextAlign.Center,
            )
        }
        Box {
            IconCircleButton(
                icon = Icons.Rounded.QrCodeScanner,
                contentDescription = stringResource(id = R.string.add_transaction_cd_ai),
                onClick = onAiClick,
                accent = MtColors.SecondaryAccent,
                outlined = true,
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(13.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.SecondaryAccent),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(id = R.string.transaction_detail_ai_badge),
                    color = MtColors.White,
                    style = MoneyTrackerTypography.smallCaption,
                )
            }
        }
    }
}

@Composable
private fun IconCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    accent: Color = MtColors.TextPrimary,
    outlined: Boolean = false,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(44.dp),
        shape = MtShapes.large,
        color = if (outlined) MtColors.SecondaryAccent.copy(alpha = 0.08f) else MtColors.SurfaceCardAlt.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, if (outlined) MtColors.SecondaryAccent.copy(alpha = 0.5f) else MtColors.Stroke.copy(alpha = 0.38f)),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = accent, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun TransactionTypeSelector(
    selectedType: TransactionType,
    onTypeSelected: (TransactionType) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.24f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            TypeSegment(
                type = TransactionType.Expense,
                selected = selectedType == TransactionType.Expense,
                onClick = onTypeSelected,
                modifier = Modifier.weight(1f),
            )
            TypeSegment(
                type = TransactionType.Income,
                selected = selectedType == TransactionType.Income,
                onClick = onTypeSelected,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TypeSegment(
    type: TransactionType,
    selected: Boolean,
    onClick: (TransactionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (type == TransactionType.Income) MtColors.Success else MtColors.Danger
    val container by animateColorAsState(
        targetValue = if (selected) accent else Color.Transparent,
        animationSpec = tween(180),
        label = "transactionTypeSegment",
    )
    Surface(
        onClick = { onClick(type) },
        modifier = modifier.height(46.dp),
        shape = MtShapes.large,
        color = container,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = if (type == TransactionType.Income) "↙" else "↗",
                color = if (selected) MtColors.White else MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            )
            Spacer(modifier = Modifier.width(MtSpacing.sm))
            Text(
                text = stringResource(id = if (type == TransactionType.Income) R.string.add_transaction_income else R.string.add_transaction_expense),
                color = if (selected) MtColors.White else MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun TransactionAmountHeroCard(
    uiState: AddTransactionUiState,
    onAmountChanged: (String) -> Unit,
    onCurrencyClick: () -> Unit,
) {
    val accent = if (uiState.type == TransactionType.Income) MtColors.Success else MtColors.Danger
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.TextPrimary.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MtSpacing.xl, vertical = MtSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Text(
                text = stringResource(id = if (uiState.type == TransactionType.Income) R.string.add_transaction_income else R.string.add_transaction_expense).uppercase(),
                color = accent,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .clip(MtShapes.pill)
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.28f), MtShapes.pill)
                    .padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
            )
            AmountInput(
                amount = uiState.amountText,
                type = uiState.type,
                currencyCode = uiState.currencyCode,
                onAmountChanged = onAmountChanged,
            )
            Surface(
                onClick = onCurrencyClick,
                shape = MtShapes.pill,
                color = Color.Transparent,
            ) {
                Text(
                    text = "${uiState.currencyCode} ⌄",
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
                )
            }
            HeroMetaPill(uiState = uiState)
        }
    }
}

@Composable
private fun AmountInput(
    amount: String,
    type: TransactionType,
    currencyCode: String,
    onAmountChanged: (String) -> Unit,
) {
    val prefix = if (type == TransactionType.Income) "+" else "-"
    val symbol = if (currencyCode == "USD") "$" else ""
    BasicTextField(
        value = amount,
        onValueChange = onAmountChanged,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        textStyle = MoneyTrackerTypography.displayMedium.copy(
            color = MtColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        ),
        cursorBrush = SolidColor(MtColors.Primary),
        decorationBox = { innerTextField ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "$prefix$symbol",
                    color = if (type == TransactionType.Income) MtColors.Success else MtColors.Danger,
                    style = MoneyTrackerTypography.heading1.copy(fontWeight = FontWeight.Bold),
                )
                Box(contentAlignment = Alignment.Center) {
                    if (amount.isBlank()) {
                        Text(
                            text = "0",
                            color = MtColors.TextPrimary.copy(alpha = 0.35f),
                            style = MoneyTrackerTypography.displayMedium.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

@Composable
private fun HeroMetaPill(uiState: AddTransactionUiState) {
    Surface(
        shape = MtShapes.pill,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.38f),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Icon(Icons.Rounded.LocalOffer, contentDescription = null, tint = MtColors.Warning, modifier = Modifier.size(18.dp))
            Text(
                text = uiState.selectedCategory?.name ?: stringResource(id = R.string.add_transaction_category),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(text = "•", color = MtColors.TextMuted)
            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = MtColors.Primary, modifier = Modifier.size(18.dp))
            Text(
                text = uiState.selectedWallet?.name ?: stringResource(id = R.string.add_transaction_wallet),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransactionMainInfoCard(
    uiState: AddTransactionUiState,
    onEvent: (AddTransactionUiEvent) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
    ) {
        Column(modifier = Modifier.padding(vertical = MtSpacing.md)) {
            FormInputRow(
                icon = Icons.Rounded.Title,
                label = stringResource(id = R.string.add_transaction_title_merchant),
                value = uiState.title,
                placeholder = stringResource(id = R.string.add_transaction_title_merchant_placeholder),
                onValueChange = { onEvent(AddTransactionUiEvent.OnTitleChanged(it)) },
            )
            FormDivider()
            FormSelectRow(
                icon = Icons.Rounded.AccountBalance,
                label = stringResource(id = R.string.add_transaction_wallet),
                value = uiState.selectedWallet?.name ?: stringResource(id = R.string.add_transaction_select_wallet),
                onClick = { onEvent(AddTransactionUiEvent.OnWalletClick) },
                error = uiState.fieldErrors[AddTransactionField.Wallet]?.let { stringResource(id = it) },
            )
            FormDivider()
            FormSelectRow(
                icon = Icons.Rounded.Category,
                label = stringResource(id = R.string.add_transaction_category),
                value = uiState.selectedCategory?.name ?: stringResource(id = R.string.add_transaction_select_category),
                onClick = { onEvent(AddTransactionUiEvent.OnCategoryClick) },
                error = uiState.fieldErrors[AddTransactionField.Category]?.let { stringResource(id = it) },
            )
            FormDivider()
            FormSelectRow(
                icon = Icons.Rounded.AccessTime,
                label = stringResource(id = R.string.add_transaction_date_time),
                value = "${uiState.selectedDateLabel}, ${uiState.selectedTimeLabel}",
                onClick = { onEvent(AddTransactionUiEvent.OnDateTimeClick) },
            )
            FormDivider()
            FormInputRow(
                icon = Icons.Rounded.Notes,
                label = stringResource(id = R.string.add_transaction_note_optional),
                value = uiState.note,
                placeholder = stringResource(id = R.string.add_transaction_note_placeholder),
                onValueChange = { onEvent(AddTransactionUiEvent.OnNoteChanged(it)) },
                singleLine = false,
            )
            FormDivider()
            FormInputRow(
                icon = Icons.Rounded.LocalOffer,
                label = stringResource(id = R.string.edit_transaction_description_optional),
                value = uiState.description,
                placeholder = stringResource(id = R.string.edit_transaction_description_placeholder),
                onValueChange = { onEvent(AddTransactionUiEvent.OnDescriptionChanged(it)) },
                singleLine = false,
            )
        }
    }
}

@Composable
private fun FormDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 72.dp, end = MtSpacing.md),
        color = MtColors.Stroke.copy(alpha = 0.24f),
    )
}

@Composable
private fun FormInputRow(
    icon: ImageVector,
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    singleLine: Boolean = true,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        CircleIcon(icon = icon, tint = MtColors.TextSecondary)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label.uppercase(), color = MtColors.TextSecondary, style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold))
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = MoneyTrackerTypography.bodyLarge.copy(color = MtColors.TextPrimary, fontWeight = FontWeight.Bold),
                cursorBrush = SolidColor(MtColors.Primary),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (value.isBlank()) {
                            Text(placeholder, color = MtColors.TextMuted, style = MoneyTrackerTypography.bodyLarge)
                        }
                        innerTextField()
                    }
                },
            )
        }
    }
}

@Composable
private fun FormSelectRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    error: String? = null,
) {
    Surface(onClick = onClick, color = Color.Transparent) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            CircleIcon(icon = icon, tint = MtColors.Primary)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(label.uppercase(), color = MtColors.TextSecondary, style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold))
                Text(value, color = MtColors.TextPrimary, style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                error?.let {
                    Text(it, color = MtColors.Danger, style = MoneyTrackerTypography.smallCaption)
                }
            }
            Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = null, tint = MtColors.TextSecondary)
        }
    }
}

@Composable
private fun CircleIcon(icon: ImageVector, tint: Color) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(MtShapes.pill)
            .background(tint.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun TransactionAiDetectedCard(
    categoryName: String,
    onConfirmClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MtColors.SecondaryAccent.copy(alpha = 0.42f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            CircleIcon(icon = Icons.Rounded.AutoAwesome, tint = MtColors.SecondaryAccent)
            Text(
                text = stringResource(id = R.string.add_transaction_ai_detected_message, categoryName),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f),
            )
            Surface(
                onClick = onConfirmClick,
                shape = MtShapes.pill,
                color = MtColors.SecondaryAccent.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, MtColors.SecondaryAccent.copy(alpha = 0.35f)),
            ) {
                Text(
                    text = stringResource(id = R.string.add_transaction_confirm).uppercase(),
                    color = MtColors.SecondaryAccent,
                    style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                )
            }
        }
    }
}

@Composable
private fun TransactionItemsSection(
    uiState: AddTransactionUiState,
    onEvent: (AddTransactionUiEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md), modifier = Modifier.animateContentSizeSafe()) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(id = R.string.add_transaction_items),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f),
            )
            Surface(onClick = { onEvent(AddTransactionUiEvent.OnAddItemClick) }, color = Color.Transparent, shape = MtShapes.pill) {
                Text(
                    text = stringResource(id = R.string.add_transaction_add_item),
                    color = MtColors.Primary,
                    style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(MtSpacing.xs),
                )
            }
        }
        uiState.items.forEach { item ->
            TransactionItemCard(item = item, onEvent = onEvent)
        }
        if (uiState.items.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(id = R.string.add_transaction_items_total),
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = uiState.formattedItemsTotal,
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
        AnimatedVisibility(uiState.showItemsMismatchWarning) {
            MismatchWarningBanner(
                itemsTotal = uiState.formattedItemsTotal,
                amount = uiState.amount?.formatMoney(uiState.currencyCode).orEmpty(),
            )
        }
    }
}

@Composable
private fun TransactionItemCard(
    item: TransactionItemUiModel,
    onEvent: (AddTransactionUiEvent) -> Unit,
) {
    Surface(
        onClick = { onEvent(AddTransactionUiEvent.OnEditItemClick(item.id)) },
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.SurfaceCardAlt.copy(alpha = 0.78f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(item.quantityLabel, color = MtColors.TextSecondary, style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, color = MtColors.TextPrimary, style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                Text(
                    text = stringResource(id = R.string.add_transaction_each_format, item.unitPriceText),
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.caption,
                )
            }
            Text(item.amountLabel, color = MtColors.TextPrimary, style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold))
            Surface(onClick = { onEvent(AddTransactionUiEvent.OnDeleteItemClick(item.id)) }, shape = MtShapes.pill, color = Color.Transparent) {
                Icon(Icons.Rounded.Delete, contentDescription = stringResource(id = R.string.common_delete), tint = MtColors.Danger, modifier = Modifier.padding(6.dp).size(18.dp))
            }
        }
    }
}

@Composable
private fun MismatchWarningBanner(
    itemsTotal: String,
    amount: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.Warning.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MtColors.Warning.copy(alpha = 0.46f)),
    ) {
        Text(
            text = stringResource(id = R.string.add_transaction_items_mismatch, itemsTotal, amount),
            color = MtColors.Warning,
            style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(MtSpacing.lg),
        )
    }
}

@Composable
private fun TransactionAttachmentSection(
    uiState: AddTransactionUiState,
    onEvent: (AddTransactionUiEvent) -> Unit,
) {
    SectionTitle(title = stringResource(id = R.string.add_transaction_attachment))
    val attachment = uiState.attachments.firstOrNull()
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = tween(220)),
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            if (attachment == null) {
                AttachmentEmptyRow(
                    isUploading = uiState.isUploadingAttachment,
                    onUploadClick = { onEvent(AddTransactionUiEvent.OnAddAttachmentClick) },
                )
            } else {
                AttachmentPreviewRow(
                    attachment = attachment,
                    isUploading = uiState.isUploadingAttachment,
                    onChangeClick = { onEvent(AddTransactionUiEvent.OnAddAttachmentClick) },
                    onRemoveClick = { onEvent(AddTransactionUiEvent.OnRemoveImageClick(attachment.url)) },
                )
            }
        }
    }
}

@Composable
private fun AttachmentEmptyRow(
    isUploading: Boolean,
    onUploadClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(MtShapes.large)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MtColors.Primary.copy(alpha = 0.22f),
                            MtColors.AccentBlue.copy(alpha = 0.18f),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (isUploading) {
                CircularProgressIndicator(
                    color = MtColors.Primary,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(26.dp),
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.Image,
                    contentDescription = null,
                    tint = MtColors.AccentBlue,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = stringResource(id = R.string.add_transaction_attachment_empty_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(id = R.string.add_transaction_attachment_empty_subtitle),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.caption,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            MtOutlinedButton(
                text = if (isUploading) {
                    stringResource(id = R.string.add_transaction_attachment_uploading)
                } else {
                    stringResource(id = R.string.add_transaction_attachment_upload_button)
                },
                onClick = onUploadClick,
                enabled = !isUploading,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("TransactionAttachmentUploadButton"),
            )
        }
    }
}

@Composable
private fun AttachmentPreviewRow(
    attachment: TransactionAttachmentUiModel,
    isUploading: Boolean,
    onChangeClick: () -> Unit,
    onRemoveClick: () -> Unit,
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCardAlt),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(attachment.url)
                    .crossfade(true)
                    .build(),
                contentDescription = stringResource(id = R.string.add_transaction_attachment_preview_cd),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("TransactionAttachmentThumbnail"),
            )
            if (isUploading) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MtColors.Background.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = MtColors.Primary,
                        strokeWidth = 2.5.dp,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = stringResource(id = R.string.add_transaction_attachment_attached_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (isUploading) {
                    stringResource(id = R.string.add_transaction_attachment_uploading)
                } else {
                    stringResource(id = R.string.add_transaction_attachment_attached_subtitle)
                },
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.caption,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                MtOutlinedButton(
                    text = stringResource(id = R.string.add_transaction_attachment_change),
                    onClick = onChangeClick,
                    enabled = !isUploading,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("TransactionAttachmentChangeButton"),
                )
                Surface(
                    onClick = onRemoveClick,
                    enabled = !isUploading,
                    shape = MtShapes.pill,
                    color = MtColors.Danger.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.32f)),
                    modifier = Modifier
                        .height(44.dp)
                        .testTag("TransactionAttachmentRemoveButton"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = MtSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = null,
                            tint = MtColors.Danger,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(id = R.string.add_transaction_attachment_remove),
                            color = MtColors.Danger,
                            style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionLocationSection(
    uiState: AddTransactionUiState,
    onEvent: (AddTransactionUiEvent) -> Unit,
) {
    val selectedLocation = uiState.selectedLocation
    SectionTitle(title = stringResource(id = R.string.add_transaction_location))
    Surface(
        onClick = { onEvent(AddTransactionUiEvent.OnLocationClick) },
        modifier = Modifier
            .fillMaxWidth()
            .testTag("TransactionLocationSection"),
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.18f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                CircleIcon(Icons.Rounded.LocationOn, MtColors.AccentBlue)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedLocation?.name ?: stringResource(id = R.string.add_transaction_add_location),
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = selectedLocation?.address ?: stringResource(id = R.string.add_transaction_location_hint),
                        color = MtColors.TextSecondary,
                        style = MoneyTrackerTypography.caption,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (selectedLocation == null) {
                    Icon(
                        Icons.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MtColors.TextSecondary,
                        modifier = Modifier.testTag("TransactionLocationAddButton"),
                    )
                } else {
                    Text(
                        text = stringResource(id = R.string.add_transaction_change_location),
                        color = MtColors.Primary,
                        style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier
                            .clip(MtShapes.pill)
                            .clickable { onEvent(AddTransactionUiEvent.OnLocationClick) }
                            .testTag("TransactionLocationChangeButton")
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                    )
                }
            }
            AnimatedVisibility(
                visible = selectedLocation != null,
                enter = fadeIn(tween(180)) + expandVertically(tween(220)),
                exit = fadeOut(tween(140)) + shrinkVertically(tween(180)),
            ) {
                Text(
                    text = stringResource(id = R.string.add_transaction_remove_location),
                    color = MtColors.Danger.copy(alpha = 0.82f),
                    style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                    modifier = Modifier
                        .clip(MtShapes.pill)
                        .clickable { onEvent(AddTransactionUiEvent.OnLocationCleared) }
                        .testTag("TransactionLocationRemoveButton")
                        .padding(vertical = 4.dp),
                )
            }
            val mapLocation = selectedLocation?.toLocationMapPreview()
            if (mapLocation?.hasValidCoordinates() == true) {
                LocationMapPreview(
                    location = mapLocation,
                    height = 148.dp,
                    mapPreviewTestTag = "TransactionFormMapPreview",
                    markerTestTag = "TransactionFormMapMarker",
                )
            }
        }
    }
}

private fun TransactionLocationUiModel.toLocationMapPreview(): LocationMapPreviewUiModel {
    return LocationMapPreviewUiModel(
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
    )
}

@Composable
private fun TransactionAdvancedOptionsCard(
    uiState: AddTransactionUiState,
    onEvent: (AddTransactionUiEvent) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.52f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.18f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
                Text(
                    text = stringResource(id = R.string.add_transaction_exclude_from_reports),
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = stringResource(id = R.string.add_transaction_exclude_description),
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.caption,
                )
            }
            Switch(
                checked = uiState.isExcludedFromReport,
                onCheckedChange = { onEvent(AddTransactionUiEvent.OnExcludeFromReportChanged(it)) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MtColors.White,
                    checkedTrackColor = MtColors.Primary,
                    uncheckedThumbColor = MtColors.White,
                    uncheckedTrackColor = MtColors.SurfaceCardAlt,
                ),
            )
        }
    }
}

@Composable
private fun TransactionBottomActions(
    uiState: AddTransactionUiState,
    onEvent: (AddTransactionUiEvent) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.lg),
    ) {
        MtOutlinedButton(
            text = stringResource(id = R.string.common_cancel),
            onClick = { onEvent(AddTransactionUiEvent.OnCancelClick) },
            modifier = Modifier.weight(0.86f),
        )
        PressScaleBox(modifier = Modifier.weight(1.4f)) {
            MtPrimaryButton(
                text = stringResource(
                    id = when (uiState.mode) {
                        TransactionFormMode.Create -> R.string.add_transaction_save
                        is TransactionFormMode.Edit -> R.string.edit_transaction_save_changes
                        is TransactionFormMode.DraftEdit -> R.string.edit_transaction_save_changes
                    }
                ),
                onClick = { onEvent(AddTransactionUiEvent.OnSaveClick) },
                enabled = uiState.isSaveEnabled,
                isLoading = uiState.isSaving,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        color = MtColors.TextPrimary,
        style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(start = MtSpacing.xs, bottom = MtSpacing.md),
    )
}

@Composable
private fun InlineErrorCard(message: String, onDismiss: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.large,
        color = MtColors.Danger.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.38f)),
        onClick = onDismiss,
    ) {
        Text(
            text = message,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.caption,
            modifier = Modifier.padding(MtSpacing.md),
        )
    }
}

@Composable
private fun PressScaleBox(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(120),
        label = "pressScale",
    )
    Box(modifier = modifier.scale(scale)) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WalletPickerSheet(
    wallets: List<TransactionWalletOptionUiModel>,
    selectedWalletId: String?,
    onWalletSelected: (TransactionWalletOptionUiModel) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MtColors.SurfaceCardAlt,
        contentColor = MtColors.TextPrimary,
    ) {
        PickerSheetContent(title = stringResource(id = R.string.add_transaction_select_wallet)) {
            if (wallets.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.add_transaction_no_wallets),
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.bodyMedium,
                    modifier = Modifier.padding(MtSpacing.lg),
                )
            }
            wallets.forEach { wallet ->
                PickerRow(
                    icon = Icons.Rounded.AccountBalance,
                    title = wallet.name,
                    subtitle = wallet.typeLabel,
                    selected = wallet.id == selectedWalletId,
                    onClick = { onWalletSelected(wallet) },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategoryPickerSheet(
    categories: List<TransactionCategoryOptionUiModel>,
    selectedCategory: TransactionCategoryOptionUiModel?,
    onCategorySelected: (TransactionCategoryOptionUiModel) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MtColors.SurfaceCardAlt,
        contentColor = MtColors.TextPrimary,
    ) {
        PickerSheetContent(title = stringResource(id = R.string.add_transaction_select_category)) {
            categories.forEach { category ->
                Surface(
                    onClick = { onCategorySelected(category) },
                    color = Color.Transparent,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                    ) {
                        CategoryIconView(
                            iconKey = category.iconKey,
                            size = 44.dp,
                            backgroundColor = MtColors.Primary.copy(alpha = 0.12f),
                            accentColor = MtColors.Primary,
                        )
                        Text(
                            text = category.name,
                            color = MtColors.TextPrimary,
                            style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            modifier = Modifier.weight(1f),
                        )
                        if (category == selectedCategory) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = MtColors.Primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerSheetContent(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = MtSpacing.lg),
    ) {
        Text(
            text = title,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
        )
        content()
    }
}

@Composable
private fun PickerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Surface(onClick = onClick, color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            CircleIcon(icon = icon, tint = if (selected) MtColors.Primary else MtColors.TextSecondary)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = MtColors.TextPrimary, style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold))
                Text(subtitle, color = MtColors.TextSecondary, style = MoneyTrackerTypography.caption)
            }
            if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = MtColors.Primary)
            }
        }
    }
}

private fun Modifier.animateContentSizeSafe(): Modifier = animateContentSize(animationSpec = tween(180))

private fun TransactionItemEditorUiState.toItemFormState(uiState: AddTransactionUiState): TransactionItemFormState {
    val editingItem = editingItemId?.let { id -> uiState.items.firstOrNull { it.id == id } }
    val fallbackCategory = uiState.selectedCategory
    return TransactionItemFormState(
        name = editingItem?.name ?: name,
        quantity = editingItem?.quantity?.toString() ?: quantity,
        unitPrice = editingItem?.unitPriceText ?: unitPrice,
        amount = editingItem?.amount?.stripTrailingZeros()?.toPlainString().orEmpty(),
        currencyCode = editingItem?.currencyCode ?: uiState.currencyCode,
        categoryId = editingItem?.categoryId ?: fallbackCategory?.id,
        categoryName = editingItem?.categoryName ?: fallbackCategory?.name,
        categoryIconKey = editingItem?.categoryIconKey ?: fallbackCategory?.iconKey,
        note = editingItem?.note,
        isExcludedFromReport = editingItem?.isExcludedFromReport ?: uiState.isExcludedFromReport,
        isAutoGenerated = editingItem?.isAutoGenerated == true,
        isAiDetection = editingItem?.isAiDetection == true,
    )
}

private fun TransactionCategoryOptionUiModel.toItemCategoryUiModel(): TransactionItemCategoryUiModel {
    return TransactionItemCategoryUiModel(
        id = id,
        name = name,
        iconKey = iconKey,
        type = type,
    )
}

private fun TransactionCategoryOptionUiModel.toCategoryPickerUiModel(): CategoryPickerUiModel {
    return CategoryPickerUiModel(
        id = pickerId,
        name = name,
        type = type.toCategoryPickerType(),
        iconKey = iconKey,
        parentId = null,
    )
}

private fun CategoryPickerUiModel.toTransactionCategoryOption(
    categories: List<TransactionCategoryOptionUiModel>,
): TransactionCategoryOptionUiModel {
    return categories.firstOrNull { it.pickerId == id }
        ?: TransactionCategoryOptionUiModel(
            id = id.takeUnless { it.startsWith("local-") },
            name = name,
            iconKey = iconKey.orEmpty(),
            type = type.toTransactionType(),
    )
}

private fun AddTransactionUiState.toDateTimePickerResult(): DateTimePickerResult {
    val calendar = selectedDateIso.toCalendarOrNow()
    return DateTimePickerResult(
        date = TimePeriodDate(
            year = calendar.get(Calendar.YEAR),
            month = calendar.get(Calendar.MONTH) + 1,
            day = calendar.get(Calendar.DAY_OF_MONTH),
        ),
        hour = calendar.get(Calendar.HOUR_OF_DAY),
        minute = calendar.get(Calendar.MINUTE),
    )
}

private fun String.toCalendarOrNow(): Calendar {
    val parsed = trim()
        .takeIf { it.isNotBlank() }
        ?.let { value ->
            DateTimeParsePatterns.firstNotNullOfOrNull { pattern ->
                runCatching {
                    SimpleDateFormat(pattern, Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }.parse(value)
                }.getOrNull()
            }
        }
    return Calendar.getInstance().apply {
        parsed?.let { time = it }
    }
}

private val TransactionCategoryOptionUiModel.pickerId: String
    get() = id ?: "local-${type.key}-$iconKey-$name"

private fun TransactionType.toCategoryPickerType(): CategoryPickerType {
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

private val AddTransactionBackground = Brush.verticalGradient(
    colors = listOf(
        MtColors.Primary.copy(alpha = 0.68f),
        MtColors.Background,
        MtColors.AccentBlue.copy(alpha = 0.28f),
    )
)

private val DateTimeParsePatterns = listOf(
    "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
    "yyyy-MM-dd'T'HH:mm:ss'Z'",
    "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
    "yyyy-MM-dd'T'HH:mm:ssXXX",
    "yyyy-MM-dd",
)
