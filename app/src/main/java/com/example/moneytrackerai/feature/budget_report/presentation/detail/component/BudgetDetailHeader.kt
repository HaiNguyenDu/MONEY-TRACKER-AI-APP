package com.example.moneytrackerai.feature.budget_report.presentation.detail.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
internal fun BudgetDetailHeader(
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        HeaderCircleButton(
            icon = Icons.Rounded.ArrowBackIosNew,
            contentDescription = stringResource(id = R.string.common_back),
            onClick = onBackClick,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        Text(
            text = stringResource(id = R.string.budget_detail_title),
            color = MtColors.TextPrimary,
            style = MtTypography.heading2,
            textAlign = TextAlign.Center,
        )
        HeaderCircleButton(
            icon = Icons.Rounded.Edit,
            contentDescription = stringResource(id = R.string.budget_detail_edit_budget),
            onClick = onEditClick,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun HeaderCircleButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = tween(120),
        label = "budgetDetailHeaderButtonScale",
    )
    Box(
        modifier = modifier
            .size(42.dp)
            .scale(scale)
            .clip(MtShapes.pill)
            .background(
                brush = Brush.radialGradient(
                    colors = listOf(
                        MtColors.TextPrimary.copy(alpha = 0.14f),
                        MtColors.SurfaceCardAlt.copy(alpha = 0.86f),
                    ),
                ),
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = MtColors.TextPrimary,
            modifier = Modifier.size(18.dp),
        )
    }
}
