package com.example.moneytrackerai.feature.budget_report.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun CreateBudgetCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "createBudgetCardScale",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(116.dp)
            .scale(scale),
        shape = MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.44f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.56f)),
        interactionSource = interactionSource,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(
                modifier = Modifier.size(46.dp),
                shape = MtShapes.pill,
                color = MtColors.Primary.copy(alpha = 0.38f),
            ) {
                Text(
                    text = "+",
                    style = MtTypography.titleLarge,
                    color = MtColors.TextPrimary,
                    modifier = Modifier.padding(start = MtSpacing.md),
                )
            }
            Text(
                text = stringResource(R.string.budget_create_new_budget),
                style = MtTypography.button.copy(fontWeight = FontWeight.Bold),
                color = MtColors.TextPrimary,
            )
        }
    }
}
