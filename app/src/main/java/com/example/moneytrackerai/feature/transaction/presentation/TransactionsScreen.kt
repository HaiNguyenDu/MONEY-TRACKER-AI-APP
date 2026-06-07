package com.example.moneytrackerai.feature.transaction.presentation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.transaction.presentation.component.SortTransactionBottomSheet
import com.example.moneytrackerai.feature.transaction.presentation.component.WalletFilterBottomSheet
import com.example.moneytrackerai.shared.component.CategoryIconView
import com.example.moneytrackerai.shared.component.CoinyBottomNavContentPadding
import com.example.moneytrackerai.shared.component.category.CategoryPickerBottomSheet
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerBottomSheet
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerMode
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerResult
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodSelection
import com.example.moneytrackerai.shared.component.localizedMessage

@Composable
fun TransactionsScreen(
    uiState: TransactionsUiState,
    onEvent: (TransactionsUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TransactionsBackground),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = MtColors.Primary.copy(alpha = 0.18f),
                radius = size.minDimension * 0.52f,
                center = Offset(size.width * 0.9f, size.height * 0.04f),
            )
            drawCircle(
                color = MtColors.AccentBlue.copy(alpha = 0.12f),
                radius = size.minDimension * 0.52f,
                center = Offset(size.width * 0.26f, size.height * 0.95f),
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
                top = 36.dp,
                bottom = CoinyBottomNavContentPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            item {
                TransactionsHeader(
                    activeFilterCount = uiState.activeFilterCount,
                    onFilterClick = { onEvent(TransactionsUiEvent.OnFilterClick) },
                    onAddClick = { onEvent(TransactionsUiEvent.OnAddTransactionClick) },
                )
            }
            item {
                TransactionPeriodSelector(
                    label = uiState.selectedPeriod.displayLabel(),
                    onPreviousClick = { onEvent(TransactionsUiEvent.OnPreviousPeriodClick) },
                    onNextClick = { onEvent(TransactionsUiEvent.OnNextPeriodClick) },
                    onPeriodClick = { onEvent(TransactionsUiEvent.OnPeriodClick) },
                )
            }
            item {
                TransactionAiInsightCard(
                    insight = uiState.aiInsight,
                    onAskAiClick = { onEvent(TransactionsUiEvent.OnAskAiClick) },
                )
            }
            item {
                TransactionSummaryCards(uiState = uiState)
            }
            item {
                TransactionSearchBar(
                    query = uiState.searchQuery,
                    onQueryChange = { onEvent(TransactionsUiEvent.OnSearchChanged(it)) },
                )
            }
            item {
                TransactionTypeSegmentedControl(
                    selectedFilter = uiState.selectedTypeFilter,
                    onFilterSelected = { onEvent(TransactionsUiEvent.OnTypeFilterSelected(it)) },
                )
            }
            item {
                TransactionFilterChips(
                    walletLabel = uiState.selectedWalletName ?: stringResource(id = R.string.transaction_filter_wallet),
                    categoryLabel = uiState.selectedCategoryName ?: stringResource(id = R.string.transaction_filter_category),
                    dateLabel = uiState.selectedDateLabel ?: stringResource(id = R.string.transaction_filter_date),
                    sortLabel = uiState.selectedSortOption.compactLabel(),
                    walletActive = uiState.selectedWalletId != null,
                    categoryActive = uiState.selectedCategoryId != null,
                    dateActive = uiState.selectedDateRange != null,
                    sortActive = uiState.selectedSortOption != TransactionSortOption.NewestFirst,
                    onWalletClick = { onEvent(TransactionsUiEvent.OnWalletFilterClick) },
                    onCategoryClick = { onEvent(TransactionsUiEvent.OnCategoryFilterClick) },
                    onDateClick = { onEvent(TransactionsUiEvent.OnDateFilterClick) },
                    onSortClick = { onEvent(TransactionsUiEvent.OnSortFilterClick) },
                )
            }
            when {
                uiState.isLoading -> {
                    item(key = "transactions_loading", contentType = "state") {
                        TransactionsLoadingState()
                    }
                }
                uiState.error != null -> {
                    item(key = "transactions_error", contentType = "state") {
                        TransactionsErrorState(
                            message = uiState.error.localizedMessage(),
                            onRetryClick = { onEvent(TransactionsUiEvent.OnRetryClick) },
                        )
                    }
                }
                uiState.isEmpty -> {
                    item(key = "transactions_empty", contentType = "state") {
                        TransactionsEmptyState(
                            onAddClick = { onEvent(TransactionsUiEvent.OnAddTransactionClick) },
                        )
                    }
                }
                else -> {
                    uiState.groups.forEach { group ->
                        item(key = "header_${group.label}", contentType = "date_header") {
                            TransactionDateHeader(label = group.label)
                        }
                        items(
                            items = group.transactions,
                            key = { it.id },
                            contentType = { "transaction_row" },
                        ) { transaction ->
                            TransactionRowCard(
                                transaction = transaction,
                                onClick = {
                                    onEvent(TransactionsUiEvent.OnTransactionClick(transaction.id))
                                },
                            )
                        }
                    }
                    if (uiState.canLoadMore || uiState.isLoadingMore) {
                        item(key = "transactions_load_more", contentType = "load_more") {
                            TransactionLoadMoreFooter(
                                isLoading = uiState.isLoadingMore,
                                onLoadMore = { onEvent(TransactionsUiEvent.OnLoadMore) },
                            )
                        }
                    }
                }
            }
        }

        WalletFilterBottomSheet(
            visible = uiState.isWalletFilterVisible,
            wallets = uiState.walletsForFilter,
            selectedWalletId = uiState.selectedWalletId,
            isLoading = uiState.isLoadingWallets,
            errorMessage = uiState.walletFilterError?.localizedMessage(),
            onDismissRequest = { onEvent(TransactionsUiEvent.OnFilterSheetDismissed) },
            onApply = { wallet -> onEvent(TransactionsUiEvent.OnWalletFilterApplied(wallet?.id)) },
            onClear = { onEvent(TransactionsUiEvent.OnWalletFilterCleared) },
            onRetryClick = { onEvent(TransactionsUiEvent.OnRetryLoadWallets) },
        )

        CategoryPickerBottomSheet(
            visible = uiState.isCategoryFilterVisible,
            categories = uiState.categoryTreeForFilter,
            selectedCategoryId = uiState.selectedCategoryId,
            initialType = com.example.moneytrackerai.shared.component.category.CategoryPickerType.Expense,
            title = stringResource(id = R.string.transaction_category_filter_title),
            subtitle = stringResource(id = R.string.transaction_category_filter_subtitle),
            isLoading = uiState.isLoadingCategories,
            errorMessage = uiState.categoryFilterError?.localizedMessage(),
            onDismissRequest = { onEvent(TransactionsUiEvent.OnFilterSheetDismissed) },
            onCategorySelected = {},
            onApply = { category -> onEvent(TransactionsUiEvent.OnCategoryFilterApplied(category.id)) },
            onClearSelection = { onEvent(TransactionsUiEvent.OnCategoryFilterCleared) },
            onRetryClick = { onEvent(TransactionsUiEvent.OnRetryLoadCategories) },
        )

        TimePeriodPickerBottomSheet(
            visible = uiState.isDateFilterVisible,
            mode = TimePeriodPickerMode.DateRange,
            initialSelection = uiState.selectedDateRange?.let {
                TimePeriodSelection.DateRange(it.startDate, it.endDate)
            },
            onDismissRequest = { onEvent(TransactionsUiEvent.OnFilterSheetDismissed) },
            onApply = { result ->
                if (result is TimePeriodPickerResult.DateRange) {
                    onEvent(TransactionsUiEvent.OnDateFilterApplied(result.startDate, result.endDate))
                }
            },
            onClear = { onEvent(TransactionsUiEvent.OnDateFilterCleared) },
        )

        SortTransactionBottomSheet(
            visible = uiState.isSortFilterVisible,
            selectedSort = uiState.selectedSortOption,
            onDismissRequest = { onEvent(TransactionsUiEvent.OnFilterSheetDismissed) },
            onApply = { onEvent(TransactionsUiEvent.OnSortFilterApplied(it)) },
        )
    }
}

