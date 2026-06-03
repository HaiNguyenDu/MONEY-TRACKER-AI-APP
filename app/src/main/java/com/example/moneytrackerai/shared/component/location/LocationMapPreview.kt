package com.example.moneytrackerai.shared.component.location

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.BuildConfig
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.GestureOptions
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.OrnamentOptions
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Position

private const val GOONG_MAP_STYLE_BASE_URL = "https://tiles.goong.io/assets/goong_map_web.json"
private const val FALLBACK_MAP_STYLE_URL = "https://tiles.openfreemap.org/styles/liberty"

data class LocationMapPreviewUiModel(
    val name: String?,
    val address: String?,
    val latitude: Double?,
    val longitude: Double?,
)

fun LocationMapPreviewUiModel.hasValidCoordinates(): Boolean {
    return latitude != null &&
        longitude != null &&
        latitude in -90.0..90.0 &&
        longitude in -180.0..180.0
}

@Composable
fun LocationMapPreview(
    location: LocationMapPreviewUiModel,
    modifier: Modifier = Modifier,
    mapStyleUrl: String = defaultLocationMapStyleUrl(),
    @DrawableRes markerResId: Int = R.drawable.ic_marker_new,
    height: Dp = 250.dp,
    mapPreviewTestTag: String = "LocationMapPreview",
    markerTestTag: String = "LocationMapMarker",
) {
    if (!location.hasValidCoordinates()) return

    val latitude = location.latitude ?: return
    val longitude = location.longitude ?: return
    val position = remember(latitude, longitude) {
        Position(longitude = longitude, latitude = latitude)
    }
    val cameraPosition = remember(position) {
        CameraPosition(target = position, zoom = 14.0, padding = PaddingValues(0.dp))
    }
    val cameraState = rememberCameraState(firstPosition = cameraPosition)
    var mapLoadFailed by remember(mapStyleUrl, latitude, longitude) { mutableStateOf(false) }

    LaunchedEffect(cameraPosition) {
        cameraState.position = cameraPosition
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .testTag(mapPreviewTestTag),
        shape = MtShapes.large,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, MtColors.AccentBlue.copy(alpha = 0.28f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(MtShapes.large),
            contentAlignment = Alignment.Center,
        ) {
            if (mapLoadFailed) {
                LocationMapFallback(location = location)
            } else {
                MaplibreMap(
                    modifier = Modifier.fillMaxSize(),
                    baseStyle = BaseStyle.Uri(mapStyleUrl),
                    cameraState = cameraState,
                    pitchRange = 0f..0f,
                    options = MapOptions(
                        gestureOptions = GestureOptions.AllDisabled,
                        ornamentOptions = OrnamentOptions.OnlyLogo,
                    ),
                    onMapLoadFailed = {
                        mapLoadFailed = true
                    },
                )
                // Non-interactive preview: camera target equals the location, so a centered
                // Compose marker stays pinned to the exact coordinates without a style layer.
                Image(
                    painter = painterResource(id = markerResId),
                    contentDescription = stringResource(id = R.string.ai_transaction_location_marker),
                    modifier = Modifier
                        .size(38.dp)
                        .offset(y = (-18).dp)
                        .testTag(markerTestTag),
                )
            }
        }
    }
}

fun defaultLocationMapStyleUrl(): String {
    val key = BuildConfig.GOONG_MAPTILES_KEY.trim()
    return if (key.isNotBlank()) {
        "$GOONG_MAP_STYLE_BASE_URL?api_key=$key"
    } else {
        FALLBACK_MAP_STYLE_URL
    }
}

@Composable
private fun LocationMapFallback(
    location: LocationMapPreviewUiModel,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.94f))
            .padding(MtSpacing.md),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(MtColors.AccentBlue.copy(alpha = 0.14f), MtShapes.pill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MtColors.AccentBlue,
                    modifier = Modifier.size(19.dp),
                )
            }
            Column(modifier = Modifier.weight(1f, fill = false)) {
                Text(
                    text = stringResource(id = R.string.ai_map_preview_unavailable),
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = location.name ?: location.address.orEmpty(),
                    color = MtColors.TextMuted,
                    style = MtTypography.smallCaption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
