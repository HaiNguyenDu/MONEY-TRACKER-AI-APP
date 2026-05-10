package com.example.moneytrackerai.shared.component.timeperiod

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
internal fun TimePeriodPickerTabs(
    tabs: List<TimePeriodPickerTab>,
    selectedTab: TimePeriodPickerTab,
    labels: Map<TimePeriodPickerTab, String>,
    onTabSelected: (TimePeriodPickerTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = MtShapes.large,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.xxs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                TimePeriodTabItem(
                    label = labels.getValue(tab),
                    selected = selectedTab == tab,
                    onClick = { onTabSelected(tab) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TimePeriodTabItem(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "timePeriodTabScale",
    )
    val containerColor by animateColorAsState(
        targetValue = if (selected) MtColors.Primary else MtColors.Transparent,
        animationSpec = tween(durationMillis = 180),
        label = "timePeriodTabContainer",
    )
    val textColor by animateColorAsState(
        targetValue = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
        animationSpec = tween(durationMillis = 180),
        label = "timePeriodTabText",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(36.dp)
            .scale(scale)
            .semantics { this.selected = selected },
        shape = MtShapes.medium,
        color = containerColor,
        interactionSource = interactionSource,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = MtSpacing.sm),
        ) {
            Text(
                text = label,
                style = MoneyTrackerTypography.smallCaption,
                color = textColor,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