@Composable
private fun TransactionsHeader(
    activeFilterCount: Int,
    onFilterClick: () -> Unit,
    onAddClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.transactions_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.heading2.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                text = stringResource(id = R.string.transactions_subtitle),
                color = MtColors.TextSecondary.copy(alpha = 0.72f),
                style = MoneyTrackerTypography.bodyMedium,
            )
        }
        HeaderIconButton(
            icon = Icons.Rounded.Tune,
            hasDot = activeFilterCount > 0,
            contentDescription = stringResource(id = R.string.transaction_cd_filter),
            onClick = onFilterClick,
        )
        HeaderIconButton(
            icon = Icons.Rounded.Add,
            contentDescription = stringResource(id = R.string.transaction_cd_add),
            transparent = true,
            onClick = onAddClick,
        )
    }
}

@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    hasDot: Boolean = false,
    transparent: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(120),
        label = "transactionHeaderIconScale",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(40.dp)
            .scale(scale),
        shape = MtShapes.pill,
        color = if (transparent) MtColors.Primary.copy(alpha = 0.18f) else MtColors.SurfaceCardAlt.copy(alpha = 0.82f),
        border = BorderStroke(
            1.dp,
            if (transparent) MtColors.Primary.copy(alpha = 0.34f) else MtColors.Stroke.copy(alpha = 0.34f),
        ),
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (transparent) MtColors.Primary else MtColors.TextPrimary.copy(alpha = 0.9f),
                modifier = Modifier.size(20.dp),
            )
            if (hasDot) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 9.dp, end = 9.dp)
                        .size(8.dp)
                        .clip(MtShapes.pill)
                        .background(MtColors.SecondaryAccent),
                )
            }
        }
    }
}

