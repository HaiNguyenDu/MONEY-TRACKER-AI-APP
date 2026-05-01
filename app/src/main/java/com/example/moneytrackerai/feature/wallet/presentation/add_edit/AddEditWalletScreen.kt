package com.example.moneytrackerai.feature.wallet.presentation.add_edit

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.wallet.domain.model.WalletCurrency
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.presentation.add.WalletThemeColor
import com.example.moneytrackerai.feature.wallet.presentation.component.contentDescriptionRes
import com.example.moneytrackerai.feature.wallet.presentation.component.defaultIcon
import com.example.moneytrackerai.feature.wallet.presentation.component.drawableRes
import com.example.moneytrackerai.feature.wallet.presentation.component.labelRes
import com.example.moneytrackerai.feature.wallet.presentation.component.toAccentColor
import com.example.moneytrackerai.shared.component.InlineErrorBanner
import com.example.moneytrackerai.shared.component.SquareIconButton
import com.example.moneytrackerai.shared.component.localizedMessage
import com.example.moneytrackerai.shared.component.localizedString
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AddEditWalletScreen(
    uiState: AddEditWalletUiState,
    onEvent: (AddEditWalletUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WalletFormBackground),
    ) {
        WalletFormGlow()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = MtSpacing.lg,
                end = MtSpacing.lg,
                top = MtSpacing.xl,
                bottom = 40.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xl),
        ) {
            item {
                WalletFormHeader(
                    mode = uiState.mode,
                    isBackVisible = !uiState.isFirstWalletSetup,
                    onBackClick = { onEvent(AddEditWalletUiEvent.OnBackClick) },
                )
            }

            item {
                AnimatedContent(
                    targetState = uiState.isLoading,
                    transitionSpec = {
                        fadeIn(tween(220)) + slideInVertically { it / 12 } togetherWith
                            fadeOut(tween(160)) + slideOutVertically { -it / 16 }
                    },
                    label = "walletFormLoading",
                ) { loading ->
                    if (loading) {
                        WalletFormLoadingState()
                    } else {
                        WalletFormContent(uiState = uiState, onEvent = onEvent)
                    }
                }
            }
        }

        WalletDeleteConfirmSheet(
            visible = uiState.showDeleteConfirmDialog,
            isDeleting = uiState.isDeleting,
            onDismissRequest = { onEvent(AddEditWalletUiEvent.OnDismissDeleteDialog) },
            onConfirmClick = { onEvent(AddEditWalletUiEvent.OnConfirmDeleteClick) },
        )
    }
}

@Composable
private fun WalletFormContent(
    uiState: AddEditWalletUiState,
    onEvent: (AddEditWalletUiEvent) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xl)) {
        Text(
            text = stringResource(id = R.string.wallet_form_live_preview).uppercase(),
            color = MtColors.TextPrimary.copy(alpha = 0.84f),
            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
        )

        WalletLivePreviewCard(uiState = uiState)

        WalletFormCard(uiState = uiState, onEvent = onEvent)

        WalletTypeGrid(
            selectedType = uiState.type,
            onTypeSelected = { onEvent(AddEditWalletUiEvent.OnWalletTypeSelected(it)) },
        )

        WalletThemeColorSelector(
            selectedColorKey = uiState.selectedColorKey,
            onColorSelected = { onEvent(AddEditWalletUiEvent.OnColorSelected(it)) },
        )

        WalletIconPicker(
            selectedIcon = uiState.selectedIcon,
            selectedColorKey = uiState.selectedColorKey,
            onIconSelected = { onEvent(AddEditWalletUiEvent.OnIconSelected(it)) },
        )

        WalletSettingsCard(
            isDefault = uiState.isDefault,
            isDefaultEnabled = !uiState.isFirstWalletSetup,
            isExcluded = uiState.isExcluded,
            onDefaultChanged = { onEvent(AddEditWalletUiEvent.OnDefaultChanged(it)) },
            onExcludedChanged = { onEvent(AddEditWalletUiEvent.OnExcludedChanged(it)) },
        )

        WalletTipCard()

        AnimatedVisibility(
            visible = uiState.inlineMessage != null || uiState.generalError != null,
            enter = fadeIn() + slideInVertically { -it / 4 },
            exit = fadeOut() + slideOutVertically { -it / 4 },
        ) {
            InlineErrorBanner(
                message = uiState.inlineMessage?.localizedString()
                    ?: uiState.generalError?.localizedMessage(),
            )
        }

        WalletFormBottomActions(
            mode = uiState.mode,
            isSaveEnabled = uiState.isSaveEnabled,
            isSaving = uiState.isSaving,
            onCancelClick = { onEvent(AddEditWalletUiEvent.OnCancelClick) },
            onSaveClick = { onEvent(AddEditWalletUiEvent.OnSaveClick) },
            onDeleteClick = { onEvent(AddEditWalletUiEvent.OnDeleteClick) },
        )
    }
}

