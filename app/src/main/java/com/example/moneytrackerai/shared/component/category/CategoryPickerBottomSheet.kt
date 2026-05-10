package com.example.moneytrackerai.shared.component.category

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.core.model.CategoryIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerBottomSheet(
    visible: Boolean,
    categories: List<CategoryPickerUiModel>,
    selectedCategoryId: String?,
    initialType: CategoryPickerType,
    allowedType: CategoryPickerType? = null,
    title: String = stringResource(R.string.category_picker_title),
    subtitle: String = stringResource(R.string.category_picker_subtitle),
    isLoading: Boolean = false,
    errorMessage: String? = null,
    closeOnSelect: Boolean = false,
    onDismissRequest: () -> Unit,
    onCategorySelected: (CategoryPickerUiModel) -> Unit,
    onApply: (CategoryPickerUiModel) -> Unit,
    onClearSelection: (() -> Unit)? = null,
    onRetryClick: (() -> Unit)? = null,
    onCreateCategoryClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        modifier = modifier,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MtColors.SurfaceCardAlt,
        contentColor = MtColors.TextPrimary,
        dragHandle = null,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding(),
        ) {
            CategoryPickerContent(
                categories = categories,
                selectedCategoryId = selectedCategoryId,
                initialType = initialType,
                allowedType = allowedType,
                title = title,
                subtitle = subtitle,
                isLoading = isLoading,
                errorMessage = errorMessage,
                closeOnSelect = closeOnSelect,
                onDismissRequest = onDismissRequest,
                onCategorySelected = onCategorySelected,
                onApply = onApply,
                onClearSelection = onClearSelection,
                onRetryClick = onRetryClick,
                onCreateCategoryClick = onCreateCategoryClick,
                modifier = Modifier.heightIn(max = maxHeight * 0.92f),
            )
        }
    }
}

