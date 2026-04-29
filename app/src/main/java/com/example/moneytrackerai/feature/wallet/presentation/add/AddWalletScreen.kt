package com.example.moneytrackerai.feature.wallet.presentation.add

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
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
import com.example.moneytrackerai.core.designsystem.component.MtCard
import com.example.moneytrackerai.core.designsystem.component.MtGhostButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.core.designsystem.component.MtTextField
import com.example.moneytrackerai.feature.wallet.domain.model.WalletCurrency
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletColorSelector
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletIconSelector
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletPreviewCard
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletTypeSelector
import com.example.moneytrackerai.shared.component.BackgroundType
import com.example.moneytrackerai.shared.component.InlineErrorBanner
import com.example.moneytrackerai.shared.component.ScreenBackground
import com.example.moneytrackerai.shared.component.localizedMessage
import com.example.moneytrackerai.shared.component.localizedString
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

@Composable
fun AddWalletScreen(
    uiState: AddWalletUiState,
    onEvent: (AddWalletUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val previewBalance = remember(uiState.initialBalance, uiState.selectedCurrency) {
        formatWalletAmount(
            amount = uiState.parsedBalance?.takeIf { it >= BigDecimal.ZERO } ?: BigDecimal.ZERO,
            currencyCode = uiState.selectedCurrency.code,
        )
    }
    ScreenBackground(
        modifier = modifier
        .fillMaxSize(),
        backgroundType = BackgroundType.DEFAULT_WHITE,

    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
//                .background(
//                    Brush.verticalGradient(
//                        colors = listOf(
//                            MtColors.Primary.copy(alpha = 0.36f),
//                            MtColors.Background,
//                            MtColors.SurfaceCard.copy(alpha = 0.78f),
//                        )
//                    )
//                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mascot_sitdown),
                contentDescription = stringResource(id = R.string.cd_wallet_setup_mascot),
                contentScale = ContentScale.Fit,
                alpha = 0.08f,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 42.dp)
                    .size(180.dp),
            )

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
                    AddWalletHeader(
                        isFirstWalletSetup = uiState.isFirstWalletSetup,
                        onBackClick = { onEvent(AddWalletUiEvent.OnBackClick) },
                    )
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                        Text(
                            text = stringResource(id = R.string.wallet_live_preview),
                            color = MtColors.TextSecondary,
                            style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                        )
                        WalletPreviewCard(
                            walletName = uiState.name,
                            walletType = uiState.selectedType,
                            balanceText = previewBalance,
                            icon = uiState.selectedIcon,
                            colorKey = uiState.selectedColorKey,
                        )
                    }
                }

                item {
                    WalletFormCard(
                        uiState = uiState,
                        onEvent = onEvent,
                    )
                }
            }
        }
    }
}

