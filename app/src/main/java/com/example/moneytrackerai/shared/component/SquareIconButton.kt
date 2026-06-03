package com.example.moneytrackerai.shared.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes

@Composable
internal fun SquareIconButton(
    onClick: () -> Unit,
    contentDescription: String ="Add budget",
    modifier: Modifier = Modifier,
    emphasized: Boolean = false,
    icon: ImageVector = Icons.Rounded.ArrowBackIosNew,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "budgetCircleButtonScale",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .size(44.dp)
            .scale(scale),
        shape = MtShapes.medium,
        color = if (emphasized) {
            MtColors.SurfaceCardAlt.copy(alpha = 0.82f)
        } else {
            MtColors.Transparent
        },
        contentColor = MtColors.TextPrimary,
        interactionSource = interactionSource,
    ) {
        Box(
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (emphasized) {
                    MtColors.TextPrimary
                } else {
                    MtColors.TextPrimary.copy(alpha = 0.9f)
                },
                modifier = Modifier.size(19.dp),
            )
        }
    }
}
