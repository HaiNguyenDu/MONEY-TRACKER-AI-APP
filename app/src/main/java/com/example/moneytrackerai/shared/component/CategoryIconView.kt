package com.example.moneytrackerai.shared.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.model.CategoryIcon

@Composable
fun CategoryIconView(
    iconKey: String?,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    size: Dp = 44.dp,
    backgroundColor: Color? = null,
    accentColor: Color? = null,
    useOriginalIconColors: Boolean = true,
    contentDescription: String? = null,
) {
    CategoryIconView(
        icon = CategoryIcon.fromKey(iconKey),
        modifier = modifier,
        selected = selected,
        size = size,
        backgroundColor = backgroundColor,
        accentColor = accentColor,
        useOriginalIconColors = useOriginalIconColors,
        contentDescription = contentDescription,
    )
}

@Composable
fun CategoryIconView(
    icon: CategoryIcon,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    size: Dp = 44.dp,
    backgroundColor: Color? = null,
    accentColor: Color? = null,
    useOriginalIconColors: Boolean = true,
    contentDescription: String? = null,
) {
    val animatedScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        label = "categoryIconScale",
    )
    val containerColor by animateColorAsState(
        targetValue = backgroundColor
            ?: if (selected) MtColors.Primary.copy(alpha = 0.24f) else MtColors.SurfaceCardAlt,
        label = "categoryIconContainerColor",
    )
    val animatedIconTint by animateColorAsState(
        targetValue = accentColor ?: if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
        label = "categoryIconTint",
    )
    val iconTint = if (useOriginalIconColors) Color.Unspecified else animatedIconTint
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            accentColor ?: MtColors.Primary
        } else {
            MtColors.Stroke.copy(alpha = 0.62f)
        },
        label = "categoryIconBorderColor",
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = animatedScale
                scaleY = animatedScale
            }
            .clip(MtShapes.pill)
            .background(containerColor)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = MtShapes.pill,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = icon.drawableRes),
            contentDescription = contentDescription ?: stringResource(id = icon.labelRes),
            tint = iconTint,
            modifier = Modifier.size(size * 0.50f),
        )
    }
}