@Composable
private fun TransactionPeriodSelector(
    label: String,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onPeriodClick: () -> Unit,
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
        Surface(
            onClick = onPeriodClick,
            shape = MtShapes.pill,
            color = MtColors.SurfaceCard.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.24f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                SmallIconButton(Icons.Rounded.ChevronLeft, onPreviousClick)
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = MtColors.Primary, modifier = Modifier.size(20.dp))
                Text(
                    text = label,
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                SmallIconButton(Icons.Rounded.ChevronRight, onNextClick)
            }
        }
    }
}

@Composable
private fun SmallIconButton(icon: ImageVector, onClick: () -> Unit) {
    Surface(onClick = onClick, color = Color.Transparent, modifier = Modifier.size(30.dp), shape = MtShapes.pill) {
        Box(contentAlignment = Alignment.Center) {
            Icon(imageVector = icon, contentDescription = null, tint = MtColors.TextSecondary, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
private fun TransactionAiInsightCard(
    insight: String,
    onAskAiClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.TextPrimary.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.36f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.Primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MtColors.SecondaryAccent, modifier = Modifier.size(18.dp))
            }
            Text(
                text = buildString {
                    append(stringResource(id = R.string.transaction_ai_insight))
                    append(": ")
                    append(insight)
                },
                color = MtColors.TextPrimary.copy(alpha = 0.84f),
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(id = R.string.transaction_ask_ai).uppercase(),
                color = MtColors.Primary,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .clip(MtShapes.pill)
                    .clickable(onClick = onAskAiClick)
                    .padding(MtSpacing.xs),
            )
        }
    }
}