@Composable
private fun AddWalletHeader(
    isFirstWalletSetup: Boolean,
    onBackClick: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = !isFirstWalletSetup,
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier
                    .size(56.dp)
                    .clip(MtShapes.large)
                    .background(MtColors.SurfaceCardAlt.copy(alpha = 0.92f))
                    .border(1.dp, MtColors.Stroke.copy(alpha = 0.65f), MtShapes.large),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_wallet_arrow_back),
                    contentDescription = stringResource(id = R.string.common_back),
                    tint = MtColors.TextPrimary,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.padding(horizontal = 68.dp),
        ) {
            Text(
                text = stringResource(id = R.string.wallet_add_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResource(
                    id = if (isFirstWalletSetup) {
                        R.string.wallet_add_first_subtitle
                    } else {
                        R.string.wallet_add_subtitle
                    }
                ),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodySmall,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun WalletFormCard(
    uiState: AddWalletUiState,
    onEvent: (AddWalletUiEvent) -> Unit,
) {
    MtCard(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize(),
        containerColor = MtColors.SurfaceCard.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.72f)),
        contentPadding = PaddingValues(MtSpacing.lg),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
            modifier = Modifier.fillMaxWidth(),
        ) {
            MtTextField(
                value = uiState.name,
                onValueChange = { onEvent(AddWalletUiEvent.OnNameChanged(it)) },
                label = stringResource(id = R.string.wallet_name_label),
                placeholder = stringResource(id = R.string.wallet_name_placeholder),
                supportingText = uiState.nameError?.localizedString(),
                isError = uiState.nameError != null,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next,
                ),
            )

            FormSection(title = stringResource(id = R.string.wallet_type_label)) {
                WalletTypeSelector(
                    selectedType = uiState.selectedType,
                    onTypeSelected = { onEvent(AddWalletUiEvent.OnTypeSelected(it)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                modifier = Modifier.fillMaxWidth(),
            ) {
                FormSection(
                    title = stringResource(id = R.string.wallet_currency_label),
                    modifier = Modifier.weight(0.9f),
                ) {
                    CurrencySelector(
                        selectedCurrency = uiState.selectedCurrency,
                        onCurrencySelected = { onEvent(AddWalletUiEvent.OnCurrencySelected(it)) },
                    )
                }

                MtTextField(
                    value = uiState.initialBalance,
                    onValueChange = { onEvent(AddWalletUiEvent.OnInitialBalanceChanged(it)) },
                    label = stringResource(id = R.string.wallet_initial_balance_label),
                    placeholder = stringResource(id = R.string.wallet_initial_balance_placeholder),
                    supportingText = uiState.balanceError?.localizedString(),
                    isError = uiState.balanceError != null,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier.weight(1.35f),
                )
            }

            SectionDivider()

            FormSection(title = stringResource(id = R.string.wallet_color_label)) {
                WalletColorSelector(
                    selectedColorKey = uiState.selectedColorKey,
                    onColorSelected = { onEvent(AddWalletUiEvent.OnColorSelected(it)) },
                )
            }

            FormSection(title = stringResource(id = R.string.wallet_icon_label)) {
                WalletIconSelector(
                    selectedIcon = uiState.selectedIcon,
                    selectedColorKey = uiState.selectedColorKey,
                    onIconSelected = { onEvent(AddWalletUiEvent.OnIconSelected(it)) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            SectionDivider()

            WalletSwitchRow(
                title = stringResource(id = R.string.wallet_default_title),
                description = stringResource(id = R.string.wallet_default_description),
                checked = uiState.isDefault,
                enabled = !uiState.isFirstWalletSetup,
                onCheckedChange = { onEvent(AddWalletUiEvent.OnDefaultChanged(it)) },
            )

            WalletSwitchRow(
                title = stringResource(id = R.string.wallet_exclude_report_title),
                description = stringResource(id = R.string.wallet_exclude_report_description),
                checked = uiState.isExcludedFromReport,
                enabled = true,
                onCheckedChange = { onEvent(AddWalletUiEvent.OnExcludeFromReportChanged(it)) },
            )

            MtTextField(
                value = uiState.description,
                onValueChange = { onEvent(AddWalletUiEvent.OnDescriptionChanged(it)) },
                label = stringResource(id = R.string.wallet_note_label),
                placeholder = stringResource(id = R.string.wallet_note_placeholder),
                singleLine = false,
                minHeight = 116.dp,
            )

            InlineErrorBanner(message = uiState.generalError?.localizedMessage())

            MtPrimaryButton(
                text = stringResource(
                    id = if (uiState.isFirstWalletSetup) {
                        R.string.wallet_create_first_button
                    } else {
                        R.string.wallet_create_button
                    }
                ),
                onClick = { onEvent(AddWalletUiEvent.OnSubmitClick) },
                modifier = Modifier.fillMaxWidth(),
                enabled = uiState.isSubmitEnabled,
                isLoading = uiState.isLoading,
            )

            if (!uiState.isFirstWalletSetup) {
                MtGhostButton(
                    text = stringResource(id = R.string.common_cancel),
                    onClick = { onEvent(AddWalletUiEvent.OnBackClick) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading,
                )
            }
        }
    }
}

@Composable
private fun FormSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Text(
            text = title,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        content()
    }
}

@Composable
private fun CurrencySelector(
    selectedCurrency: WalletCurrency,
    onCurrencySelected: (WalletCurrency) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
        WalletCurrency.entries.forEach { currency ->
            val selected = currency == selectedCurrency
            androidx.compose.material3.Surface(
                onClick = { onCurrencySelected(currency) },
                shape = MtShapes.large,
                color = if (selected) MtColors.Primary.copy(alpha = 0.2f) else MtColors.SurfaceCardAlt,
                contentColor = if (selected) MtColors.White else MtColors.TextSecondary,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) MtColors.Primary else MtColors.Stroke,
                ),
            ) {
                Text(
                    text = currency.code,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = 12.dp),
                )
            }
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
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.Muted.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(
                        id = if (enabled) R.drawable.ic_report else R.drawable.ic_star
                    ),
                    contentDescription = null,
                    tint = MtColors.Primary,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(modifier = Modifier.width(MtSpacing.md))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = description,
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.caption,
                )
            }
        }

        Spacer(modifier = Modifier.width(MtSpacing.xs))

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MtColors.White,
                checkedTrackColor = MtColors.Primary,
                uncheckedThumbColor = MtColors.TextSecondary,
                uncheckedTrackColor = MtColors.Muted,
                disabledCheckedThumbColor = MtColors.White.copy(alpha = 0.88f),
                disabledCheckedTrackColor = MtColors.Primary.copy(alpha = 0.62f),
            ),
        )
    }
}

@Composable
private fun SectionDivider() {
    Spacer(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MtColors.Stroke.copy(alpha = 0.62f))
    )
}

private fun formatWalletAmount(amount: BigDecimal, currencyCode: String): String {
    val locale = if (currencyCode == "VND") Locale.forLanguageTag("vi-VN") else Locale.US
    val formattedAmount = NumberFormat.getNumberInstance(locale).format(amount)
    return "$formattedAmount $currencyCode"
}
