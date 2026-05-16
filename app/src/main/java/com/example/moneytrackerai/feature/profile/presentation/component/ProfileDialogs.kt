package com.example.moneytrackerai.feature.profile.presentation.component

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton

@Composable
fun LogoutConfirmDialog(
    visible: Boolean,
    title: String,
    message: String,
    cancelText: String,
    confirmText: String,
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit,
) {
    if (!visible) return
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MtColors.SurfaceCardAlt,
        title = { Text(text = title, style = MtTypography.titleLarge, color = MtColors.TextPrimary) },
        text = { Text(text = message, style = MtTypography.bodyMedium, color = MtColors.TextSecondary) },
        dismissButton = {
            MtOutlinedButton(text = cancelText, onClick = onDismissRequest)
        },
        confirmButton = {
            MtPrimaryButton(text = confirmText, onClick = onConfirmClick)
        },
    )
}

@Composable
fun DeleteAccountConfirmDialog(
    visible: Boolean,
    title: String,
    message: String,
    cancelText: String,
    confirmText: String,
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit,
) {
    if (!visible) return
    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MtColors.SurfaceCardAlt,
        title = { Text(text = title, style = MtTypography.titleLarge, color = MtColors.TextPrimary) },
        text = { Text(text = message, style = MtTypography.bodyMedium, color = MtColors.TextSecondary) },
        dismissButton = {
            MtOutlinedButton(text = cancelText, onClick = onDismissRequest)
        },
        confirmButton = {
            androidx.compose.material3.Button(
                onClick = onConfirmClick,
                shape = com.example.moneytrackerai.core.designsystem.MtShapes.pill,
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = MtColors.Danger,
                    contentColor = MtColors.TextPrimary,
                ),
            ) {
                Text(text = confirmText, style = MtTypography.button)
            }
        },
    )
}
