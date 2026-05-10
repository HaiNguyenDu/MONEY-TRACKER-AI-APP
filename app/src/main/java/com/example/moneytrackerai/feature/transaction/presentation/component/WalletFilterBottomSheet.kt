package com.example.moneytrackerai.feature.transaction.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.transaction.presentation.WalletFilterUiModel
import com.example.moneytrackerai.feature.wallet.presentation.component.drawableRes
import com.example.moneytrackerai.feature.wallet.presentation.component.labelRes

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletFilterBottomSheet(
    visible: Boolean,
    wallets: List<WalletFilterUiModel>,
    selectedWalletId: String?,
    isLoading: Boolean,
    errorMessage: String?,
    onDismissRequest: () -> Unit,
    onApply: (WalletFilterUiModel?) -> Unit,
    onClear: () -> Unit,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingWalletId by rememberSaveable(visible, selectedWalletId) { mutableStateOf(selectedWalletId) }
    var query by rememberSaveable(visible) { mutableStateOf("") }
    val filteredWallets by remember(wallets, query) {
        derivedStateOf {
            val normalized = query.trim().lowercase()
            if (normalized.isBlank()) {
                wallets
            } else {
                wallets.filter { wallet ->
                    wallet.name.lowercase().contains(normalized) ||
                        wallet.type.key.lowercase().contains(normalized)
                }
            }
        }
    }

    LaunchedEffect(visible, selectedWalletId) {
        if (visible) pendingWalletId = selectedWalletId
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        dragHandle = null,
        shape = MtShapes.xLarge,
        containerColor = Color.Transparent,
        scrimColor = MtColors.Background.copy(alpha = 0.74f),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            shape = MtShapes.xLarge,
            color = MtColors.SurfaceCard.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.16f)),
        ) {
            Column {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MtColors.TextPrimary.copy(alpha = 0.10f),
                                    MtColors.Primary.copy(alpha = 0.08f),
                                    MtColors.SurfaceCard.copy(alpha = 0.72f),
                                )
                            )
                        )
                        .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(56.dp)
                            .height(4.dp)
                            .clip(MtShapes.pill)
                            .background(MtColors.TextPrimary.copy(alpha = 0.24f)),
                    )
                    WalletFilterHeader(onDismissRequest)
                    WalletSearchField(query = query, onQueryChange = { query = it })

                    when {
                        isLoading -> WalletFilterLoading()
                        errorMessage != null -> WalletFilterError(message = errorMessage, onRetryClick = onRetryClick)
                        wallets.isEmpty() -> WalletFilterEmpty()
                        filteredWallets.isEmpty() -> WalletFilterNoSearchResult()
                        else -> {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 390.dp),
                                contentPadding = PaddingValues(bottom = MtSpacing.sm),
                                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                            ) {
                                item(key = "all_wallets") {
                                    AllWalletRow(
                                        selected = pendingWalletId == null,
                                        onClick = { pendingWalletId = null },
                                    )
                                }
                                items(
                                    items = filteredWallets,
                                    key = { it.id },
                                ) { wallet ->
                                    WalletFilterRow(
                                        wallet = wallet,
                                        selected = wallet.id == pendingWalletId,
                                        onClick = { pendingWalletId = wallet.id },
                                    )
                                }
                            }
                        }
                    }
                }

                WalletFilterFooter(
                    onClear = onClear,
                    onApply = {
                        onApply(wallets.firstOrNull { it.id == pendingWalletId })
                    },
                )
            }
        }
    }
}

