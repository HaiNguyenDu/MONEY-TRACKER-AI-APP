package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun MtCategoryChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    MtSelectableChip(
        text = text,
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        leadingIcon = leadingIcon,
    )
}

@Composable
fun MtSelectableChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        label = {
            Text(
                text = text,
                style = MtTypography.caption,
            )
        },
        leadingIcon = leadingIcon,
        shape = MtShapes.pill,
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MtColors.SurfaceCardAlt,
            labelColor = MtColors.TextSecondary,
            iconColor = MtColors.TextSecondary,
            selectedContainerColor = MtColors.Primary,
            selectedLabelColor = MtColors.TextPrimary,
            selectedLeadingIconColor = MtColors.TextPrimary,
            disabledContainerColor = MtColors.Muted,
            disabledLabelColor = MtColors.TextMuted,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = MtColors.Stroke,
            selectedBorderColor = MtColors.Primary,
            disabledBorderColor = MtColors.Stroke,
            borderWidth = 1.dp,
            selectedBorderWidth = 1.dp,
        ),
    )
}

@Composable
fun MtIconChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: @Composable () -> Unit,
) {
    AssistChip(
        onClick = onClick,
        modifier = modifier,
        label = {
            Text(
                text = text,
                style = MtTypography.caption,
            )
        },
        leadingIcon = leadingIcon,
        shape = MtShapes.pill,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = MtColors.Muted,
            labelColor = MtColors.TextPrimary,
            leadingIconContentColor = MtColors.AccentBlue,
        ),
        border = BorderStroke(1.dp, MtColors.Stroke),
    )
}