@Composable
private fun TransactionSummaryCards(uiState: TransactionsUiState) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        modifier = Modifier.fillMaxWidth(),
    ) {
        SummaryCard(R.string.transaction_income, uiState.incomeTotal, MtColors.Success, modifier = Modifier.weight(1f))
        SummaryCard(R.string.transaction_expense, uiState.expenseTotal, MtColors.Danger, modifier = Modifier.weight(1f))
        SummaryCard(
            R.string.transaction_net_balance,
            uiState.netBalance,
            if (uiState.isNetPositive) MtColors.TextPrimary else MtColors.Danger,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SummaryCard(labelRes: Int, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier
            .heightIn(min = 80.dp),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(
                        id = if (accent == MtColors.Success) {
                            R.string.transaction_badge_in
                        } else {
                            R.string.transaction_badge_out
                        },
                    ),
                    color = accent,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                )
            }
            Text(
                text = stringResource(id = labelRes).uppercase(),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                text = value,
                color = accent,
                style = MoneyTrackerTypography.smallCaption.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TransactionSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    BasicTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        textStyle = MoneyTrackerTypography.bodyMedium.copy(color = MtColors.TextPrimary, fontWeight = FontWeight.SemiBold),
        cursorBrush = SolidColor(MtColors.Primary),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(MtShapes.xLarge)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.92f))
            .border(1.dp, MtColors.Stroke.copy(alpha = 0.32f), MtShapes.xLarge)
            .padding(horizontal = MtSpacing.lg),
        decorationBox = { innerTextField ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = MtColors.TextSecondary, modifier = Modifier.size(24.dp))
                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                    if (query.isBlank()) {
                        Text(
                            text = stringResource(id = R.string.transaction_search_placeholder),
                            color = MtColors.TextSecondary,
                            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                    innerTextField()
                }
            }
        },
    )
}

