package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes

@Composable
fun MtPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
) {
    MtFilledButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isLoading = isLoading,
        containerColor = MtColors.Primary,
        contentPadding = contentPadding,
    )
}

@Composable
fun MtSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
) {
    MtFilledButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        isLoading = isLoading,
        containerColor = MtColors.SecondaryAccent,
        contentPadding = contentPadding,
    )
}

@Composable
fun MtOutlinedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = ButtonMinHeight),
        enabled = enabled && !isLoading,
        shape = MtShapes.pill,
        border = BorderStroke(1.dp, MtColors.Stroke),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = MtColors.SurfaceCardAlt,
            contentColor = MtColors.TextPrimary,
            disabledContainerColor = MtColors.Muted,
            disabledContentColor = MtColors.TextMuted,
        ),
        contentPadding = contentPadding,
    ) {
        MtButtonContent(text = text, isLoading = isLoading)
    }
}

@Composable
fun MtGhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentPadding: PaddingValues = ButtonDefaults.TextButtonContentPadding,
) {
    TextButton(
        onClick = onClick,
        modifier = modifier.heightIn(min = ButtonMinHeight),
        enabled = enabled && !isLoading,
        shape = MtShapes.pill,
        colors = ButtonDefaults.textButtonColors(
            contentColor = MtColors.Primary,
            disabledContentColor = MtColors.TextMuted,
        ),
        contentPadding = contentPadding,
    ) {
        MtButtonContent(text = text, isLoading = isLoading, indicatorColor = MtColors.Primary)
    }
}

@Composable
private fun MtFilledButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    isLoading: Boolean,
    containerColor: Color,
    contentPadding: PaddingValues,
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = ButtonMinHeight),
        enabled = enabled && !isLoading,
        shape = MtShapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = MtColors.TextPrimary,
            disabledContainerColor = MtColors.Muted,
            disabledContentColor = MtColors.TextMuted,
        ),
        contentPadding = contentPadding,
    ) {
        MtButtonContent(text = text, isLoading = isLoading)
    }
}

@Composable
private fun RowScope.MtButtonContent(
    text: String,
    isLoading: Boolean,
    indicatorColor: Color = MtColors.TextPrimary,
) {
    if (isLoading) {
        CircularProgressIndicator(
            modifier = Modifier.size(22.dp),
            color = indicatorColor,
            strokeWidth = 2.dp,
        )
    } else {
        Text(
            text = text,
            style = MoneyTrackerTypography.button,
        )
    }
}

private val ButtonMinHeight = 52.dp