@Composable
private fun WalletFormHeader(
    mode: WalletFormMode,
    isBackVisible: Boolean,
    onBackClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        if (isBackVisible) {
            SquareIconButton(
                onClick = onBackClick,
                contentDescription = stringResource(id = R.string.common_back),
                emphasized = true,
            )
        } else {
            Spacer(modifier = Modifier.size(48.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(
                    id = if (mode == WalletFormMode.Edit) {
                        R.string.wallet_edit_title
                    } else {
                        R.string.wallet_add_title
                    }
                ),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResource(
                    id = if (mode == WalletFormMode.Edit) {
                        R.string.wallet_edit_subtitle
                    } else {
                        R.string.wallet_add_new_subtitle
                    }
                ),
                color = MtColors.TextSecondary.copy(alpha = 0.64f),
                style = MoneyTrackerTypography.bodyMedium,
            )
        }

        DecorativeIconButton(icon = Icons.Rounded.AutoAwesome)
    }
}

@Composable
private fun DecorativeIconButton(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(MtShapes.large)
            .background(MtColors.Primary.copy(alpha = 0.12f))
            .border(1.dp, MtColors.Primary.copy(alpha = 0.36f), MtShapes.large),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MtColors.Primary,
            modifier = Modifier.size(24.dp),
        )
    }
}

@Composable
private fun WalletLivePreviewCard(uiState: AddEditWalletUiState) {
    val accentColor by animateColorAsState(
        targetValue = WalletThemeColor.fromKey(uiState.selectedColorKey).toAccentColor(),
        animationSpec = tween(220),
        label = "walletPreviewAccent",
    )
    val balanceText = remember(uiState.balance, uiState.currency) {
        formatWalletAmount(
            amount = uiState.parsedBalance?.takeIf { it >= BigDecimal.ZERO } ?: BigDecimal.ZERO,
            currencyCode = uiState.currency.code,
        )
    }
    val displayName = uiState.name.ifBlank { stringResource(id = R.string.wallet_preview_name_placeholder) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 220.dp)
            .clip(MtShapes.xLarge)
            .background(
                Brush.linearGradient(
                    listOf(
                        accentColor.copy(alpha = 0.5f),
                        MtColors.TextPrimary.copy(alpha = 0.12f),
                        MtColors.SurfaceCard.copy(alpha = 0.34f),
                    )
                )
            )
            .border(1.dp, MtColors.TextPrimary.copy(alpha = 0.14f), MtShapes.xLarge)
            .animateContentSize()
            .padding(MtSpacing.lg),
    ) {
        Icon(
            painter = painterResource(id = uiState.selectedIcon.drawableRes()),
            contentDescription = null,
            tint = MtColors.TextPrimary.copy(alpha = 0.08f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(138.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                ) {
                    Text(
                        text = displayName,
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                        PreviewPill(text = stringResource(id = uiState.type.labelRes()).uppercase())
                        if (uiState.isDefault) {
                            PreviewPill(
                                text = stringResource(id = R.string.wallet_detail_default).uppercase(),
                                accent = MtColors.Warning,
                            )
                        }
                        if (uiState.isExcluded) {
                            PreviewPill(
                                text = stringResource(id = R.string.wallet_detail_excluded).uppercase(),
                                accent = MtColors.Danger,
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(MtShapes.large)
                        .background(MtColors.TextPrimary.copy(alpha = 0.12f))
                        .border(1.dp, MtColors.TextPrimary.copy(alpha = 0.28f), MtShapes.large),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = uiState.selectedIcon.drawableRes()),
                        contentDescription = null,
                        tint = MtColors.TextPrimary,
                        modifier = Modifier.size(28.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(MtSpacing.lg))

            Text(
                text = stringResource(id = R.string.wallet_current_balance),
                color = MtColors.TextPrimary.copy(alpha = 0.66f),
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                Crossfade(
                    targetState = balanceText,
                    animationSpec = tween(180),
                    label = "walletPreviewBalance",
                    modifier = Modifier.weight(1f),
                ) { text ->
                    Text(
                        text = text,
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.displayLarge.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                uiState.description.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(MtShapes.pill)
                            .background(MtColors.TextPrimary.copy(alpha = 0.14f))
                            .padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
                    )
                }
            }
        }
    }
}

@Composable
private fun PreviewPill(
    text: String,
    accent: Color = MtColors.TextPrimary,
) {
    Text(
        text = text,
        color = accent,
        style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier
            .clip(MtShapes.pill)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.34f))
            .border(1.dp, accent.copy(alpha = 0.42f), MtShapes.pill)
            .padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
    )
}

@Composable
private fun WalletFormCard(
    uiState: AddEditWalletUiState,
    onEvent: (AddEditWalletUiEvent) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.56f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.32f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        ) {
            WalletTextInput(
                value = uiState.name,
                onValueChange = { onEvent(AddEditWalletUiEvent.OnNameChanged(it)) },
                label = stringResource(id = R.string.wallet_name_label),
                placeholder = stringResource(id = R.string.wallet_name_placeholder),
                errorText = uiState.nameError?.localizedString(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
            )

            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                WalletTextInput(
                    value = uiState.balance,
                    onValueChange = { onEvent(AddEditWalletUiEvent.OnBalanceChanged(it)) },
                    label = stringResource(id = R.string.wallet_balance_label).uppercase(),
                    placeholder = stringResource(id = R.string.wallet_initial_balance_placeholder),
                    errorText = uiState.balanceError?.localizedString(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.weight(1.55f),
                )
                CurrencyDropdown(
                    selectedCurrency = uiState.currency,
                    onCurrencySelected = { onEvent(AddEditWalletUiEvent.OnCurrencyChanged(it)) },
                    modifier = Modifier.weight(0.85f),
                )
            }

            WalletTextInput(
                value = uiState.description,
                onValueChange = { onEvent(AddEditWalletUiEvent.OnDescriptionChanged(it)) },
                label = stringResource(id = R.string.wallet_description_label),
                trailingLabel = stringResource(id = R.string.wallet_optional_label).uppercase(),
                placeholder = stringResource(id = R.string.wallet_description_placeholder),
                singleLine = false,
                minHeight = 68.dp,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Done,
                ),
            )
        }
    }
}

