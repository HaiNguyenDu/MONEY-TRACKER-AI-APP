package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun AiInsightCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.88f))
            .border(1.dp, MtColors.Primary.copy(alpha = 0.48f), MtShapes.card)
            .clickable(onClick = onClick)
            .padding(MtSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(MtShapes.pill)
                .background(MtColors.Primary.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_star),
                contentDescription = null,
                tint = MtColors.SecondaryAccent,
                modifier = Modifier.size(28.dp),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = stringResource(id = R.string.home_ai_insight_title),
                color = MtColors.TextPrimary,
                style = MtTypography.titleMedium,
            )
            Text(
                text = stringResource(id = R.string.home_ai_insight_body),
                color = MtColors.TextSecondary,
                style = MtTypography.bodyMedium,
            )
            Text(
                text = stringResource(id = R.string.home_ai_insight_cta),
                color = MtColors.Primary,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier.padding(top = MtSpacing.xs),
            )
        }
    }
}
