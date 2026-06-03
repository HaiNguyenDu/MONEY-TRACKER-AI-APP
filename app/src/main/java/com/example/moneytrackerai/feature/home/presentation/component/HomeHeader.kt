package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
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
fun HomeHeader(
    userName: String,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(MtShapes.pill)
                .background(MtColors.SurfaceCard.copy(alpha = 0.86f))
                .border(1.dp, MtColors.White.copy(alpha = 0.12f), MtShapes.pill),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mascot_sitdown),
                contentDescription = stringResource(id = R.string.home_cd_avatar),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(38.dp),
            )
        }
        Spacer(modifier = Modifier.width(MtSpacing.md))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.home_greeting_morning),
                color = MtColors.TextSecondary.copy(alpha = 0.75f),
                style = MtTypography.bodyMedium,
            )
            Text(
                text = userName,
                color = MtColors.TextPrimary,
                style = MtTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCardAlt.copy(alpha = 0.86f))
                .border(1.dp, MtColors.Stroke.copy(alpha = 0.58f), MtShapes.large)
                .clickable(onClick = onNotificationClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_home_bell),
                contentDescription = stringResource(id = R.string.home_cd_notifications),
                tint = MtColors.TextPrimary.copy(alpha = 0.9f),
                modifier = Modifier.size(19.dp),
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(8.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.SecondaryAccent)
                    .border(1.5.dp, MtColors.SurfaceCardAlt, MtShapes.pill),
            )
        }
    }
}
