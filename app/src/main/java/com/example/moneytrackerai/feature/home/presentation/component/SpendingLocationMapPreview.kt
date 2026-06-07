package com.example.moneytrackerai.feature.home.presentation.component

import android.view.MotionEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.home.presentation.HomeMapCenterUiModel
import com.example.moneytrackerai.feature.home.presentation.HomeMapTransactionUiModel
import com.example.moneytrackerai.shared.component.location.defaultLocationMapStyleUrl
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.rememberCameraState
import org.maplibre.compose.map.MapOptions
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.OrnamentOptions
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.ClickResult
import org.maplibre.spatialk.geojson.Position

@Composable
fun SpendingLocationMapPreview(
    transactions: List<HomeMapTransactionUiModel>,
    mapCenter: HomeMapCenterUiModel,
    onTransactionClick: (String) -> Unit,
    onMapGestureActiveChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedTransactionId by remember(transactions) { mutableStateOf<String?>(null) }
    val selectedTransaction = transactions.firstOrNull { it.id == selectedTransactionId }

    val parentView = LocalView.current
    val currentOnMapGestureActiveChange by rememberUpdatedState(onMapGestureActiveChange)

    val centerPosition = remember(mapCenter.latitude, mapCenter.longitude) {
        Position(longitude = mapCenter.longitude, latitude = mapCenter.latitude)
    }
    val cameraState = rememberCameraState(
        firstPosition = CameraPosition(
            target = centerPosition,
            zoom = 12.0,
            padding = PaddingValues(0.dp),
        )
    )

    LaunchedEffect(centerPosition) {
        cameraState.position = cameraState.position.copy(target = centerPosition)
    }

    // Cơ chế đóng mở khóa scroll cho View cha bảo mật và chuẩn xác hơn
    fun setParentScrollIntercept(disallow: Boolean) {
        parentView.parent?.requestDisallowInterceptTouchEvent(disallow)
        currentOnMapGestureActiveChange(disallow)
    }

    DisposableEffect(Unit) {
        onDispose {
            setParentScrollIntercept(false)
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        HomeSectionHeader(title = stringResource(id = R.string.home_spending_locations))

        Surface(
            modifier = Modifier
                .padding(horizontal = MtSpacing.xl)
                .fillMaxWidth()
                .height(400.dp),
            shape = MtShapes.card,
            color = MtColors.SurfaceCard.copy(alpha = 0.70f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.42f)),
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    // FIX CHÍ MẠNG: Thay thế toàn bộ hệ thống chặn cũ bằng luồng Pointer chuẩn của Compose
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                // Sử dụng PointerEventPass.Initial để "đón đầu" event trước khi đổ vào Native View
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                // Kiểm tra xem còn ngón tay nào đang chạm trên vùng Map hay không
                                val isAnyPointerPressed = event.changes.any { it.pressed }

                                // Nếu đang chạm -> Khóa scroll cha để ưu tiên Map di chuyển/zoom
                                // Nếu đã nhả hết tay -> Mở khóa ngay lập tức để trả lại quyền cuộn trang cho cha
                                setParentScrollIntercept(isAnyPointerPressed)
                            }
                        }
                    },
            ) {
                MaplibreMap(
                    modifier = Modifier.fillMaxSize(),
                    baseStyle = BaseStyle.Uri(defaultLocationMapStyleUrl()),
                    cameraState = cameraState,
                    options = MapOptions(
                        ornamentOptions = OrnamentOptions.OnlyLogo,
                    ),
                    onMapClick = { _, _ ->
                        selectedTransactionId = null
                        ClickResult.Pass
                    },
                )

                val projection = cameraState.projection
                val cameraPosition = cameraState.position
                val isMoving = cameraState.isCameraMoving

                if (projection != null) {
                    val currentOffset = remember(
                        projection,
                        cameraPosition,
                        isMoving,
                        mapCenter.latitude,
                        mapCenter.longitude
                    ) {
                        projection.screenLocationFromPosition(centerPosition)
                    }

                    CurrentLocationDot(
                        modifier = Modifier.offset(
                            x = currentOffset.x - 12.dp,
                            y = currentOffset.y - 12.dp,
                        )
                    )

                    transactions.forEach { transaction ->
                        val offset = remember(
                            projection,
                            cameraPosition,
                            isMoving,
                            transaction.id,
                            transaction.latitude,
                            transaction.longitude
                        ) {
                            projection.screenLocationFromPosition(
                                Position(
                                    longitude = transaction.longitude,
                                    latitude = transaction.latitude
                                )
                            )
                        }

                        val isMarkerVisible = isInsideMapViewport(
                            x = offset.x,
                            y = offset.y,
                            maxWidth = maxWidth,
                            maxHeight = maxHeight,
                        )

                        if (!isMarkerVisible) return@forEach

                        TransactionAmountMarker(
                            transaction = transaction,
                            selected = transaction.id == selectedTransactionId,
                            onClick = { selectedTransactionId = transaction.id },
                            modifier = Modifier.offset(
                                x = (offset.x - MarkerHorizontalAnchor).coerceIn(
                                    MarkerEdgePadding,
                                    maxWidth - MarkerMaxWidth - MarkerEdgePadding
                                ),
                                y = (offset.y - MarkerVerticalAnchor).coerceIn(
                                    MarkerEdgePadding,
                                    maxHeight - MarkerHeight - MarkerEdgePadding
                                ),
                            ),
                        )
                    }

                    selectedTransaction?.let { transaction ->
                        TransactionMapPopup(
                            transaction = transaction,
                            onClick = { onTransactionClick(transaction.id) },
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = MtSpacing.md),
                        )
                    }
                }

                if (transactions.isEmpty()) {
                    EmptyMapOverlay(
                        text = stringResource(id = R.string.home_no_transaction_locations),
                        modifier = Modifier.align(Alignment.BottomCenter),
                    )
                }
            }
        }
    }
}

