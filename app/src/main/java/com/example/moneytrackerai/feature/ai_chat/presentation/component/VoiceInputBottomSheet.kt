package com.example.moneytrackerai.feature.ai_chat.presentation.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtGradient
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.core.voice.VoiceRecognitionError
import com.example.moneytrackerai.feature.ai_chat.presentation.voice.VoiceInputEvent
import com.example.moneytrackerai.feature.ai_chat.presentation.voice.VoiceInputUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VoiceInputBottomSheet(
    visible: Boolean,
    state: VoiceInputUiState,
    onEvent: (VoiceInputEvent) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag(VoiceInputTestTags.BottomSheet),
        sheetState = sheetState,
        containerColor = VoiceSheetColor,
        contentColor = MtColors.TextPrimary,
        dragHandle = { VoiceSheetHandle() },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        VoiceInputContent(
            state = state,
            onEvent = onEvent,
            onDismiss = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.62f)
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun VoiceInputContent(
    state: VoiceInputUiState,
    onEvent: (VoiceInputEvent) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(VoiceSheetBrush)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = MtSpacing.lg)
            .padding(bottom = MtSpacing.lg)
            .animateContentSize(),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        VoiceSheetHeader(onDismiss = onDismiss)

        AnimatedContent(
            targetState = state,
            transitionSpec = {
                (fadeIn(tween(180)) togetherWith fadeOut(tween(140))).using(
                    SizeTransform(clip = false),
                )
            },
            label = "VoiceInputState",
        ) { targetState ->
            when (targetState) {
                VoiceInputUiState.Idle -> IdleStateContent(onEvent)
                is VoiceInputUiState.Listening -> ListeningStateContent(targetState, onEvent)
                VoiceInputUiState.Processing -> ProcessingStateContent()
                is VoiceInputUiState.Result -> ResultStateContent(targetState, onEvent)
                VoiceInputUiState.PermissionDenied -> PermissionStateContent(
                    permanentlyDenied = false,
                    onEvent = onEvent,
                )
                VoiceInputUiState.PermissionPermanentlyDenied -> PermissionStateContent(
                    permanentlyDenied = true,
                    onEvent = onEvent,
                )
                is VoiceInputUiState.Error -> ErrorStateContent(targetState, onEvent)
            }
        }
    }
}

@Composable
private fun VoiceSheetHeader(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        verticalAlignment = Alignment.Top,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.voice_input_title),
                color = MtColors.TextPrimary,
                style = MtTypography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(id = R.string.voice_input_subtitle),
                color = MtColors.TextSecondary,
                style = MtTypography.caption,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MtColors.SurfaceCard.copy(alpha = 0.64f))
                .testTag(VoiceInputTestTags.CancelButton),
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(id = R.string.voice_input_cd_close),
                tint = MtColors.TextSecondary,
                modifier = Modifier.size(19.dp),
            )
        }
    }
}

