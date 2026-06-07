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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
    val semanticColor = if (isIncome) MtColors.Success else MtColors.Danger
    val rowModifier = if (onClick != null) {
        modifier.clickable(onClick = onClick)
    } else {
        modifier
    }

    MtCard(
        modifier = rowModifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 68.dp),
        containerColor = MtColors.SurfaceCardAlt.copy(alpha = 0.94f),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = MtSpacing.md,
            vertical = MtSpacing.xs,
        ),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(MtShapes.pill)
                    .background(semanticColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center,
            ) {
                if (icon != null) {
                    icon()
                } else if (categoryIconKey != null) {
                    val categoryIcon = CategoryIcon.fromKey(categoryIconKey)
                    Icon(
                        painter = painterResource(id = categoryIcon.drawableRes),
                        contentDescription = categoryLabel,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp),
                    )
                } else {
                    Text(
                        text = categoryLabel?.take(1).orEmpty(),
                        color = semanticColor,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
            }
            Spacer(modifier = Modifier.width(MtSpacing.sm))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs),
            ) {
                Text(
                    text = title,
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    color = MtColors.TextMuted,
                    style = MtTypography.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(modifier = Modifier.width(MtSpacing.sm))
            Text(
                text = amount,
                color = semanticColor,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                textAlign = TextAlign.End,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
