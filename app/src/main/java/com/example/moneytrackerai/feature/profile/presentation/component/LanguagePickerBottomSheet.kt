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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.core.model.AppLanguage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguagePickerBottomSheet(
    visible: Boolean,
    selectedLanguage: AppLanguage,
    title: String,
    subtitle: String,
    cancelText: String,
    applyText: String,
    englishLabel: String,
    englishSubtitle: String,
    vietnameseLabel: String,
    vietnameseSubtitle: String,
    isApplying: Boolean = false,
    onDismissRequest: () -> Unit,
    onApply: (AppLanguage) -> Unit,
) {
    if (!visible) return

    var pendingLanguage by remember(selectedLanguage, visible) { mutableStateOf(selectedLanguage) }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MtColors.SurfaceCardAlt,
        contentColor = MtColors.TextPrimary,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MtSpacing.xl, vertical = MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
                Text(
                    text = title,
                    color = MtColors.TextPrimary,
                    style = MtTypography.heading2,
                )
                Text(
                    text = subtitle,
                    color = MtColors.TextSecondary,
                    style = MtTypography.bodyMedium,
                )
            }
            LanguageOptionRow(
                initials = "EN",
                title = englishLabel,
                subtitle = englishSubtitle,
                selected = pendingLanguage == AppLanguage.English,
                onClick = { pendingLanguage = AppLanguage.English },
            )
            LanguageOptionRow(
                initials = "VI",
                title = vietnameseLabel,
                subtitle = vietnameseSubtitle,
                selected = pendingLanguage == AppLanguage.Vietnamese,
                onClick = { pendingLanguage = AppLanguage.Vietnamese },
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                MtOutlinedButton(
                    text = cancelText,
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f),
                )
                MtPrimaryButton(
                    text = applyText,
                    onClick = { onApply(pendingLanguage) },
                    enabled = pendingLanguage != selectedLanguage,
                    isLoading = isApplying,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun LanguageOptionRow(
    initials: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.large)
            .background(
                if (selected) MtColors.Primary.copy(alpha = 0.18f) else MtColors.SurfaceCard.copy(alpha = 0.72f)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = MtSpacing.md, vertical = MtSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCardAlt),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                color = MtColors.TextPrimary,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = MtColors.TextPrimary,
                style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                text = subtitle,
                color = MtColors.TextSecondary,
                style = MtTypography.smallCaption,
            )
        }
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MtColors.Primary,
                modifier = Modifier.size(22.dp),
            )
        }
    }
}
