package com.example.moneytrackerai.feature.ai_chat.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtGradient
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun AiChatInputBar(
    value: String,
    onValueChange: (String) -> Unit,
    onAttachClick: () -> Unit,
    onMicClick: () -> Unit,
    onSendClick: () -> Unit,
    enabled: Boolean,
    isSending: Boolean,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    val canSend = value.isNotBlank() && enabled && !isSending

    Surface(
        modifier = modifier,
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.52f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
                modifier = Modifier
                    .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(start = MtSpacing.xs, end = MtSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onAttachClick,
                modifier = Modifier.size(42.dp),
                enabled = enabled && !isSending,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AddPhotoAlternate,
                    contentDescription = stringResource(id = R.string.ai_attach_bill_content_description),
                    tint = MtColors.TextSecondary,
                    modifier = Modifier.size(21.dp),
                )
            }

            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.weight(1f),
                enabled = enabled,
                singleLine = true,
                textStyle = MtTypography.bodyMedium.copy(color = MtColors.TextPrimary),
                cursorBrush = SolidColor(MtColors.Primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(
                    onSend = {
                        if (canSend) onSendClick()
                    }
                ),
                decorationBox = { innerTextField ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = MtSpacing.sm),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (value.isBlank()) {
                            Text(
                                text = placeholder,
                                color = MtColors.TextMuted,
                                style = MtTypography.bodyMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                },
            )

            IconButton(
                onClick = onMicClick,
                modifier = Modifier
                    .size(42.dp)
                    .testTag(AiChatInputTestTags.MicButton),
                enabled = enabled && !isSending,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Mic,
                    contentDescription = stringResource(id = R.string.ai_voice_input_content_description),
                    tint = MtColors.TextSecondary,
                    modifier = Modifier.size(21.dp),
                )
            }

            Surface(
                onClick = onSendClick,
                modifier = Modifier.size(42.dp),
                enabled = canSend,
                shape = MtShapes.pill,
                color = MtColors.Transparent,
            ) {
                Box(
                    modifier = Modifier.background(
                        brush = if (canSend) {
                            MtGradient.accent
                        } else {
                            Brush.linearGradient(
                                colors = listOf(
                                    MtColors.Muted,
                                    MtColors.Muted.copy(alpha = 0.82f),
                                )
                            )
                        }
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MtColors.White,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Send,
                            contentDescription = stringResource(id = R.string.ai_send_content_description),
                            tint = if (canSend) MtColors.White else MtColors.TextMuted,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }
    }
}

object AiChatInputTestTags {
    const val MicButton = "AiChatMicButton"
}