@Composable
private fun WalletTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    trailingLabel: String? = null,
    errorText: String? = null,
    singleLine: Boolean = true,
    minHeight: Dp = 62.dp,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = if (errorText == null) MtColors.TextSecondary else MtColors.Danger,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.weight(1f),
            )
            trailingLabel?.let {
                Text(
                    text = it,
                    color = MtColors.TextMuted,
                    style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            textStyle = MoneyTrackerTypography.bodyLarge.copy(
                color = MtColors.TextPrimary,
                fontWeight = FontWeight.Bold,
            ),
            keyboardOptions = keyboardOptions,
            cursorBrush = SolidColor(MtColors.Primary),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCardAlt.copy(alpha = 0.94f))
                .border(
                    1.dp,
                    if (errorText == null) MtColors.Stroke.copy(alpha = 0.5f) else MtColors.Danger,
                    MtShapes.large,
                )
                .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (value.isBlank()) {
                        Text(
                            text = placeholder,
                            color = MtColors.TextMuted,
                            style = MoneyTrackerTypography.bodyMedium,
                        )
                    }
                    innerTextField()
                }
            },
        )
        if (errorText != null) {
            Text(
                text = errorText,
                color = MtColors.Danger,
                style = MoneyTrackerTypography.smallCaption,
            )
        }
    }
}

