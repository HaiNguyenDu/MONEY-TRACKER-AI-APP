package com.example.moneytrackerai.feature.splash.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.example.moneytrackerai.BuildConfig
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    versionName: String = BuildConfig.VERSION_NAME,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MtColors.Background),
    ) {
        Image(
            painter = painterResource(id = R.drawable.bg_screen),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = MtSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_mascot_scan_bill),
                contentDescription = stringResource(R.string.cd_ai_bill_scanning_mascot),
                modifier = Modifier.size(SplashMascotSize),
                contentScale = ContentScale.Fit,
            )

            Spacer(modifier = Modifier.height(MtSpacing.xxl))

            Text(
                text = stringResource(R.string.app_name),
                modifier = Modifier.fillMaxWidth(),
                style = MtTypography.displayLarge.copy(color = MtColors.TextPrimary),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(MtSpacing.sm))

            Text(
                text = stringResource(R.string.splash_tagline),
                modifier = Modifier.fillMaxWidth(),
                style = MtTypography.bodyMedium.copy(
                    color = MtColors.TextSecondary,
                    fontWeight = FontWeight.Medium,
                ),
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(MtSpacing.xl))

            SplashLoadingAnimation()
        }

        Text(
            text = stringResource(R.string.version_format, versionName),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = MtSpacing.xxl),
            style = MtTypography.smallCaption.copy(
                color = MtColors.TextMuted,
                fontWeight = FontWeight.Bold,
            ),
        )
    }
}

@Composable
private fun SplashLoadingAnimation(
    modifier: Modifier = Modifier,
) {
    val loadingDescription = stringResource(R.string.common_loading)
    val composition by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.anim_loading_splash))
    val progress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever,
    )

    LottieAnimation(
        composition = composition,
        progress = { progress },
        modifier = modifier
            .size(SplashLoadingSize)
            .semantics { contentDescription = loadingDescription },
    )
}

private val SplashMascotSize = 240.dp
private val SplashLoadingSize = 60.dp

@Preview(showBackground = true)
@Composable
fun SplashDemo(){
    SplashScreen()
}