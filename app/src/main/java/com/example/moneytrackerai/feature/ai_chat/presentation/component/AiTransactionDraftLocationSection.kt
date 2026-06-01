package com.example.moneytrackerai.feature.ai_chat.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.ai_chat.presentation.AiTransactionDraftUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.displayLabel
import com.example.moneytrackerai.feature.ai_chat.presentation.hasValidCoordinates
import com.example.moneytrackerai.shared.component.location.LocationMapPreview
import com.example.moneytrackerai.shared.component.location.LocationMapPreviewUiModel

@Composable
internal fun CollapsedLocationLine(draft: AiTransactionDraftUiModel) {
    val locationTitle = draft.location?.placeName?.takeIf { it.isNotBlank() }
        ?: draft.placeName?.takeIf { it.isNotBlank() }
        ?: draft.location?.address?.takeIf { it.isNotBlank() }
        ?: draft.address?.takeIf { it.isNotBlank() }
        ?: stringResource(id = R.string.ai_location_detected)
    Surface(
        shape = MtShapes.pill,
        color = MtColors.AccentBlue.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, MtColors.AccentBlue.copy(alpha = 0.16f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationOn,
                contentDescription = null,
                tint = MtColors.AccentBlue,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = locationTitle,
                color = MtColors.TextSecondary,
                style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun ExpandedLocationSection(draft: AiTransactionDraftUiModel) {
    val location = draft.location
    val locationTitle = location?.placeName?.takeIf { it.isNotBlank() }
        ?: draft.placeName?.takeIf { it.isNotBlank() }
        ?: stringResource(id = R.string.ai_location_detected)
    val address = location?.address?.takeIf { it.isNotBlank() }
        ?: draft.address?.takeIf { it.isNotBlank() }

    Surface(
        modifier = Modifier.testTag("TransactionDraftLocationSection"),
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(MtColors.Background.copy(alpha = 0.72f), MtShapes.pill),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MtColors.AccentBlue,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = locationTitle,
                        color = MtColors.TextPrimary,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    address?.let {
                        Text(
                            text = it,
                            color = MtColors.TextMuted,
                            style = MtTypography.smallCaption,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            location?.source.displayLabel().takeIf { it.isNotBlank() }?.let { source ->
                Surface(
                    shape = MtShapes.pill,
                    color = MtColors.AccentBlue.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, MtColors.AccentBlue.copy(alpha = 0.20f)),
                ) {
                    Text(
                        text = source,
                        modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xxs),
                        color = MtColors.AccentBlue,
                        style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (location?.hasValidCoordinates() == true) {
                LocationMapPreview(
                    location = LocationMapPreviewUiModel(
                        name = location.placeName,
                        address = location.address,
                        latitude = location.latitude,
                        longitude = location.longitude,
                    ),
                    mapPreviewTestTag = "TransactionDraftMapPreview",
                    markerTestTag = "TransactionDraftMapMarker",
                )
            }
        }
    }
}