@Composable
private fun WalletFilterHeader(onDismissRequest: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
            Text(
                text = stringResource(id = R.string.transaction_wallet_filter_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
            )
            Text(
                text = stringResource(id = R.string.transaction_wallet_filter_subtitle),
                color = MtColors.TextSecondary.copy(alpha = 0.78f),
                style = MoneyTrackerTypography.caption,
                maxLines = 1,
            )
        }
        Surface(
            onClick = onDismissRequest,
            modifier = Modifier.size(40.dp),
            shape = MtShapes.pill,
            color = MtColors.TextPrimary.copy(alpha = 0.08f),
            border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.12f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.Close, contentDescription = null, tint = MtColors.TextSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun WalletSearchField(query: String, onQueryChange: (String) -> Unit) {
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        textStyle = MoneyTrackerTypography.bodyMedium.copy(color = MtColors.TextPrimary, fontWeight = FontWeight.Medium),
        cursorBrush = SolidColor(MtColors.Primary),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(MtShapes.xLarge)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.92f))
            .border(1.dp, MtColors.Stroke.copy(alpha = 0.22f), MtShapes.xLarge)
            .padding(horizontal = MtSpacing.md),
        decorationBox = { innerTextField ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MtColors.TextSecondary, modifier = Modifier.size(20.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isBlank()) {
                        Text(
                            text = stringResource(id = R.string.transaction_wallet_filter_search),
                            color = MtColors.TextMuted,
                            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

@Composable
private fun AllWalletRow(selected: Boolean, onClick: () -> Unit) {
    FilterRowContainer(selected = selected, onClick = onClick) {
        WalletIconContainer(selected = selected, isAll = true)
        Text(
            text = stringResource(id = R.string.transaction_wallet_filter_all),
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        SelectionIndicator(selected = selected)
    }
}

@Composable
private fun WalletFilterRow(
    wallet: WalletFilterUiModel,
    selected: Boolean,
    onClick: () -> Unit,
) {
    FilterRowContainer(selected = selected, onClick = onClick) {
        WalletIconContainer(selected = selected, wallet = wallet)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = wallet.name,
                color = if (selected) MtColors.Primary else MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = listOfNotNull(
                    stringResource(id = wallet.type.labelRes()),
                    wallet.balanceText,
                ).joinToString(" • "),
                color = MtColors.TextSecondary.copy(alpha = if (selected) 0.92f else 0.72f),
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        SelectionIndicator(selected = selected)
    }
}

@Composable
private fun FilterRowContainer(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable RowScope.() -> Unit,
) {
    val border by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.72f) else MtColors.TextPrimary.copy(alpha = 0.08f),
        animationSpec = tween(160),
        label = "walletFilterRowBorder",
    )
    val container by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.15f) else MtColors.TextPrimary.copy(alpha = 0.04f),
        animationSpec = tween(160),
        label = "walletFilterRowContainer",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = container,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            content = content,
        )
    }
}

@Composable
private fun WalletIconContainer(
    selected: Boolean,
    isAll: Boolean = false,
    wallet: WalletFilterUiModel? = null,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(MtShapes.pill)
            .background(if (selected) MtColors.Primary.copy(alpha = 0.22f) else MtColors.TextPrimary.copy(alpha = 0.08f)),
        contentAlignment = Alignment.Center,
    ) {
        if (isAll) {
            Icon(
                imageVector = Icons.Rounded.Wallet,
                contentDescription = null,
                tint = MtColors.TextPrimary,
                modifier = Modifier.size(22.dp),
            )
        } else if (wallet != null) {
            Icon(
                painter = painterResource(id = wallet.type.drawableRes()),
                contentDescription = null,
                tint = if (selected) MtColors.Primary else MtColors.TextSecondary,
                modifier = Modifier.size(23.dp),
            )
        }
    }
}

@Composable
private fun SelectionIndicator(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(MtShapes.pill)
            .background(if (selected) MtColors.Primary.copy(alpha = 0.22f) else Color.Transparent)
            .border(
                1.2.dp,
                if (selected) MtColors.Primary else MtColors.TextSecondary.copy(alpha = 0.42f),
                MtShapes.pill,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(visible = selected, enter = fadeIn(tween(120)), exit = fadeOut(tween(90))) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = MtColors.Primary, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun WalletFilterFooter(onClear: () -> Unit, onApply: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MtColors.SurfaceCard.copy(alpha = 0.42f)),
    ) {
        HorizontalDivider(color = MtColors.TextPrimary.copy(alpha = 0.10f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MtOutlinedButton(
                text = stringResource(id = R.string.transaction_filter_clear),
                onClick = onClear,
                modifier = Modifier.weight(0.9f),
            )
            MtPrimaryButton(
                text = stringResource(id = R.string.common_apply),
                onClick = onApply,
                modifier = Modifier.weight(1.4f),
            )
        }
    }
}

@Composable
private fun WalletFilterLoading() {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
        repeat(3) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp),
                shape = MtShapes.xLarge,
                color = MtColors.TextPrimary.copy(alpha = 0.05f),
            ) {}
        }
    }
}

@Composable
private fun WalletFilterError(message: String, onRetryClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MtSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Text(text = message, color = MtColors.TextSecondary, style = MoneyTrackerTypography.caption)
        MtOutlinedButton(text = stringResource(id = R.string.common_retry), onClick = onRetryClick)
    }
}

@Composable
private fun WalletFilterEmpty() {
    WalletFilterStateText(
        title = stringResource(id = R.string.transaction_wallet_filter_empty_title),
        subtitle = stringResource(id = R.string.transaction_wallet_filter_empty_subtitle),
    )
}

@Composable
private fun WalletFilterNoSearchResult() {
    WalletFilterStateText(
        title = stringResource(id = R.string.transaction_filter_no_results),
        subtitle = stringResource(id = R.string.transaction_filter_try_another_keyword),
    )
}

@Composable
private fun WalletFilterStateText(title: String, subtitle: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MtSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = MtColors.Primary, modifier = Modifier.size(32.dp))
        Text(text = title, color = MtColors.TextPrimary, style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
        Text(text = subtitle, color = MtColors.TextSecondary, style = MoneyTrackerTypography.caption)
    }
}
