package com.example.moneytrackerai.feature.category.presentation.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.component.MtCategoryChip
import com.example.moneytrackerai.shared.component.CategoryIconView

@Composable
fun CategoryIconChip(
    text: String,
    iconKey: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
) {
    MtCategoryChip(
        text = text,
        onClick = onClick,
        modifier = modifier,
        selected = selected,
        leadingIcon = {
            CategoryIconView(
                iconKey = iconKey,
                selected = selected,
                size = 28.dp,
                contentDescription = null,
            )
        },
    )
}
