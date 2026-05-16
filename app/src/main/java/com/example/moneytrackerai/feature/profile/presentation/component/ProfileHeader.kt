package com.example.moneytrackerai.feature.profile.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun ProfileHeader(
    onHeaderActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.profile_title),
                color = MtColors.TextPrimary,
                style = MtTypography.heading2,
            )
            Text(
                text = stringResource(id = R.string.profile_subtitle),
                color = MtColors.TextSecondary.copy(alpha = 0.72f),
                style = MtTypography.bodyMedium,
            )
        }
        Spacer(modifier = Modifier.width(MtSpacing.md))
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCardAlt)
                .border(1.dp, MtColors.Stroke.copy(alpha = 0.8f), MtShapes.large)
                .clickable(onClick = onHeaderActionClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_home_bell),
                contentDescription = stringResource(id = R.string.profile_notifications),
                tint = MtColors.TextPrimary,
                modifier = Modifier.size(20.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(10.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.SecondaryAccent)
                    .border(2.dp, MtColors.SurfaceCardAlt, MtShapes.pill),
            )
        }
    }
}
