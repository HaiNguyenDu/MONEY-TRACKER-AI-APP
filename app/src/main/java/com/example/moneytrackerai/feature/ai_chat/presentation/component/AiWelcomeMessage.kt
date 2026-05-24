package com.example.moneytrackerai.feature.ai_chat.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun AiWelcomeMessage(
    message: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        verticalAlignment = Alignment.Top,
    ) {
        AiAssistantAvatar()
        Surface(
            modifier = Modifier.fillMaxWidth(0.88f),
            shape = MtShapes.xLarge,
            color = MtColors.SurfaceCard.copy(alpha = 0.66f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.24f)),
        ) {
            Text(
                text = message,
                modifier = Modifier.padding(
                    horizontal = MtSpacing.lg,
                    vertical = MtSpacing.md,
                ),
                color = MtColors.TextPrimary,
                style = MtTypography.bodyMedium,
                overflow = TextOverflow.Clip,
            )
        }
    }
}

@Composable
internal fun AiAssistantAvatar(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        MtColors.Background,
                        MtColors.SurfaceCardAlt,
                    )
                ),
                shape = MtShapes.pill,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Rounded.SmartToy,
            contentDescription = stringResource(id = R.string.ai_assistant_avatar_content_description),
            tint = MtColors.Primary,
            modifier = Modifier.size(18.dp),
        )
    }
}
