package com.example.moneytrackerai.shared.component.timeperiod

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
internal fun TimePeriodPickerHeader(
    title: String,
    subtitle: String,
    closeContentDescription: String,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .width(44.dp)
                .height(5.dp),
        ) {
            Surface(
                modifier = Modifier.matchParentSize(),
                shape = MtShapes.pill,
                color = MtColors.TextMuted.copy(alpha = 0.5f),
                content = {},
            )
        }
        Spacer(modifier = Modifier.height(MtSpacing.md))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MoneyTrackerTypography.titleLarge,
                    color = MtColors.TextPrimary,
                )
                Text(
                    text = subtitle,
                    style = MoneyTrackerTypography.smallCaption,
                    color = MtColors.TextSecondary,
                )
            }
            Spacer(modifier = Modifier.width(MtSpacing.md))
            TimePeriodIconTextButton(
                text = "x",
                contentDescription = closeContentDescription,
                onClick = onDismissRequest,
            )
        }
    }
}

@Composable
internal fun TimePeriodNavigationHeader(
    title: String,
    previousContentDescription: String,
    nextContentDescription: String,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TimePeriodIconTextButton(
            text = "<",
            contentDescription = previousContentDescription,
            onClick = onPreviousClick,
        )
        Text(
            text = title,
            style = MoneyTrackerTypography.button,
            color = MtColors.TextPrimary,
        )
        TimePeriodIconTextButton(
            text = ">",
            contentDescription = nextContentDescription,
            onClick = onNextClick,
        )
    }
}

@Composable
internal fun TimePeriodIconTextButton(
    text: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "timePeriodIconButtonScale",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .size(42.dp)
            .scale(scale)
            .semantics { this.contentDescription = contentDescription },
        shape = MtShapes.pill,
        color = MtColors.Muted.copy(alpha = 0.72f),
        contentColor = MtColors.TextSecondary,
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MoneyTrackerTypography.bodyMedium,
                color = MtColors.TextSecondary,
            )
        }
    }
}