@Composable
private fun TransactionTypeSegmentedControl(
    selectedFilter: TransactionTypeFilter,
    onFilterSelected: (TransactionTypeFilter) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.86f),
    ) {
        Row(modifier = Modifier.padding(MtSpacing.xs), horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
            TransactionTypeFilter.entries.forEach { filter ->
                val selected = filter == selectedFilter
                val container by animateColorAsState(
                    targetValue = if (selected) MtColors.Primary.copy(alpha = 0.28f) else Color.Transparent,
                    animationSpec = tween(160),
                    label = "transactionSegmentColor",
                )
                Surface(
                    onClick = { onFilterSelected(filter) },
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = MtShapes.large,
                    color = container,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = filter.label(),
                            color = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
                            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionTypeFilter.label(): String {
    return stringResource(
        id = when (this) {
            TransactionTypeFilter.All -> R.string.transaction_all
            TransactionTypeFilter.Income -> R.string.transaction_income
            TransactionTypeFilter.Expense -> R.string.transaction_expense
        }
    )
}

@Composable
private fun TransactionSortOption.compactLabel(): String {
    return stringResource(
        id = when (this) {
            TransactionSortOption.NewestFirst -> R.string.transaction_sort_chip_newest
            TransactionSortOption.OldestFirst -> R.string.transaction_sort_chip_oldest
            TransactionSortOption.AmountHighToLow -> R.string.transaction_sort_chip_highest
            TransactionSortOption.AmountLowToHigh -> R.string.transaction_sort_chip_lowest
        }
    )
}

@Composable
private fun TransactionFilterChips(
    walletLabel: String,
    categoryLabel: String,
    dateLabel: String,
    sortLabel: String,
    walletActive: Boolean,
    categoryActive: Boolean,
    dateActive: Boolean,
    sortActive: Boolean,
    onWalletClick: () -> Unit,
    onCategoryClick: () -> Unit,
    onDateClick: () -> Unit,
    onSortClick: () -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        FilterChip(walletLabel, active = walletActive, onClick = onWalletClick)
        FilterChip(categoryLabel, active = categoryActive, onClick = onCategoryClick)
        FilterChip(dateLabel, active = dateActive, onClick = onDateClick)
        FilterChip(sortLabel, active = sortActive, onClick = onSortClick)
    }
}

@Composable
private fun FilterChip(label: String, active: Boolean = false, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = MtShapes.pill,
        color = if (active) MtColors.Primary.copy(alpha = 0.18f) else MtColors.SurfaceCard.copy(alpha = 0.54f),
        border = BorderStroke(1.dp, if (active) MtColors.Primary else MtColors.Stroke.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = label.uppercase(),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(Icons.Rounded.ExpandMore, contentDescription = null, tint = MtColors.TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun TransactionDateHeader(label: String) {
    Text(
        text = label,
        color = MtColors.TextPrimary.copy(alpha = 0.84f),
        style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(start = MtSpacing.xs),
    )
}

@Composable
private fun TransactionLoadMoreFooter(
    isLoading: Boolean,
    onLoadMore: () -> Unit,
) {
    LaunchedEffect(isLoading) {
        if (!isLoading) {
            onLoadMore()
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MtSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(28.dp),
            color = MtColors.Primary,
            strokeWidth = 3.dp,
        )
    }
}

@Composable
private fun TransactionRowCard(transaction: TransactionUiModel, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(120),
        label = "transactionRowScale",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .scale(scale),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.54f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            CategoryIconView(
                iconKey = transaction.categoryIconKey,
                size = 44.dp,
                backgroundColor = if (transaction.isIncome) {
                    MtColors.Success.copy(alpha = 0.15f)
                } else {
                    MtColors.Danger.copy(alpha = 0.14f)
                },
                accentColor = if (transaction.isIncome) MtColors.Success else MtColors.Danger,
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = transaction.title,
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = transaction.subtitle,
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                transaction.note?.let {
                    Text(
                        text = "\"$it\"",
                        color = MtColors.TextSecondary,
                        style = MoneyTrackerTypography.caption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
                    if (transaction.hasLocation) MiniBadge(Icons.Rounded.LocationOn, MtColors.Primary)
                    if (transaction.hasAttachment) MiniBadge(Icons.Rounded.FilterList, MtColors.SecondaryAccent)
                    if (transaction.isExcludedFromReport) MiniTextBadge(stringResource(id = R.string.transaction_badge_off))
                }
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                Text(
                    text = transaction.amount,
                    color = if (transaction.isIncome) MtColors.Success else MtColors.Danger,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = transaction.displayTime,
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Medium),
                )
            }
        }
    }
}

@Composable
private fun MiniBadge(icon: ImageVector, accent: Color) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(MtShapes.pill)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.8f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun MiniTextBadge(text: String) {
    Text(
        text = text,
        color = MtColors.TextSecondary,
        style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier
            .clip(MtShapes.pill)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.8f))
            .padding(horizontal = MtSpacing.sm, vertical = 3.dp),
    )
}

@Composable
private fun TransactionsLoadingState() {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
        repeat(5) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(96.dp),
                shape = MtShapes.xLarge,
                color = MtColors.SurfaceCard.copy(alpha = 0.42f),
                border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
            ) {}
        }
    }
}

@Composable
private fun TransactionsEmptyState(onAddClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(id = R.string.transaction_empty_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResource(id = R.string.transaction_empty_description),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.caption,
            )
            MtPrimaryButton(text = stringResource(id = R.string.transaction_add), onClick = onAddClick)
        }
    }
}

@Composable
private fun TransactionsErrorState(message: String, onRetryClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(id = R.string.error_unknown_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(text = message, color = MtColors.TextSecondary, style = MoneyTrackerTypography.caption)
            MtOutlinedButton(text = stringResource(id = R.string.common_retry), onClick = onRetryClick)
        }
    }
}

private val TransactionsBackground = Brush.verticalGradient(
    colors = listOf(
        MtColors.Primary.copy(alpha = 0.72f),
        MtColors.Background,
        MtColors.AccentBlue.copy(alpha = 0.3f),
    )
)
