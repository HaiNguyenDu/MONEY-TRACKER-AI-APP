package com.example.moneytrackerai.feature.ai_chat.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.ai_chat.presentation.AiSuggestedOptionUiModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSuggestionChips(
    suggestions: List<String>,
    onSuggestionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.padding(start = 42.dp, end = MtSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        suggestions.forEach { suggestion ->
            AiSuggestionChip(
                text = suggestion,
                onClick = { onSuggestionClick(suggestion) },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiSuggestedOptionsRow(
    options: List<AiSuggestedOptionUiModel>,
    onOptionClick: (AiSuggestedOptionUiModel) -> Unit,
    modifier: Modifier = Modifier,
) {
    FlowRow(
        modifier = modifier.padding(start = 42.dp, end = MtSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        options.forEach { option ->
            AiSuggestionChip(
                text = option.name,
                onClick = { onOptionClick(option) },
            )
        }
    }
}

@Composable
private fun AiSuggestionChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "aiSuggestionChipScale",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = 34.dp)
            .scale(scale),
        shape = MtShapes.pill,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.36f),
        contentColor = MtColors.Primary,
        border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.62f)),
        interactionSource = interactionSource,
    ) {
        Box(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.xxs),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = MtColors.Primary,
                style = MtTypography.smallCaption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun AiTimeSeparator(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MtShapes.pill,
            color = MtColors.Transparent,
        ) {
            Text(
                text = text.uppercase(),
                modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
                color = MtColors.TextMuted.copy(alpha = 0.78f),
                style = MtTypography.smallCaption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
