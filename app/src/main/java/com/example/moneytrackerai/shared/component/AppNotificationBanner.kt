package com.example.moneytrackerai.shared.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun AppNotificationBanner(
    notification: AppNotification,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = notification.type.accentColor()

    Box(
        modifier = modifier
            .shadow(
                elevation = 16.dp,
                shape = MtShapes.large,
                clip = false,
                ambientColor = accentColor.copy(alpha = 0.18f),
                spotColor = accentColor.copy(alpha = 0.24f),
            )
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.98f))
            .border(
                border = BorderStroke(1.dp, MtColors.Stroke),
                shape = MtShapes.large,
            )
            .padding(
                PaddingValues(
                    start = MtSpacing.sm,
                    top = MtSpacing.sm,
                    end = MtSpacing.xs,
                    bottom = MtSpacing.sm,
                )
            ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (notification.showLeadingIcon) {
                NotificationIcon(
                    type = notification.type,
                    accentColor = accentColor,
                )
                Spacer(modifier = Modifier.width(MtSpacing.sm))
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs),
            ) {
                notification.title?.takeIf { it.isNotBlank() }?.let { title ->
                    Text(
                        text = title,
                        color = MtColors.TextPrimary,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                Text(
                    text = notification.message,
                    color = MtColors.TextSecondary,
                    style = MtTypography.caption,
                )
            }

            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_notification_close),
                    contentDescription = stringResource(id = R.string.cd_notification_dismiss),
                    tint = MtColors.TextMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun NotificationIcon(
    type: AppNotificationType,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(accentColor.copy(alpha = 0.18f))
            .border(1.dp, accentColor.copy(alpha = 0.36f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = type.iconRes()),
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(22.dp),
        )
    }
}

private fun AppNotificationType.accentColor(): Color {
    return when (this) {
        AppNotificationType.Success -> MtColors.Success
        AppNotificationType.Error -> MtColors.Danger
        AppNotificationType.Warning -> MtColors.Warning
        AppNotificationType.Info -> MtColors.AccentBlue
    }
}

@DrawableRes
private fun AppNotificationType.iconRes(): Int {
    return when (this) {
        AppNotificationType.Success -> R.drawable.ic_notification_success
        AppNotificationType.Error -> R.drawable.ic_notification_error
        AppNotificationType.Warning -> R.drawable.ic_notification_warning
        AppNotificationType.Info -> R.drawable.ic_notification_info
    }
}
