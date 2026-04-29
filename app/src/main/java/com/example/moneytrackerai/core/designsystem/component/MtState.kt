package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun MtEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(MtSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        icon?.invoke()
        Text(
            text = title,
            color = MtColors.TextPrimary,
            style = MtTypography.heading2,
            textAlign = TextAlign.Center,
        )
        Text(
            text = description,
            color = MtColors.TextSecondary,
            style = MtTypography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        if (actionText != null && onActionClick != null) {
            MtPrimaryButton(
                text = actionText,
                onClick = onActionClick,
            )
        }
    }
}

@Composable
fun MtLoadingOverlay(
    modifier: Modifier = Modifier,
    message: String? = null,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MtColors.Background.copy(alpha = 0.86f)),
        contentAlignment = Alignment.Center,
    ) {
        MtCard(
            contentPadding = PaddingValues(MtSpacing.xl),
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(40.dp),
                    color = MtColors.Primary,
                    strokeWidth = 3.dp,
                )
                Text(
                    text = message ?: stringResource(R.string.bill_scan_loading_message),
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun MtErrorState(
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    val resolvedActionText = actionText ?: stringResource(R.string.common_try_again)

    MtCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MtColors.SurfaceCardAlt,
        border = androidx.compose.foundation.BorderStroke(1.dp, MtColors.Danger),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
            Text(
                text = title,
                color = MtColors.Danger,
                style = MtTypography.heading2,
            )
            Text(
                text = description,
                color = MtColors.TextSecondary,
                style = MtTypography.bodyMedium,
            )
            if (onActionClick != null) {
                MtOutlinedButton(
                    text = resolvedActionText,
                    onClick = onActionClick,
                )
            }
        }
    }
}

@Composable
fun MtSuccessBanner(
    message: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    MtCard(
        modifier = modifier.fillMaxWidth(),
        containerColor = MtColors.Success.copy(alpha = 0.14f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MtColors.Success.copy(alpha = 0.55f)),
        contentPadding = PaddingValues(MtSpacing.md),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Text(
                text = message,
                modifier = Modifier.weight(1f),
                color = MtColors.TextPrimary,
                style = MtTypography.bodyMedium,
            )
            if (actionText != null && onActionClick != null) {
                MtGhostButton(
                    text = actionText,
                    onClick = onActionClick,
                )
            }
        }
    }
}
