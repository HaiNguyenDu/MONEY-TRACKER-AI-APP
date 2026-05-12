package com.example.moneytrackerai.feature.profile.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun ProfileSettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    value: String? = null,
    onClick: () -> Unit,
    showChevron: Boolean = true,
    isLast: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = MtSpacing.lg, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileRowIcon(icon = icon)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                subtitle?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        color = MtColors.TextSecondary,
                        style = MtTypography.smallCaption,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            value?.takeIf { it.isNotBlank() }?.let {
                ProfileValueChip(text = it)
            }
            if (showChevron) {
                Text(
                    text = "›",
                    color = MtColors.TextMuted,
                    style = MtTypography.titleMedium,
                )
            }
        }
        if (!isLast) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MtColors.TextPrimary.copy(alpha = 0.06f),
                modifier = Modifier.padding(horizontal = MtSpacing.lg),
            )
        }
    }
}

@Composable
fun ProfileToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isLast: Boolean = false,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MtSpacing.lg, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ProfileRowIcon(icon = icon)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                subtitle?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        color = MtColors.TextSecondary,
                        style = MtTypography.smallCaption,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MtColors.TextPrimary,
                    checkedTrackColor = MtColors.Primary,
                    uncheckedThumbColor = MtColors.TextPrimary,
                    uncheckedTrackColor = MtColors.Muted,
                ),
            )
        }
        if (!isLast) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MtColors.TextPrimary.copy(alpha = 0.06f),
                modifier = Modifier.padding(horizontal = MtSpacing.lg),
            )
        }
    }
}

@Composable
fun ProfileValueChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(MtShapes.pill)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.84f))
            .padding(horizontal = MtSpacing.sm, vertical = 6.dp),
    ) {
        Text(
            text = text,
            color = MtColors.TextPrimary,
            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProfileRowIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(38.dp)
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MtColors.TextSecondary,
            modifier = Modifier.size(18.dp),
        )
    }
}