@Composable
private fun CategoryPickerContent(
    categories: List<CategoryPickerUiModel>,
    selectedCategoryId: String?,
    initialType: CategoryPickerType,
    allowedType: CategoryPickerType?,
    title: String,
    subtitle: String,
    isLoading: Boolean,
    errorMessage: String?,
    closeOnSelect: Boolean,
    onDismissRequest: () -> Unit,
    onCategorySelected: (CategoryPickerUiModel) -> Unit,
    onApply: (CategoryPickerUiModel) -> Unit,
    onClearSelection: (() -> Unit)?,
    onRetryClick: (() -> Unit)?,
    onCreateCategoryClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val displayCategories = remember(categories) { categories.toDisplayCategoryTree() }
    val allCategories = remember(displayCategories) {
        displayCategories.flattenCategoryTree().distinctBy { it.id to it.parentId }
    }
    val initialSelected = remember(allCategories, selectedCategoryId) {
        allCategories.firstOrNull { it.id == selectedCategoryId && it.isSelectable }
    }
    var selectedType by rememberSaveable(allowedType, initialType, selectedCategoryId) {
        mutableStateOf(allowedType ?: initialSelected?.type ?: initialType)
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedCategory by remember(allCategories, selectedCategoryId) { mutableStateOf(initialSelected) }
    var expandedParentIds by remember(displayCategories, selectedCategoryId) {
        mutableStateOf(defaultExpandedParentIds(displayCategories.toParentGroups(), initialSelected))
    }
    val parentGroups = remember(displayCategories) { displayCategories.toParentGroups() }

    LaunchedEffect(allowedType) {
        if (allowedType != null) {
            selectedType = allowedType
            if (selectedCategory?.type != allowedType) {
                selectedCategory = null
            }
        }
    }

    val visibleGroups by remember(parentGroups, selectedType, searchQuery) {
        derivedStateOf {
            parentGroups
                .filter { it.parent.type == selectedType }
                .mapNotNull { group -> group.filteredBy(searchQuery) }
        }
    }
    val contentState = when {
        isLoading -> CategoryPickerContentState.Loading
        errorMessage != null -> CategoryPickerContentState.Error
        visibleGroups.isEmpty() -> CategoryPickerContentState.Empty
        else -> CategoryPickerContentState.Content
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .padding(horizontal = MtSpacing.md)
                .padding(top = MtSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .width(48.dp)
                    .height(4.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.TextSecondary.copy(alpha = 0.42f)),
            )

            CategoryPickerHeader(
                title = title,
                subtitle = subtitle,
                onDismissRequest = onDismissRequest,
            )

            CategoryTypeSegmentedControl(
                selectedType = selectedType,
                allowedType = allowedType,
                onTypeSelected = { nextType ->
                    if (allowedType == null) {
                        selectedType = nextType
                        if (selectedCategory?.type != nextType) {
                            selectedCategory = null
                        }
                    }
                },
            )

            CategoryPickerSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
            )

            AnimatedVisibility(
                visible = selectedCategory != null,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140)),
            ) {
                SelectedCategoryPreview(
                    category = selectedCategory,
                    onClearClick = { selectedCategory = null },
                )
            }

            AnimatedContent(
                targetState = contentState,
                transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                label = "categoryPickerContentState",
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            ) { state ->
                when (state) {
                    CategoryPickerContentState.Loading -> CategoryPickerLoadingState()
                    CategoryPickerContentState.Error -> CategoryPickerErrorState(
                        message = errorMessage.orEmpty(),
                        onRetryClick = onRetryClick,
                    )
                    CategoryPickerContentState.Empty -> CategoryPickerEmptyState(
                        onCreateCategoryClick = onCreateCategoryClick,
                    )
                    CategoryPickerContentState.Content -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxHeight(),
                            contentPadding = PaddingValues(bottom = MtSpacing.md),
                            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                        ) {
                            items(
                                items = visibleGroups,
                                key = { it.parent.id },
                            ) { group ->
                                val forceExpanded = searchQuery.isNotBlank()
                                val expanded = forceExpanded || group.parent.id in expandedParentIds
                                Column(
                                    modifier = Modifier.animateContentSize(animationSpec = tween(180)),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    CategoryParentCard(
                                        group = group,
                                        expanded = expanded,
                                        onClick = {
                                            expandedParentIds = expandedParentIds.toggle(group.parent.id)
                                        },
                                    )
                                    AnimatedVisibility(
                                        visible = expanded && group.children.isNotEmpty(),
                                        enter = fadeIn(tween(180)),
                                        exit = fadeOut(tween(120)),
                                    ) {
                                        CategoryChildrenList(
                                            parentId = group.parent.id,
                                            children = group.children,
                                            selectedCategoryId = selectedCategory?.id,
                                            onCategoryClick = { child ->
                                                if (child.isSelectable) {
                                                    selectedCategory = child
                                                    onCategorySelected(child)
                                                    if (closeOnSelect) {
                                                        onApply(child)
                                                    }
                                                }
                                            },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        CategoryPickerFooter(
            selectedCategory = selectedCategory,
            onDismissRequest = onDismissRequest,
            onApply = onApply,
            onClearSelection = onClearSelection,
        )
    }
}

@Composable
private fun CategoryPickerHeader(
    title: String,
    subtitle: String,
    onDismissRequest: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
            Text(
                text = title,
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.smallCaption,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            onClick = onDismissRequest,
            modifier = Modifier.size(40.dp),
            shape = MtShapes.pill,
            color = MtColors.TextPrimary.copy(alpha = 0.06f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.72f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(id = R.string.category_picker_cd_close),
                    tint = MtColors.TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun CategoryTypeSegmentedControl(
    selectedType: CategoryPickerType,
    allowedType: CategoryPickerType?,
    onTypeSelected: (CategoryPickerType) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.54f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.2f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            CategoryTypeSegment(
                type = CategoryPickerType.Expense,
                selected = selectedType == CategoryPickerType.Expense,
                enabled = allowedType == null || allowedType == CategoryPickerType.Expense,
                onClick = onTypeSelected,
                modifier = Modifier.weight(1f),
            )
            CategoryTypeSegment(
                type = CategoryPickerType.Income,
                selected = selectedType == CategoryPickerType.Income,
                enabled = allowedType == null || allowedType == CategoryPickerType.Income,
                onClick = onTypeSelected,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun CategoryTypeSegment(
    type: CategoryPickerType,
    selected: Boolean,
    enabled: Boolean,
    onClick: (CategoryPickerType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (type == CategoryPickerType.Expense) MtColors.Danger else MtColors.Success
    val container by animateColorAsState(
        targetValue = if (selected) accent else Color.Transparent,
        animationSpec = tween(180),
        label = "categoryTypeSegmentContainer",
    )
    val contentColor by animateColorAsState(
        targetValue = when {
            selected -> MtColors.White
            enabled -> MtColors.TextSecondary
            else -> MtColors.TextMuted.copy(alpha = 0.46f)
        },
        animationSpec = tween(180),
        label = "categoryTypeSegmentContent",
    )
    Surface(
        onClick = { if (enabled) onClick(type) },
        modifier = modifier
            .height(38.dp)
            .semantics {
                role = Role.Tab
                this.selected = selected
            },
        shape = MtShapes.large,
        color = container,
        enabled = enabled,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Text(
                text = if (type == CategoryPickerType.Expense) "->" else "<-",
                color = contentColor,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
            )
            Spacer(modifier = Modifier.width(MtSpacing.xs))
            Text(
                text = stringResource(id = if (type == CategoryPickerType.Expense) R.string.category_picker_expense else R.string.category_picker_income),
                color = contentColor,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@Composable
private fun CategoryPickerSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = MtColors.TextSecondary, modifier = Modifier.size(20.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                textStyle = MoneyTrackerTypography.bodyMedium.copy(
                    color = MtColors.TextPrimary,
                    fontWeight = FontWeight.Medium,
                ),
                cursorBrush = SolidColor(MtColors.Primary),
                modifier = Modifier.weight(1f),
                decorationBox = { innerTextField ->
                    Box(contentAlignment = Alignment.CenterStart) {
                        if (query.isBlank()) {
                            Text(
                                text = stringResource(id = R.string.category_picker_search_placeholder),
                                color = MtColors.TextMuted,
                                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            )
                        }
                        innerTextField()
                    }
                },
            )
        }
    }
}

@Composable
private fun SelectedCategoryPreview(
    category: CategoryPickerUiModel?,
    onClearClick: () -> Unit,
) {
    if (category == null) return

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.pill,
        color = MtColors.Primary.copy(alpha = 0.08f),
        border = BorderStroke(1.4.dp, MtColors.Primary.copy(alpha = 0.48f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Text(
                text = "${stringResource(id = R.string.category_picker_selected).uppercase()}:",
                color = MtColors.Primary,
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            )
            CategoryPickerIcon(
                iconKey = category.iconKey,
                size = 30.dp,
                selected = true,
                backgroundColor = MtColors.Primary.copy(alpha = 0.22f),
                accentColor = MtColors.Primary,
            )
            Text(
                text = category.name,
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Surface(
                onClick = onClearClick,
                modifier = Modifier.size(32.dp),
                shape = MtShapes.pill,
                color = MtColors.Primary.copy(alpha = 0.18f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Rounded.Close,
                        contentDescription = stringResource(id = R.string.category_picker_cd_clear_selection),
                        tint = MtColors.Primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryParentCard(
    group: CategoryGroup,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(180),
        label = "categoryParentExpandRotation",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.72f),
        border = BorderStroke(
            width = 1.dp,
            color = MtColors.Stroke.copy(alpha = 0.24f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(MtShapes.large)
                    .background(MtColors.TextPrimary.copy(alpha = 0.08f))
                    .border(1.dp, MtColors.TextSecondary.copy(alpha = 0.22f), MtShapes.large),
                contentAlignment = Alignment.Center,
            ) {
                CategoryPickerIcon(
                    iconKey = group.parent.iconKey,
                    size = 26.dp,
                    backgroundColor = Color.Transparent,
                    accentColor = MtColors.TextPrimary,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
                Text(
                    text = group.parent.name,
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(id = R.string.category_picker_categories_count, group.children.size),
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                )
            }
            Surface(
                modifier = Modifier.size(34.dp),
                shape = MtShapes.pill,
                color = MtColors.TextPrimary.copy(alpha = 0.06f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = stringResource(
                            id = if (expanded) R.string.category_picker_cd_collapse else R.string.category_picker_cd_expand,
                            group.parent.name,
                        ),
                        tint = MtColors.TextSecondary,
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(rotation),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryChildrenList(
    parentId: String,
    children: List<CategoryPickerUiModel>,
    selectedCategoryId: String?,
    onCategoryClick: (CategoryPickerUiModel) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = MtSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Box(
            modifier = Modifier
                .width(30.dp)
                .height((children.size * 56).dp),
        ) {
            Canvas(modifier = Modifier.fillMaxHeight().align(Alignment.Center)) {
                val x = size.width * 0.5f
                drawLine(
                    color = MtColors.Stroke.copy(alpha = 0.45f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1.5.dp.toPx(),
                )
                children.indices.forEach { index ->
                    val y = (index * 56 + 28).dp.toPx()
                    drawLine(
                        color = MtColors.Stroke.copy(alpha = 0.38f),
                        start = Offset(x, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1.2.dp.toPx(),
                    )
                }
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            children.forEach { child ->
                CategoryChildRow(
                    category = child,
                    selected = child.id == selectedCategoryId,
                    onClick = { onCategoryClick(child) },
                )
            }
        }
    }
}

@Composable
private fun CategoryChildRow(
    category: CategoryPickerUiModel,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val background by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.18f) else Color.Transparent,
        animationSpec = tween(160),
        label = "categoryChildBackground",
    )
    val border by animateColorAsState(
        targetValue = if (selected) MtColors.Primary.copy(alpha = 0.72f) else Color.Transparent,
        animationSpec = tween(160),
        label = "categoryChildBorder",
    )
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .semantics {
                role = Role.RadioButton
                this.selected = selected
            },
        shape = MtShapes.xLarge,
        color = background,
        border = BorderStroke(1.dp, border),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            CategoryPickerIcon(
                iconKey = category.iconKey,
                selected = selected,
                size = 34.dp,
                backgroundColor = if (selected) MtColors.Primary.copy(alpha = 0.9f) else MtColors.SurfaceCardAlt.copy(alpha = 0.62f),
                accentColor = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
            )
            Text(
                text = category.name,
                color = if (selected) MtColors.Primary else MtColors.TextPrimary,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            SelectionCircle(selected = selected)
        }
    }
}

@Composable
private fun SelectionCircle(selected: Boolean) {
    val fill by animateColorAsState(
        targetValue = if (selected) MtColors.Primary else Color.Transparent,
        animationSpec = tween(150),
        label = "categorySelectionFill",
    )
    val stroke by animateColorAsState(
        targetValue = if (selected) MtColors.Primary else MtColors.TextSecondary.copy(alpha = 0.42f),
        animationSpec = tween(150),
        label = "categorySelectionStroke",
    )
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(MtShapes.pill)
            .background(fill)
            .border(1.2.dp, stroke, MtShapes.pill),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(visible = selected, enter = fadeIn(tween(120)), exit = fadeOut(tween(90))) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = MtColors.White, modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
private fun CategoryPickerFooter(
    selectedCategory: CategoryPickerUiModel?,
    onDismissRequest: () -> Unit,
    onApply: (CategoryPickerUiModel) -> Unit,
    onClearSelection: (() -> Unit)?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MtColors.SurfaceCard.copy(alpha = 0.58f)),
    ) {
        HorizontalDivider(color = MtColors.Stroke.copy(alpha = 0.42f))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            MtOutlinedButton(
                text = stringResource(
                    id = if (onClearSelection != null && selectedCategory != null) {
                        R.string.transaction_filter_clear
                    } else {
                        R.string.common_cancel
                    }
                ),
                onClick = {
                    if (onClearSelection != null && selectedCategory != null) {
                        onClearSelection()
                    } else {
                        onDismissRequest()
                    }
                },
                modifier = Modifier.weight(0.86f),
            )
            PressScaleBox(modifier = Modifier.weight(1.35f)) {
                MtPrimaryButton(
                    text = stringResource(id = R.string.common_apply),
                    onClick = { selectedCategory?.takeIf { it.isSelectable }?.let(onApply) },
                    enabled = selectedCategory?.isSelectable == true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CategoryPickerLoadingState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        CircularProgressIndicator(
            color = MtColors.Primary,
            trackColor = MtColors.Primary.copy(alpha = 0.16f),
        )
        Text(
            text = stringResource(id = R.string.category_picker_loading_title),
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = stringResource(id = R.string.category_picker_loading_subtitle),
            color = MtColors.TextSecondary,
            style = MoneyTrackerTypography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CategoryPickerErrorState(
    message: String,
    onRetryClick: (() -> Unit)?,
) {
    val fallbackMessage = stringResource(id = R.string.error_unknown)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(MtShapes.pill)
                .background(MtColors.Danger.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Close, contentDescription = null, tint = MtColors.Danger, modifier = Modifier.size(28.dp))
        }
        Text(
            text = stringResource(id = R.string.category_picker_error_title),
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = message.ifBlank { fallbackMessage },
            color = MtColors.TextSecondary,
            style = MoneyTrackerTypography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = MtSpacing.lg),
        )
        if (onRetryClick != null) {
            MtOutlinedButton(
                text = stringResource(id = R.string.common_retry),
                onClick = onRetryClick,
            )
        }
    }
}

@Composable
private fun CategoryPickerEmptyState(
    onCreateCategoryClick: (() -> Unit)?,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(58.dp)
                .clip(MtShapes.pill)
                .background(MtColors.Primary.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = MtColors.Primary, modifier = Modifier.size(28.dp))
        }
        Text(
            text = stringResource(id = R.string.category_picker_empty_title),
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = stringResource(id = R.string.category_picker_empty_subtitle),
            color = MtColors.TextSecondary,
            style = MoneyTrackerTypography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (onCreateCategoryClick != null) {
            Surface(
                onClick = onCreateCategoryClick,
                shape = MtShapes.pill,
                color = MtColors.Primary.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.42f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, tint = MtColors.Primary, modifier = Modifier.size(18.dp))
                    Text(
                        text = stringResource(id = R.string.category_picker_create_custom),
                        color = MtColors.Primary,
                        style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryPickerIcon(
    iconKey: String?,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    size: androidx.compose.ui.unit.Dp = 44.dp,
    backgroundColor: Color = MtColors.SurfaceCardAlt,
    accentColor: Color = MtColors.TextSecondary,
) {
    val icon = remember(iconKey) { CategoryIcon.fromKey(iconKey) }
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = tween(150),
        label = "categoryPickerIconScale",
    )
    Box(
        modifier = modifier
            .size(size)
            .scale(scale)
            .clip(MtShapes.pill)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = icon.drawableRes),
            contentDescription = stringResource(id = icon.labelRes),
            tint = accentColor,
            modifier = Modifier.size(size * 0.55f),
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
        label = "categoryPickerPressScale",
    )
    Box(modifier = modifier.scale(scale)) {
        content()
    }
}

private data class CategoryGroup(
    val parent: CategoryPickerUiModel,
    val children: List<CategoryPickerUiModel>,
)

private enum class CategoryPickerContentState {
    Loading,
    Error,
    Empty,
    Content,
}

private fun List<CategoryPickerUiModel>.flattenCategoryTree(): List<CategoryPickerUiModel> {
    return flatMap { category -> listOf(category) + category.children.flattenCategoryTree() }
}

private fun List<CategoryPickerUiModel>.toDisplayCategoryTree(): List<CategoryPickerUiModel> {
    return filter { it.parentId == null }
        .map { parent -> parent.withFallbackSelfChild() }
}

private fun CategoryPickerUiModel.withFallbackSelfChild(): CategoryPickerUiModel {
    val normalizedChildren = children
        .filter { it.parentId != null }
        .map { it.copy(children = it.children.map { child -> child.withFallbackSelfChild() }) }

    return if (parentId == null && normalizedChildren.isEmpty()) {
        copy(children = listOf(asSelfChild()))
    } else {
        copy(children = normalizedChildren)
    }
}

private fun CategoryPickerUiModel.asSelfChild(): CategoryPickerUiModel {
    return copy(
        parentId = id,
        children = emptyList(),
    )
}

private fun List<CategoryPickerUiModel>.toParentGroups(): List<CategoryGroup> {
    return filter { it.parentId == null }.map { parent ->
        CategoryGroup(
            parent = parent,
            children = parent.children.distinctBy { it.id to it.parentId },
        )
    }
}

private fun CategoryGroup.filteredBy(query: String): CategoryGroup? {
    val normalized = query.trim().lowercase()
    if (normalized.isBlank()) return this
    val parentMatches = parent.matches(normalized)
    val matchingChildren = children.filter { it.matches(normalized) }
    return when {
        parentMatches -> this
        matchingChildren.isNotEmpty() -> copy(children = matchingChildren)
        else -> null
    }
}

private fun CategoryPickerUiModel.matches(query: String): Boolean {
    return name.lowercase().contains(query) || iconKey.orEmpty().lowercase().contains(query)
}

private fun defaultExpandedParentIds(
    groups: List<CategoryGroup>,
    selectedCategory: CategoryPickerUiModel?,
): Set<String> {
    val selectedParentId = selectedCategory?.parentId
    return buildSet {
        if (selectedParentId != null) add(selectedParentId)
        groups.firstOrNull { group ->
            group.children.any { it.id == selectedCategory?.id }
        }?.let { add(it.parent.id) }
        if (isEmpty()) {
            groups.firstOrNull()?.let { add(it.parent.id) }
        }
    }
}

private fun Set<String>.toggle(value: String): Set<String> {
    return if (value in this) this - value else this + value
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun CategoryPickerExpensePreview() {
    CategoryPickerContent(
        categories = previewCategories(),
        selectedCategoryId = "food_drinks",
        initialType = CategoryPickerType.Expense,
        allowedType = null,
        title = "Select Category",
        subtitle = "Choose an income or expense category",
        isLoading = false,
        errorMessage = null,
        closeOnSelect = false,
        onDismissRequest = {},
        onCategorySelected = {},
        onApply = {},
        onClearSelection = null,
        onRetryClick = {},
        onCreateCategoryClick = {},
        modifier = Modifier.height(760.dp),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun CategoryPickerIncomePreview() {
    CategoryPickerContent(
        categories = previewCategories(),
        selectedCategoryId = "salary",
        initialType = CategoryPickerType.Income,
        allowedType = null,
        title = "Select Category",
        subtitle = "Choose an income or expense category",
        isLoading = false,
        errorMessage = null,
        closeOnSelect = false,
        onDismissRequest = {},
        onCategorySelected = {},
        onApply = {},
        onClearSelection = null,
        onRetryClick = {},
        onCreateCategoryClick = null,
        modifier = Modifier.height(760.dp),
    )
}

private fun previewCategories(): List<CategoryPickerUiModel> {
    return listOf(
        CategoryPickerUiModel(
            id = "food_living",
            name = "Food & Living",
            type = CategoryPickerType.Expense,
            iconKey = "food_and_drinks",
            parentId = null,
            children = listOf(
                CategoryPickerUiModel("food_drinks", "Food & Drinks", CategoryPickerType.Expense, "food_and_drinks", "food_living"),
                CategoryPickerUiModel("groceries", "Groceries", CategoryPickerType.Expense, "groceries", "food_living"),
            ),
        ),
        CategoryPickerUiModel(
            id = "home_bills",
            name = "Home & Bills",
            type = CategoryPickerType.Expense,
            iconKey = "housing",
            parentId = null,
            children = listOf(
                CategoryPickerUiModel("bills", "Bills", CategoryPickerType.Expense, "bills", "home_bills"),
                CategoryPickerUiModel("utilities", "Utilities", CategoryPickerType.Expense, "utilities", "home_bills"),
                CategoryPickerUiModel("phone", "Phone", CategoryPickerType.Expense, "phone", "home_bills"),
            ),
        ),
        CategoryPickerUiModel(
            id = "work_business",
            name = "Work & Business",
            type = CategoryPickerType.Income,
            iconKey = "business",
            parentId = null,
            children = listOf(
                CategoryPickerUiModel("salary", "Salary", CategoryPickerType.Income, "salary", "work_business"),
                CategoryPickerUiModel("revenue", "Revenue", CategoryPickerType.Income, "revenue", "work_business"),
                CategoryPickerUiModel("allowance", "Allowance", CategoryPickerType.Income, "allowance", "work_business"),
            ),
        ),
    )
}
