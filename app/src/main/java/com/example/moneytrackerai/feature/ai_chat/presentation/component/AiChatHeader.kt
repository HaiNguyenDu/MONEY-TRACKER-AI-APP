package com.example.moneytrackerai.feature.ai_chat.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun AiChatHeader(
    onBackClick: () -> Unit,
    onNewChatClick: () -> Unit,
    onHistoryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MtColors.Background.copy(alpha = 0.98f),
                        MtColors.SurfaceCardAlt.copy(alpha = 0.88f),
                    )
                )
            )
            .statusBarsPadding()
            .height(82.dp)
            .padding(horizontal = MtSpacing.lg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AiHeaderIconButton(
            icon = Icons.Rounded.ArrowBackIosNew,
            contentDescription = stringResource(id = R.string.common_back),
            onClick = onBackClick,
        )
        Spacer(modifier = Modifier.width(MtSpacing.md))
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.ai_assistant_title),
                    color = MtColors.TextPrimary,
                    style = MtTypography.titleLarge,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(MtSpacing.xs))
                Icon(
                    imageVector = Icons.Rounded.SmartToy,
                    contentDescription = null,
                    tint = MtColors.TextSecondary,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = stringResource(id = R.string.ai_assistant_subtitle),
                color = MtColors.TextSecondary,
                style = MtTypography.smallCaption,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(MtSpacing.md))
        Box {
            AiHeaderIconButton(
                icon = Icons.Rounded.MoreVert,
                contentDescription = stringResource(id = R.string.ai_menu_content_description),
                onClick = { menuExpanded = true },
            )
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(text = stringResource(id = R.string.ai_new_chat)) },
                    onClick = {
                        menuExpanded = false
                        onNewChatClick()
                    },
                )
                DropdownMenuItem(
                    text = { Text(text = stringResource(id = R.string.ai_history)) },
                    onClick = {
                        menuExpanded = false
                        onHistoryClick()
                    },
                )
            }
        }
    }
}

@Composable
private fun AiHeaderIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.92f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "aiHeaderIconScale",
    )

    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(42.dp)
            .scale(scale),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.46f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.72f)),
        interactionSource = interactionSource,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MtColors.TextPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}
