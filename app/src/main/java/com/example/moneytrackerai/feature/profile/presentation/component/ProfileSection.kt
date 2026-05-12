package com.example.moneytrackerai.feature.profile.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun ProfileSectionTitle(
    title: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = title.uppercase(),
        color = MtColors.TextPrimary.copy(alpha = 0.84f),
        style = MtTypography.caption,
        modifier = modifier,
    )
}

@Composable
fun ProfileSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    androidx.compose.material3.Surface(
        modifier = modifier.fillMaxWidth(),
        shape = com.example.moneytrackerai.core.designsystem.MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.72f),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            MtColors.TextPrimary.copy(alpha = 0.08f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(vertical = MtSpacing.xs),
            content = content,
        )
    }
}