@Composable
private fun CurrencyDropdown(
    selectedCurrency: WalletCurrency,
    onCurrencySelected: (WalletCurrency) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Text(
            text = stringResource(id = R.string.wallet_currency_label).uppercase(),
            color = MtColors.TextSecondary,
            style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
        )
        Box {
            Surface(
                onClick = { expanded = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 62.dp),
                shape = MtShapes.large,
                color = MtColors.SurfaceCardAlt.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.5f)),
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = MtSpacing.lg),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Text(
                        text = selectedCurrency.code,
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                WalletCurrency.entries.forEach { currency ->
                    DropdownMenuItem(
                        text = { Text(text = currency.code) },
                        onClick = {
                            expanded = false
                            onCurrencySelected(currency)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletTypeGrid(
    selectedType: WalletType,
    onTypeSelected: (WalletType) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
        SectionTitle(text = stringResource(id = R.string.wallet_type_label))
        WalletType.entries.chunked(3).forEach { rowItems ->
            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                rowItems.forEach { type ->
                    WalletTypeCard(
                        type = type,
                        selected = type == selectedType,
                        onClick = { onTypeSelected(type) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - rowItems.size) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun WalletTypeCard(
    type: WalletType,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.34f) else MtColors.SurfaceCard.copy(alpha = 0.5f),
        animationSpec = tween(180),
        label = "walletTypeCardColor",
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.9f) else MtColors.Stroke.copy(alpha = 0.42f),
        animationSpec = tween(180),
        label = "walletTypeCardBorder",
    )
    PressableSurface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 72.dp),
        shapeColor = containerColor,
        borderColor = borderColor,
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Icon(
                painter = painterResource(id = type.defaultIcon().drawableRes()),
                contentDescription = stringResource(id = type.labelRes()),
                tint = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = stringResource(id = type.labelRes()),
                color = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun WalletThemeColorSelector(
    selectedColorKey: String,
    onColorSelected: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
        SectionTitle(text = stringResource(id = R.string.wallet_color_label))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            WalletThemeColor.entries
                .filterNot { it.key == "amber" }
                .forEach { color ->
                    val selected = color.key == selectedColorKey
                    val scale by animateFloatAsState(
                        targetValue = if (selected) 1.12f else 1f,
                        animationSpec = tween(160),
                        label = "walletFormColorScale",
                    )
                    Surface(
                        onClick = { onColorSelected(color.key) },
                        modifier = Modifier
                            .size(64.dp)
                            .scale(scale),
                        shape = MtShapes.pill,
                        color = color.toAccentColor(),
                        border = BorderStroke(
                            2.dp,
                            if (selected) MtColors.TextPrimary.copy(alpha = 0.8f) else MtColors.TextPrimary.copy(alpha = 0.14f),
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (selected) {
                                Text(
                                    text = "✓",
                                    color = MtColors.TextPrimary,
                                    style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
        }
    }
}

@Composable
private fun WalletIconPicker(
    selectedIcon: WalletIcon,
    selectedColorKey: String,
    onIconSelected: (WalletIcon) -> Unit,
) {
    val accentColor = WalletThemeColor.fromKey(selectedColorKey).toAccentColor()
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
        SectionTitle(text = stringResource(id = R.string.wallet_icon_label))
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            WalletIcon.entries.forEach { icon ->
                val selected = icon == selectedIcon
                val containerColor by animateColorAsState(
                    targetValue = if (selected) accentColor else MtColors.SurfaceCard.copy(alpha = 0.58f),
                    animationSpec = tween(180),
                    label = "walletFormIconColor",
                )
                PressableSurface(
                    onClick = { onIconSelected(icon) },
                    modifier = Modifier.size(66.dp),
                    shapeColor = containerColor,
                    borderColor = if (selected) accentColor else MtColors.Stroke.copy(alpha = 0.3f),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(id = icon.drawableRes()),
                            contentDescription = stringResource(id = icon.contentDescriptionRes()),
                            tint = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WalletSettingsCard(
    isDefault: Boolean,
    isDefaultEnabled: Boolean,
    isExcluded: Boolean,
    onDefaultChanged: (Boolean) -> Unit,
    onExcludedChanged: (Boolean) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.28f)),
    ) {
        Column(modifier = Modifier.padding(MtSpacing.lg)) {
            WalletSwitchRow(
                title = stringResource(id = R.string.wallet_default_title),
                description = stringResource(id = R.string.wallet_default_description),
                checked = isDefault,
                enabled = isDefaultEnabled,
                onCheckedChange = onDefaultChanged,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MtColors.Stroke.copy(alpha = 0.22f)),
            )
            WalletSwitchRow(
                title = stringResource(id = R.string.wallet_exclude_report_title),
                description = stringResource(id = R.string.wallet_exclude_report_description),
                checked = isExcluded,
                enabled = true,
                onCheckedChange = onExcludedChanged,
            )
        }
    }
}

@Composable
private fun WalletSwitchRow(
    title: String,
    description: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MtSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
            Text(
                text = title,
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = description,
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.caption,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MtColors.TextPrimary,
                checkedTrackColor = MtColors.Primary,
                uncheckedThumbColor = MtColors.TextPrimary,
                uncheckedTrackColor = MtColors.SurfaceCardAlt,
                disabledCheckedThumbColor = MtColors.TextPrimary.copy(alpha = 0.78f),
                disabledCheckedTrackColor = MtColors.Primary.copy(alpha = 0.42f),
            ),
        )
    }
}

@Composable
private fun WalletTipCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.TextPrimary.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, MtColors.SecondaryAccent.copy(alpha = 0.46f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.xl),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.lg),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.SecondaryAccent.copy(alpha = 0.18f))
                    .border(1.dp, MtColors.SecondaryAccent.copy(alpha = 0.5f), MtShapes.pill),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "!",
                    color = MtColors.SecondaryAccent,
                    style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.Bold),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                Text(
                    text = stringResource(id = R.string.wallet_tip_title),
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = stringResource(id = R.string.wallet_tip_body),
                    color = MtColors.TextPrimary.copy(alpha = 0.74f),
                    style = MoneyTrackerTypography.caption,
                )
                Text(
                    text = stringResource(id = R.string.wallet_tip_learn_more).uppercase(),
                    color = MtColors.SecondaryAccent,
                    style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                )
            }
        }
    }
}

