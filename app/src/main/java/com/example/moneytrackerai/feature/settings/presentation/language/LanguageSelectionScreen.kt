package com.example.moneytrackerai.feature.settings.presentation.language

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.model.AppLanguage
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton

@Composable
fun LanguageSelectionScreen(
    uiState: LanguageSelectionUiState,
    onEvent: (LanguageSelectionUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(LanguageSelectionBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MtSpacing.xl)
                .padding(top = MtSpacing.xl, bottom = MtSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(MtSpacing.md))
            AnimatedVisibility(
                visible = true,
                enter = fadeIn(tween(260)) + slideInVertically(tween(300)) { it / 8 },
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_logo),
                        contentDescription = stringResource(id = R.string.app_logo_content_description),
                        modifier = Modifier
                            .fillMaxWidth(0.58f)
                            .height(92.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(MtColors.Primary.copy(alpha = 0.18f))
                            .border(1.dp, MtColors.Primary.copy(alpha = 0.34f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Language,
                            contentDescription = null,
                            tint = MtColors.TextPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                    ) {
                        Text(
                            text = stringResource(id = R.string.choose_language_title),
                            color = MtColors.TextPrimary,
                            style = MtTypography.heading1,
                            textAlign = TextAlign.Center,
                        )
                        Text(
                            text = stringResource(id = R.string.choose_language_subtitle),
                            color = MtColors.TextSecondary,
                            style = MtTypography.bodyMedium,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(MtSpacing.xxl))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                LanguageSelectionCard(
                    initials = "EN",
                    title = stringResource(id = R.string.language_english),
                    subtitle = stringResource(id = R.string.profile_language_english_subtitle),
                    selected = uiState.selectedLanguage == AppLanguage.English,
                    onClick = {
                        onEvent(LanguageSelectionUiEvent.OnLanguageSelected(AppLanguage.English))
                    },
                )
                LanguageSelectionCard(
                    initials = "VI",
                    title = stringResource(id = R.string.language_vietnamese),
                    subtitle = stringResource(id = R.string.profile_language_vietnamese_subtitle),
                    selected = uiState.selectedLanguage == AppLanguage.Vietnamese,
                    onClick = {
                        onEvent(LanguageSelectionUiEvent.OnLanguageSelected(AppLanguage.Vietnamese))
                    },
                )
            }

            AnimatedVisibility(
                visible = uiState.errorMessage != null,
                enter = fadeIn(tween(180)),
            ) {
                Text(
                    text = uiState.errorMessage?.let { stringResource(id = it.stringResId) }.orEmpty(),
                    color = MtColors.Danger,
                    style = MtTypography.caption,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = MtSpacing.md),
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.weight(1f, fill = true))
            MtPrimaryButton(
                text = stringResource(id = R.string.common_continue),
                onClick = { onEvent(LanguageSelectionUiEvent.OnContinueClick) },
                isLoading = uiState.isSaving,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = MtSpacing.xxl),
                contentPadding = PaddingValues(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
            )
        }
    }
}

@Composable
private fun LanguageSelectionCard(
    initials: String,
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
) {
    val selectedAlpha by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = tween(180),
        label = "languageSelectionAlpha",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(
                if (selected) {
                    MtColors.Primary.copy(alpha = 0.18f)
                } else {
                    MtColors.SurfaceCardAlt.copy(alpha = 0.86f)
                }
            )
            .border(
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) MtColors.Primary else MtColors.Stroke.copy(alpha = 0.7f),
                ),
                shape = MtShapes.card,
            )
            .clickable(onClick = onClick)
            .padding(MtSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(MtShapes.large)
                .background(
                    if (selected) MtColors.Primary.copy(alpha = 0.26f) else MtColors.SurfaceCard
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                color = MtColors.TextPrimary,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = title,
                color = MtColors.TextPrimary,
                style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = MtColors.TextSecondary,
                style = MtTypography.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier
                .size(28.dp)
                .alpha(selectedAlpha)
                .clip(CircleShape)
                .background(MtColors.Primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = MtColors.TextPrimary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private val LanguageSelectionBackground = Brush.verticalGradient(
    colors = listOf(
        MtColors.Background,
        MtColors.SurfaceCardAlt,
        MtColors.Background,
    ),
)
