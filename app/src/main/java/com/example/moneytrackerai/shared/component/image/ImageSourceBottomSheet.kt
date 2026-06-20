package com.example.moneytrackerai.shared.component.image

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageSourceBottomSheet(
    visible: Boolean,
    title: String = "Add bill image",
    subtitle: String = "Choose how you want to add your bill image",
    galleryTitle: String = "Pick from gallery",
    gallerySubtitle: String = "Choose an existing bill image",
    cameraTitle: String = "Take photo",
    cameraSubtitle: String = "Capture a new bill image",
    footerNote: String = "Supported formats: JPG, PNG, WEBP",
    closeContentDescription: String = "Cancel",
    onDismiss: () -> Unit,
    onPickFromGallery: () -> Unit,
    onTakePhoto: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag(ImageSourceTestTags.BottomSheet),
        sheetState = sheetState,
        containerColor = MtColors.SurfaceCardAlt,
        contentColor = MtColors.TextPrimary,
        scrimColor = MtColors.Background.copy(alpha = 0.74f),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { ImageSourceDragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = MtSpacing.lg, end = MtSpacing.lg, bottom = MtSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            ImageSourceHeader(
                title = title,
                subtitle = subtitle,
                closeContentDescription = closeContentDescription,
                onDismiss = onDismiss,
            )
            ImageSourceOptionCard(
                title = galleryTitle,
                subtitle = gallerySubtitle,
                icon = Icons.Rounded.PhotoLibrary,
                accent = MtColors.AccentBlue,
                onClick = onPickFromGallery,
                modifier = Modifier.testTag(ImageSourceTestTags.PickGalleryButton),
            )
            ImageSourceOptionCard(
                title = cameraTitle,
                subtitle = cameraSubtitle,
                icon = Icons.Rounded.CameraAlt,
                accent = MtColors.SecondaryAccent,
                onClick = onTakePhoto,
                modifier = Modifier.testTag(ImageSourceTestTags.TakePhotoButton),
            )
            Text(
                text = footerNote,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MtSpacing.xxs),
                color = MtColors.TextMuted,
                style = MtTypography.smallCaption,
            )
        }
    }
}

@Composable
private fun ImageSourceDragHandle() {
    Box(
        modifier = Modifier
            .padding(top = MtSpacing.sm, bottom = MtSpacing.xs)
            .size(width = 42.dp, height = 4.dp)
            .clip(CircleShape)
            .background(MtColors.TextMuted.copy(alpha = 0.42f)),
    )
}

@Composable
private fun ImageSourceHeader(
    title: String,
    subtitle: String,
    closeContentDescription: String,
    onDismiss: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            MtColors.Primary.copy(alpha = 0.92f),
                            MtColors.AccentBlue.copy(alpha = 0.76f),
                        ),
                    ),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.AddPhotoAlternate,
                contentDescription = null,
                tint = MtColors.White,
                modifier = Modifier.size(24.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs),
        ) {
            Text(
                text = title,
                color = MtColors.TextPrimary,
                style = MtTypography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = MtColors.TextSecondary,
                style = MtTypography.caption,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            onClick = onDismiss,
            modifier = Modifier
                .size(48.dp)
                .testTag(ImageSourceTestTags.CloseButton),
            shape = CircleShape,
            color = MtColors.Muted.copy(alpha = 0.62f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.48f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = closeContentDescription,
                    tint = MtColors.TextSecondary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun ImageSourceOptionCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.975f else 1f,
        animationSpec = tween(durationMillis = 130),
        label = "imageSourceOptionPressScale",
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(80.dp)
            .scale(scale)
            .clip(RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            ),
        shape = RoundedCornerShape(20.dp),
        color = MtColors.SurfaceCard.copy(alpha = if (pressed) 0.86f else 0.68f),
        border = BorderStroke(1.dp, accent.copy(alpha = if (pressed) 0.42f else 0.20f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accent.copy(alpha = 0.34f),
                                MtColors.SurfaceCardAlt.copy(alpha = 0.94f),
                            ),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    color = MtColors.TextSecondary,
                    style = MtTypography.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MtColors.TextMuted,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

object ImageSourceTestTags {
    const val BottomSheet = "ImageSourceBottomSheet"
    const val CloseButton = "ImageSourceCloseButton"
    const val PickGalleryButton = "ImageSourcePickGalleryButton"
    const val TakePhotoButton = "ImageSourceTakePhotoButton"
}
