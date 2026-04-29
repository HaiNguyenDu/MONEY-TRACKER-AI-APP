package com.example.moneytrackerai.shared.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.visible
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
fun CoinyBottomNavigationBar(
    selectedRoute: String?,
    onHomeClick: () -> Unit,
    onWalletClick: () -> Unit,
    onTransactionsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onAiChatClick: () -> Unit,
    homeContentDescription: String,
    walletContentDescription: String,
    transactionsContentDescription: String,
    profileContentDescription: String,
    aiChatContentDescription: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = MtShapes.pill,
                    ambientColor = MtColors.Primary.copy(alpha = 0.22f),
                    spotColor = MtColors.SecondaryAccent.copy(alpha = 0.16f),
                ),
            shape = MtShapes.pill,
            color = MtColors.SurfaceCardAlt.copy(alpha = 0.96f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.72f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MtSpacing.md),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomNavIconButton(
                    selected = selectedRoute == HomeRoute,
                    iconRes = R.drawable.ic_nav_home,
                    contentDescription = homeContentDescription,
                    onClick = onHomeClick,
                )
                BottomNavIconButton(
                    selected = selectedRoute == WalletRoute,
                    iconRes = R.drawable.ic_nav_wallet,
                    contentDescription = walletContentDescription,
                    onClick = onWalletClick,
                )
                Spacer(modifier = Modifier.width(64.dp))
                BottomNavIconButton(
                    selected = selectedRoute == TransactionsRoute,
                    iconRes = R.drawable.ic_nav_activity,
                    contentDescription = transactionsContentDescription,
                    onClick = onTransactionsClick,
                )
                BottomNavIconButton(
                    selected = selectedRoute == ProfileRoute,
                    iconRes = R.drawable.ic_nav_profile,
                    contentDescription = profileContentDescription,
                    onClick = onProfileClick,
                )
            }
        }

        AiChatButton(
            contentDescription = aiChatContentDescription,
            onClick = onAiChatClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .offset(y = 2.dp),
        )
    }
}

@Composable
private fun BottomNavIconButton(
    selected: Boolean,
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val iconAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0.68f,
        animationSpec = tween(durationMillis = 180),
        label = "bottomNavIconAlpha",
    )

    val indicatorScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0.6f,
        animationSpec = tween(durationMillis = 180),
        label = "bottomNavIndicatorScale",
    )

    Box(
        modifier = Modifier
            .width(54.dp)
            .height(68.dp),
        contentAlignment = Alignment.Center,
    ) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .align(Alignment.Center)
                .size(54.dp),
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                tint = if (selected) {
                    MtColors.TextPrimary
                } else {
                    MtColors.TextSecondary.copy(alpha = iconAlpha)
                },
                modifier = Modifier.size(24.dp),
            )
        }

        AnimatedVisibility(
            visible = selected,
            enter = fadeIn(animationSpec = tween(400)),
            exit = fadeOut(animationSpec = tween(250)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-6).dp),
        ) {
            Box(
                modifier = Modifier
                    .width(28.dp)
                    .height(4.dp)
                    .scale(scaleX = indicatorScale, scaleY = 1f)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                MtColors.SecondaryAccent,
                                MtColors.Primary,
                            ),
                        ),
                        shape = RoundedCornerShape(8.dp),
                    )
            )
        }
    }
}

@Composable
private fun AiChatButton(
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "aiChatButtonScale",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .size(64.dp)
            .scale(scale)
            .shadow(
                elevation = 20.dp,
                shape = MtShapes.pill,
                ambientColor = MtColors.Primary.copy(alpha = 0.4f),
                spotColor = MtColors.SecondaryAccent.copy(alpha = 0.28f),
            ),
        shape = MtShapes.pill,
        color = Color.Transparent,
        interactionSource = interactionSource,
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            MtColors.Primary,
                            MtColors.SecondaryAccent.copy(alpha = 0.92f),
                        )
                    )
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_nav_ai_chat),
                contentDescription = contentDescription,
                tint = MtColors.White,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

private const val HomeRoute = "home"
private const val WalletRoute = "wallet"
private const val TransactionsRoute = "transactions"
private const val ProfileRoute = "profile"
