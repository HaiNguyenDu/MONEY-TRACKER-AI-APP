package com.example.moneytrackerai.feature.auth.presentation.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
fun AuthHeader(
    modifier: Modifier = Modifier,
    @DrawableRes logoResId: Int = R.drawable.img_logo,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Image(
            painter = painterResource(id = logoResId),
            contentDescription = stringResource(R.string.cd_coiny_ai_logo),
            modifier = Modifier
                .size(104.dp)
                .padding(MtSpacing.xs),
            contentScale = ContentScale.Fit,
        )
    }
}
