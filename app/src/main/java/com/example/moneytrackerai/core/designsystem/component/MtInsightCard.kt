package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun MtInsightCard(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    primaryActionText: String? = null,
    onPrimaryActionClick: (() -> Unit)? = null,
    secondaryActionText: String? = null,
    onSecondaryActionClick: (() -> Unit)? = null,
) {
    MtCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MtColors.SurfaceCard,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (icon != null) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(MtShapes.large)
                            .background(MtColors.Primary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        icon()
                    }
                    Spacer(modifier = Modifier.width(MtSpacing.sm))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = MtColors.TextPrimary,
                        style = MtTypography.heading2,
                    )
                    Text(
                        text = description,
                        color = MtColors.TextSecondary,
                        style = MtTypography.caption,
                    )
                }
            }
            if (primaryActionText != null && onPrimaryActionClick != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                ) {
                    MtPrimaryButton(
                        text = primaryActionText,
                        onClick = onPrimaryActionClick,
                        modifier = Modifier.weight(1f),
                    )
                    if (secondaryActionText != null && onSecondaryActionClick != null) {
                        MtGhostButton(
                            text = secondaryActionText,
                            onClick = onSecondaryActionClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}