@Composable
private fun WalletFormBottomActions(
    mode: WalletFormMode,
    isSaveEnabled: Boolean,
    isSaving: Boolean,
    onCancelClick: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
            MtOutlinedButton(
                text = stringResource(id = R.string.common_cancel),
                onClick = onCancelClick,
                modifier = Modifier.weight(0.9f),
                enabled = !isSaving,
            )
            MtPrimaryButton(
                text = stringResource(
                    id = if (mode == WalletFormMode.Edit) {
                        R.string.wallet_save_changes
                    } else {
                        R.string.wallet_create_button
                    }
                ),
                onClick = onSaveClick,
                modifier = Modifier.weight(1.4f),
                enabled = isSaveEnabled,
                isLoading = isSaving,
            )
        }
        if (mode == WalletFormMode.Edit) {
            PressableTextAction(
                text = stringResource(id = R.string.wallet_detail_delete_wallet),
                icon = Icons.Rounded.Delete,
                onClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun PressableTextAction(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(120),
        label = "walletDangerActionScale",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.scale(scale),
        color = Color.Transparent,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MtColors.Danger,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = text,
                color = MtColors.Danger,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun PressableSurface(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shapeColor: Color,
    borderColor: Color,
    content: @Composable () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(120),
        label = "walletFormSurfaceScale",
    )
    Surface(
        onClick = onClick,
        modifier = modifier.scale(scale),
        shape = MtShapes.large,
        color = shapeColor,
        border = BorderStroke(1.dp, borderColor),
        interactionSource = interactionSource,
        content = content,
    )
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = MtColors.TextPrimary,
        style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun WalletFormLoadingState() {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xl)) {
        LoadingBlock(height = 220.dp)
        LoadingBlock(height = 280.dp)
        LoadingBlock(height = 120.dp)
        LoadingBlock(height = 170.dp)
    }
}

@Composable
private fun LoadingBlock(height: Dp) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
    ) {}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WalletDeleteConfirmSheet(
    visible: Boolean,
    isDeleting: Boolean,
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit,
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
                .padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Text(
                text = stringResource(id = R.string.wallet_detail_delete_confirm_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResource(id = R.string.wallet_detail_delete_confirm_message),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                MtOutlinedButton(
                    text = stringResource(id = R.string.common_cancel),
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f),
                    enabled = !isDeleting,
                )
                MtPrimaryButton(
                    text = stringResource(id = R.string.wallet_detail_delete_wallet),
                    onClick = onConfirmClick,
                    modifier = Modifier.weight(1f),
                    enabled = !isDeleting,
                    isLoading = isDeleting,
                )
            }
        }
    }
}

@Composable
private fun WalletFormGlow() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        drawCircle(
            color = MtColors.Primary.copy(alpha = 0.22f),
            radius = size.minDimension * 0.58f,
            center = Offset(size.width * 0.86f, size.height * 0.02f),
        )
        drawCircle(
            color = MtColors.AccentBlue.copy(alpha = 0.14f),
            radius = size.minDimension * 0.5f,
            center = Offset(size.width * 0.34f, size.height * 0.96f),
        )
    }
}

private val WalletFormBackground = Brush.verticalGradient(
    listOf(
        MtColors.Primary.copy(alpha = 0.72f),
        MtColors.Background,
        MtColors.AccentBlue.copy(alpha = 0.28f),
    )
)

private fun formatWalletAmount(amount: BigDecimal, currencyCode: String): String {
    val normalizedCode = currencyCode.uppercase(Locale.US)
    val isVND = normalizedCode == "VND"
    val fractionDigits = if (isVND) 0 else 2
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = fractionDigits
        maximumFractionDigits = fractionDigits
    }
    val scaled = amount.setScale(fractionDigits, RoundingMode.HALF_UP)
    return when (normalizedCode) {
        "USD" -> "$${formatter.format(scaled)}"
        "VND" -> "${formatter.format(scaled)} VND"
        else -> "${formatter.format(scaled)} $normalizedCode"
    }
}
