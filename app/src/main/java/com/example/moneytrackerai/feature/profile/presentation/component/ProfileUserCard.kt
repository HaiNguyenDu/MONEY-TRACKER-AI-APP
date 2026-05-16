package com.example.moneytrackerai.feature.profile.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton

@Composable
fun ProfileUserCard(
    userName: String,
    email: String,
    initials: String,
    planLabel: String,
    onEditProfileClick: () -> Unit,
    onUpgradePlanClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    androidx.compose.material3.Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.66f),
        border = androidx.compose.foundation.BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.08f)),
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            MtColors.TextPrimary.copy(alpha = 0.08f),
                            MtColors.Primary.copy(alpha = 0.12f),
                            MtColors.SurfaceCard.copy(alpha = 0.84f),
                        ),
                    )
                )
                .padding(MtSpacing.xl),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.lg),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(MtShapes.xLarge)
                        .background(MtColors.SurfaceCardAlt),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = initials,
                        color = MtColors.TextPrimary,
                        style = MtTypography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                ) {
                    Text(
                        text = userName,
                        color = MtColors.TextPrimary,
                        style = MtTypography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = email,
                        color = MtColors.TextSecondary,
                        style = MtTypography.bodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    ProfileValueChip(text = planLabel)
                }
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 108.dp),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                ) {
                    MtOutlinedButton(
                        text = stringResource(id = R.string.profile_edit_profile),
                        onClick = onEditProfileClick,
                        modifier = Modifier.weight(1f),
                    )
                    MtPrimaryButton(
                        text = stringResource(id = R.string.profile_upgrade_plan),
                        onClick = onUpgradePlanClick,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
