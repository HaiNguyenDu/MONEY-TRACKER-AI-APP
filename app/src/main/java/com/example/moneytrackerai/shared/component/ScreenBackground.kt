package com.example.moneytrackerai.shared.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.moneytrackerai.R

enum class BackgroundType {
    DEFAULT, STAR, NEW_DEFAULT, GARISH,DEFAULT_WHITE
}

@Composable
fun ScreenBackground(
    modifier: Modifier = Modifier,
    backgroundType: BackgroundType = BackgroundType.DEFAULT_WHITE,
    content: @Composable () -> Unit,
) {
    val backgroundResource = when (backgroundType) {
        BackgroundType.DEFAULT -> R.drawable.bg_screen_default_old
        BackgroundType.STAR -> R.drawable.bg_screen_star
        BackgroundType.GARISH -> R.drawable.bg_screen
        BackgroundType.NEW_DEFAULT -> R.drawable.bg_screen_default
        BackgroundType.DEFAULT_WHITE -> R.drawable.bg_default_white_purple
    }


    Box(
        modifier = modifier
            .fillMaxSize()
    ) {
        Image(
            painter = painterResource(id = backgroundResource),
            contentDescription = null,
            contentScale = ContentScale.FillBounds,
            modifier = Modifier.matchParentSize()
        )
        content()
    }
}