@Composable
private fun IdleStateContent(onEvent: (VoiceInputEvent) -> Unit) {
    VoiceStateLayout(
        visual = {
            VoiceMicVisual(
                state = VoiceVisualState.Idle,
                icon = Icons.Rounded.Mic,
                contentDescription = stringResource(id = R.string.voice_input_cd_microphone),
            )
        },
        title = stringResource(id = R.string.voice_input_idle_title),
        subtitle = stringResource(id = R.string.voice_input_idle_subtitle),
        actions = {
            GradientActionButton(
                text = stringResource(id = R.string.voice_input_start_speaking),
                onClick = { onEvent(VoiceInputEvent.StartListening) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(VoiceInputTestTags.StartButton),
            )
        },
    )
}

@Composable
private fun ListeningStateContent(
    state: VoiceInputUiState.Listening,
    onEvent: (VoiceInputEvent) -> Unit,
) {
    VoiceStateLayout(
        visual = {
            VoiceMicVisual(
                state = VoiceVisualState.Listening,
                icon = Icons.Rounded.Mic,
                contentDescription = stringResource(id = R.string.voice_input_cd_microphone),
            )
        },
        title = stringResource(id = R.string.voice_input_listening_title),
        subtitle = state.partialText.ifBlank { stringResource(id = R.string.voice_input_listening_subtitle) },
        waveform = true,
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MtPrimaryButton(
                    text = stringResource(id = R.string.common_done),
                    onClick = { onEvent(VoiceInputEvent.StopListening) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(VoiceInputTestTags.DoneButton),
                    contentPadding = CompactButtonPadding,
                )
                MtOutlinedButton(
                    text = stringResource(id = R.string.common_cancel),
                    onClick = { onEvent(VoiceInputEvent.Cancel) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(VoiceInputTestTags.CancelButton),
                    contentPadding = CompactButtonPadding,
                )
            }
        },
    )
}

@Composable
private fun ProcessingStateContent() {
    VoiceStateLayout(
        visual = {
            VoiceMicVisual(
                state = VoiceVisualState.Processing,
                icon = Icons.Rounded.GraphicEq,
                contentDescription = stringResource(id = R.string.voice_input_processing_title),
            )
        },
        title = stringResource(id = R.string.voice_input_processing_title),
        subtitle = stringResource(id = R.string.voice_input_processing_subtitle),
        waveform = true,
        actions = {},
    )
}

@Composable
private fun ResultStateContent(
    state: VoiceInputUiState.Result,
    onEvent: (VoiceInputEvent) -> Unit,
) {
    VoiceStateLayout(
        visual = {
            VoiceMicVisual(
                state = VoiceVisualState.Success,
                icon = Icons.Rounded.Check,
                contentDescription = stringResource(id = R.string.voice_input_result_title),
            )
        },
        title = stringResource(id = R.string.voice_input_result_title),
        subtitle = stringResource(id = R.string.voice_input_result_subtitle),
        extra = {
            RecognizedTextCard(text = state.text)
        },
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                SuccessActionButton(
                    text = stringResource(id = R.string.voice_input_use_text),
                    onClick = { onEvent(VoiceInputEvent.UseText) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(VoiceInputTestTags.UseTextButton),
                )
                MtOutlinedButton(
                    text = stringResource(id = R.string.common_try_again),
                    onClick = { onEvent(VoiceInputEvent.TryAgain) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(VoiceInputTestTags.TryAgainButton),
                    contentPadding = CompactButtonPadding,
                )
            }
        },
    )
}

@Composable
private fun PermissionStateContent(
    permanentlyDenied: Boolean,
    onEvent: (VoiceInputEvent) -> Unit,
) {
    VoiceStateLayout(
        modifier = Modifier.testTag(VoiceInputTestTags.PermissionState),
        visual = {
            VoiceMicVisual(
                state = VoiceVisualState.Permission,
                icon = if (permanentlyDenied) Icons.Rounded.Settings else Icons.Rounded.Shield,
                contentDescription = stringResource(id = R.string.voice_input_permission_title),
            )
        },
        title = if (permanentlyDenied) {
            stringResource(id = R.string.voice_input_permission_permanent_title)
        } else {
            stringResource(id = R.string.voice_input_permission_title)
        },
        subtitle = if (permanentlyDenied) {
            stringResource(id = R.string.voice_input_permission_permanent_subtitle)
        } else {
            stringResource(id = R.string.voice_input_permission_subtitle)
        },
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                GradientActionButton(
                    text = if (permanentlyDenied) {
                        stringResource(id = R.string.voice_input_open_settings)
                    } else {
                        stringResource(id = R.string.voice_input_grant_permission)
                    },
                    onClick = {
                        onEvent(
                            if (permanentlyDenied) {
                                VoiceInputEvent.OpenSettings
                            } else {
                                VoiceInputEvent.GrantPermission
                            }
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(VoiceInputTestTags.StartButton),
                )
                MtOutlinedButton(
                    text = stringResource(id = R.string.voice_input_not_now),
                    onClick = { onEvent(VoiceInputEvent.Cancel) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(VoiceInputTestTags.CancelButton),
                    contentPadding = CompactButtonPadding,
                )
            }
        },
    )
}

@Composable
private fun ErrorStateContent(
    state: VoiceInputUiState.Error,
    onEvent: (VoiceInputEvent) -> Unit,
) {
    VoiceStateLayout(
        modifier = Modifier.testTag(VoiceInputTestTags.ErrorState),
        visual = {
            VoiceMicVisual(
                state = VoiceVisualState.Error,
                icon = Icons.Rounded.MicOff,
                contentDescription = stringResource(id = R.string.voice_input_error_title),
            )
        },
        title = stringResource(id = R.string.voice_input_error_title),
        subtitle = stringResource(id = state.error.toVoiceInputErrorMessageRes()),
        actions = {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                modifier = Modifier.fillMaxWidth(),
            ) {
                MtPrimaryButton(
                    text = stringResource(id = R.string.common_try_again),
                    onClick = { onEvent(VoiceInputEvent.TryAgain) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(VoiceInputTestTags.TryAgainButton),
                    contentPadding = CompactButtonPadding,
                )
                MtOutlinedButton(
                    text = stringResource(id = R.string.common_cancel),
                    onClick = { onEvent(VoiceInputEvent.Cancel) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag(VoiceInputTestTags.CancelButton),
                    contentPadding = CompactButtonPadding,
                )
            }
        },
    )
}

@Composable
private fun VoiceStateLayout(
    title: String,
    subtitle: String,
    visual: @Composable () -> Unit,
    actions: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    waveform: Boolean = false,
    extra: @Composable () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 132.dp),
            contentAlignment = Alignment.Center,
        ) {
            visual()
        }
        if (waveform) {
            VoiceWaveform(
                active = true,
                modifier = Modifier.testTag(VoiceInputTestTags.Waveform),
            )
        }
        Text(
            text = title,
            color = MtColors.TextPrimary,
            style = MtTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            color = MtColors.TextSecondary,
            style = MtTypography.caption,
            textAlign = TextAlign.Center,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = MtSpacing.md),
        )
        extra()
        Box(modifier = Modifier.padding(top = MtSpacing.xs)) {
            actions()
        }
    }
}