private fun isInsideMapViewport(x: Dp, y: Dp, maxWidth: Dp, maxHeight: Dp): Boolean {
    return x >= 0.dp && x <= maxWidth && y >= 0.dp && y <= maxHeight
}

@Composable
private fun TransactionAmountMarker(
    transaction: HomeMapTransactionUiModel,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (transaction.isIncome) MtColors.Success else MtColors.Danger
    Column(
        modifier = modifier
            .width(MarkerMaxWidth)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(
            shape = MtShapes.pill,
            color = MtColors.SurfaceCardAlt.copy(alpha = 0.94f),
            border = BorderStroke(
                width = if (selected) 1.5.dp else 1.dp,
                color = color.copy(alpha = if (selected) 0.98f else 0.76f),
            ),
        ) {
            Text(
                text = transaction.amountText,
                modifier = Modifier.padding(horizontal = MtSpacing.xs, vertical = 2.dp),
                color = color,
                style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        MarkerTail(color = color)
    }
}

@Composable
private fun MarkerTail(
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .offset(y = (-1).dp)
            .size(width = 12.dp, height = 8.dp),
    ) {
        val path = Path().apply {
            moveTo(size.width / 2f, size.height)
            lineTo(0f, 0f)
            lineTo(size.width, 0f)
            close()
        }
        drawPath(path = path, color = color.copy(alpha = 0.88f))
    }
}

private val MarkerEdgePadding = 8.dp
private val MarkerMaxWidth = 104.dp
private val MarkerHeight = 34.dp
private val MarkerHorizontalAnchor = MarkerMaxWidth / 2
private val MarkerVerticalAnchor = MarkerHeight

@Composable
private fun TransactionMapPopup(
    transaction: HomeMapTransactionUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = if (transaction.isIncome) MtColors.Success else MtColors.Danger
    Surface(
        modifier = modifier
            .widthIn(max = 280.dp)
            .clickable(onClick = onClick),
        shape = MtShapes.large,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.96f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.72f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs),
        ) {
            Text(
                text = transaction.title,
                color = MtColors.TextPrimary,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = transaction.dateText,
                color = MtColors.TextMuted,
                style = MtTypography.smallCaption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = transaction.typeText,
                    color = color,
                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = transaction.amountText,
                    color = color,
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun CurrentLocationDot(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(MtShapes.pill)
            .background(MtColors.AccentBlue.copy(alpha = 0.20f)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(13.dp)
                .clip(MtShapes.pill)
                .background(MtColors.AccentBlue),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.MyLocation,
                contentDescription = null,
                tint = MtColors.White,
                modifier = Modifier.size(8.dp),
            )
        }
    }
}

@Composable
private fun EmptyMapOverlay(
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.padding(MtSpacing.md),
        shape = MtShapes.pill,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.32f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
            color = MtColors.TextSecondary,
            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}