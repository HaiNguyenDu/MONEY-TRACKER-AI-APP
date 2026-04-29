package com.example.moneytrackerai.feature.category.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.model.CategoryIcon
import com.example.moneytrackerai.shared.component.CategoryIconView

@Composable
fun CategoryIconPicker(
    selectedIconKey: String?,
    onIconSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    icons: List<CategoryIcon> = CategoryIcon.all,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 56.dp),
        modifier = modifier,
        contentPadding = PaddingValues(MtSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        items(
            items = icons,
            key = { icon -> icon.key },
        ) { icon ->
            CategoryIconView(
                icon = icon,
                selected = CategoryIcon.fromKey(selectedIconKey) == icon,
                contentDescription = stringResource(id = icon.labelRes),
                modifier = Modifier
                    .clip(MtShapes.pill)
                    .clickable { onIconSelected(icon.key) },
            )
        }
    }
}