@Composable
private fun VoiceMicVisual(
    state: VoiceVisualState,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "VoiceMicPulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "VoiceMicPulseScale",
    )
    val ringAlpha by infiniteTransition.animateFloat(
        initialValue = 0.18f,
        targetValue = 0.46f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "VoiceMicPulseAlpha",
    )
    val targetColor = when (state) {
        VoiceVisualState.Idle -> MtColors.Primary
        VoiceVisualState.Listening -> MtColors.AccentBlue
        VoiceVisualState.Processing -> MtColors.Primary
        VoiceVisualState.Success -> MtColors.Success
        VoiceVisualState.Permission -> MtColors.AccentBlue
        VoiceVisualState.Error -> MtColors.Warning
    }
    val circleColor by animateColorAsState(targetValue = targetColor, label = "VoiceMicColor")
    val animatePulse = state == VoiceVisualState.Listening

    Box(
        modifier = modifier
            .size(128.dp)
            .testTag(VoiceInputTestTags.MicButton),
        contentAlignment = Alignment.Center,
    ) {
        if (animatePulse) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .size((86 + index * 24).dp)
                        .scale(pulse + index * 0.04f)
                        .clip(CircleShape)
                        .border(
                            width = 1.dp,
                            color = circleColor.copy(alpha = ringAlpha / (index + 1)),
                            shape = CircleShape,
                        ),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(circleColor.copy(alpha = if (state == VoiceVisualState.Success) 0.34f else 0.2f))
                .border(1.dp, circleColor.copy(alpha = 0.42f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            if (state == VoiceVisualState.Processing) {
                CircularProgressIndicator(
                    modifier = Modifier.size(78.dp),
                    color = MtColors.Primary,
                    strokeWidth = 3.dp,
                )
            }
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(circleColor.copy(alpha = 0.82f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = contentDescription,
                    tint = MtColors.White,
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}

@Composable
private fun VoiceWaveform(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "VoiceWaveform")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 980, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "VoiceWaveformPhase",
    )
    val color = if (active) MtColors.Primary else MtColors.TextMuted
    Canvas(
        modifier = modifier
            .width(150.dp)
            .height(34.dp)
            .alpha(if (active) 1f else 0.44f),
    ) {
        val bars = 12
        val gap = size.width / (bars * 1.8f)
        val strokeWidth = gap.coerceAtLeast(4f)
        repeat(bars) { index ->
            val centerX = gap + index * gap * 1.6f
            val wave = kotlin.math.abs(kotlin.math.sin((phase * Math.PI * 2) + index * 0.7)).toFloat()
            val barHeight = size.height * (0.22f + wave * 0.62f)
            drawLine(
                color = color.copy(alpha = 0.42f + wave * 0.38f),
                start = Offset(centerX, (size.height - barHeight) / 2f),
                end = Offset(centerX, (size.height + barHeight) / 2f),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }
}

@Composable
private fun RecognizedTextCard(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag(VoiceInputTestTags.RecognizedText),
        shape = MtShapes.large,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = stringResource(id = R.string.voice_input_recognized_label),
                color = MtColors.TextMuted,
                style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            )
            SelectionContainer {
                Text(
                    text = "\"$text\"",
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}

@Composable
private fun GradientActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = MtShapes.large,
        color = Color.Transparent,
    ) {
        Box(
            modifier = Modifier.background(MtGradient.accent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = MtColors.White,
                style = MtTypography.button,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SuccessActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(50.dp),
        shape = MtShapes.large,
        color = MtColors.Success,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                color = MtColors.White,
                style = MtTypography.button,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun VoiceSheetHandle() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(VoiceSheetTopColor)
            .padding(top = MtSpacing.sm, bottom = MtSpacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 42.dp, height = 5.dp)
                .clip(MtShapes.pill)
                .background(MtColors.TextMuted.copy(alpha = 0.34f)),
        )
    }
}

enum class VoiceVisualState {
    Idle,
    Listening,
    Processing,
    Success,
    Permission,
    Error,
}

object VoiceInputTestTags {
    const val BottomSheet = "VoiceInputBottomSheet"
    const val MicButton = "VoiceInputMicButton"
    const val StartButton = "VoiceInputStartButton"
    const val DoneButton = "VoiceInputDoneButton"
    const val CancelButton = "VoiceInputCancelButton"
    const val UseTextButton = "VoiceInputUseTextButton"
    const val TryAgainButton = "VoiceInputTryAgainButton"
    const val Waveform = "VoiceInputWaveform"
    const val RecognizedText = "VoiceInputRecognizedText"
    const val PermissionState = "VoiceInputPermissionState"
    const val ErrorState = "VoiceInputErrorState"
}

private val VoiceSheetColor = MtColors.SurfaceCardAlt
private val VoiceSheetTopColor = MtColors.SurfaceCard.copy(alpha = 0.54f)
private val VoiceSheetBrush = Brush.verticalGradient(
    colors = listOf(
        VoiceSheetTopColor,
        MtColors.SurfaceCardAlt.copy(alpha = 0.98f),
        MtColors.Background.copy(alpha = 0.96f),
    ),
)

private val CompactButtonPadding = PaddingValues(horizontal = MtSpacing.md, vertical = MtSpacing.xs)

private fun VoiceRecognitionError.toVoiceInputErrorMessageRes(): Int {
    return when (this) {
        VoiceRecognitionError.Audio -> R.string.voice_input_error_audio
        VoiceRecognitionError.Client -> R.string.voice_input_error_client
        VoiceRecognitionError.InsufficientPermissions -> R.string.voice_input_error_permission
        VoiceRecognitionError.Network,
        VoiceRecognitionError.NetworkTimeout,
            -> R.string.voice_input_error_network
        VoiceRecognitionError.NoMatch -> R.string.voice_input_error_no_match
        VoiceRecognitionError.RecognizerBusy -> R.string.voice_input_error_busy
        VoiceRecognitionError.Server -> R.string.voice_input_error_server
        VoiceRecognitionError.SpeechTimeout -> R.string.voice_input_error_timeout
        VoiceRecognitionError.RecognitionUnavailable -> R.string.voice_input_error_unavailable
        VoiceRecognitionError.Unknown -> R.string.voice_input_error_unknown
    }
}
