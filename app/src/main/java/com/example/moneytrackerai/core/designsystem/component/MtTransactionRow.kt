package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.model.CategoryIcon

@Composable
fun MtTransactionRow(
    title: String,
    subtitle: String,
    amount: String,
    isIncome: Boolean,
    modifier: Modifier = Modifier,
    categoryLabel: String? = null,
    categoryIconKey: String? = null,
    icon: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val rowModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    MtCard(
        modifier = rowModifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 72.dp),
        containerColor = MtColors.SurfaceCardAlt,
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = MtSpacing.md,
            vertical = MtSpacing.sm,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MtShapes.pill)
                    .background(
                        if (isIncome) {
                            MtColors.Success.copy(alpha = 0.16f)
                        } else {
                            MtColors.Danger.copy(alpha = 0.16f)
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    icon()
                } else if (categoryIconKey != null) {
                    val categoryIcon = CategoryIcon.fromKey(categoryIconKey)
                    Icon(
                        painter = painterResource(id = categoryIcon.drawableRes),
                        contentDescription = categoryLabel,
                        tint = if (isIncome) MtColors.Success else MtColors.Danger,
                        modifier = Modifier.size(26.dp),
                    )
                } else {
                    Text(
                        text = categoryLabel?.take(1).orEmpty(),
                        color = if (isIncome) MtColors.Success else MtColors.Danger,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
            Spacer(modifier = Modifier.width(MtSpacing.md))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs),
            ) {
                Text(
                    text = title,
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                )
                Text(
                    text = subtitle,
                    color = MtColors.TextMuted,
                    style = MtTypography.caption,
                )
            }
            Spacer(modifier = Modifier.width(MtSpacing.sm))
            Text(
                text = amount,
                color = if (isIncome) MtColors.Success else MtColors.Danger,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                textAlign = TextAlign.End,
            )
        }
    }
}
