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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.transaction.presentation.TransactionSortOption

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SortTransactionBottomSheet(
    visible: Boolean,
    selectedSort: TransactionSortOption,
    onDismissRequest: () -> Unit,
    onApply: (TransactionSortOption) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingSort by rememberSaveable(visible, selectedSort) { mutableStateOf(selectedSort) }

    LaunchedEffect(visible, selectedSort) {
        if (visible) pendingSort = selectedSort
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
                    SortHeader(onDismissRequest = onDismissRequest)
                    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                        TransactionSortOption.entries.forEach { option ->
                            SortOptionRow(
                                option = option,
                                selected = pendingSort == option,
                                onClick = { pendingSort = option },
                            )
                        }
                    }
                }
                SortFooter(
                    onDismissRequest = onDismissRequest,
                    onApply = { onApply(pendingSort) },
                )
            }
        }
    }
}

@Composable
private fun SortHeader(onDismissRequest: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
            Text(
                text = stringResource(id = R.string.transaction_sort_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(id = R.string.transaction_sort_subtitle),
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
private fun SortOptionRow(
    option: TransactionSortOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val container by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = tween(160),
        label = "sortOptionContainer",
    )
    val border by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.34f) else Color.Transparent,
        animationSpec = tween(160),
        label = "sortOptionBorder",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = container,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            SortIcon(option = option, selected = selected)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = option.title(),
                    color = if (selected) MtColors.Primary else MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = option.description(),
                    color = MtColors.TextSecondary.copy(alpha = 0.74f),
                    style = MoneyTrackerTypography.smallCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SortSelectionIndicator(selected = selected)
        }
    }
}

@Composable
private fun SortIcon(option: TransactionSortOption, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(MtShapes.pill)
            .background(if (selected) MtColors.Primary.copy(alpha = 0.9f) else MtColors.TextPrimary.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = option.icon(),
            contentDescription = null,
            tint = if (selected) MtColors.White else MtColors.TextSecondary,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SortSelectionIndicator(selected: Boolean) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(MtShapes.pill)
            .background(if (selected) MtColors.Primary.copy(alpha = 0.2f) else Color.Transparent)
            .border(
                1.2.dp,
                if (selected) MtColors.Primary else MtColors.TextSecondary.copy(alpha = 0.40f),
                MtShapes.pill,
            ),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(visible = selected, enter = fadeIn(tween(120)), exit = fadeOut(tween(90))) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = MtColors.Primary, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun SortFooter(
    onDismissRequest: () -> Unit,
    onApply: () -> Unit,
) {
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
                text = stringResource(id = R.string.common_cancel),
                onClick = onDismissRequest,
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
private fun TransactionSortOption.title(): String {
    return stringResource(
        id = when (this) {
            TransactionSortOption.NewestFirst -> R.string.transaction_sort_newest
            TransactionSortOption.OldestFirst -> R.string.transaction_sort_oldest
            TransactionSortOption.AmountHighToLow -> R.string.transaction_sort_amount_high
            TransactionSortOption.AmountLowToHigh -> R.string.transaction_sort_amount_low
        }
    )
}

@Composable
private fun TransactionSortOption.description(): String {
    return stringResource(
        id = when (this) {
            TransactionSortOption.NewestFirst -> R.string.transaction_sort_newest_description
            TransactionSortOption.OldestFirst -> R.string.transaction_sort_oldest_description
            TransactionSortOption.AmountHighToLow -> R.string.transaction_sort_amount_high_description
            TransactionSortOption.AmountLowToHigh -> R.string.transaction_sort_amount_low_description
        }
    )
}

private fun TransactionSortOption.icon(): ImageVector {
    return when (this) {
        TransactionSortOption.NewestFirst -> Icons.Rounded.Schedule
        TransactionSortOption.OldestFirst -> Icons.Rounded.History
        TransactionSortOption.AmountHighToLow -> Icons.Rounded.ArrowDownward
        TransactionSortOption.AmountLowToHigh -> Icons.Rounded.ArrowUpward
    }
}
