package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.onboarding.OnboardingDimens
import com.buildsol.sakhicare.presentation.theme.Border
import com.buildsol.sakhicare.presentation.theme.BlossomPink
import com.buildsol.sakhicare.presentation.theme.DeepRose
import com.buildsol.sakhicare.presentation.theme.RosePink
import com.buildsol.sakhicare.presentation.theme.SurfaceVariant
import com.buildsol.sakhicare.presentation.theme.TextHint
import com.buildsol.sakhicare.presentation.theme.TextPrimary
import com.buildsol.sakhicare.presentation.theme.TextSecondary

@Composable
fun OnboardingTopBar(
    currentPage: Int,
    pageCount: Int,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // The first page has nowhere to go back to, so fade the affordance out
        // instead of hard-hiding it — keeps the top bar height stable.
        AnimatedVisibility(
            visible = currentPage > 0,
            enter = fadeIn(tween(OnboardingDimens.TopBarFadeDurationMs)) + scaleIn(),
            exit = fadeOut(tween(OnboardingDimens.TopBarFadeDurationMs)) + scaleOut(),
        ) {
            Text(
                text = "‹",
                style = MaterialTheme.typography.displayMedium,
                color = TextPrimary,
                modifier = Modifier
                    .clickable(onClick = onBack)
                    .padding(horizontal = 8.dp),
            )
        }

        Spacer(Modifier.width(OnboardingDimens.TopBarItemSpacing))

        ProgressBar(
            currentPage = currentPage,
            pageCount = pageCount,
            modifier = Modifier.weight(1f),
        )

        Spacer(Modifier.width(OnboardingDimens.TopBarItemSpacing))

        Text(
            text = "Skip",
            style = MaterialTheme.typography.bodyLarge,
            color = TextHint,
            modifier = Modifier.clickable(onClick = onSkip),
        )
    }
}

@Composable
fun ProgressBar(
    currentPage: Int,
    pageCount: Int,
    modifier: Modifier = Modifier,
) {
    val targetProgress = if (pageCount <= 1) 1f
    else ((currentPage + 1).toFloat() / pageCount).coerceIn(0f, 1f)

    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = OnboardingDimens.ProgressSpring,
        label = "onboardingProgress",
    )

    Box(
        modifier = modifier
            .height(OnboardingDimens.ProgressBarHeight)
            .clip(CircleShape)
            .background(SurfaceVariant),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedProgress)
                .height(OnboardingDimens.ProgressBarHeight)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(RosePink, DeepRose)
                    )
                ),
        )
    }
}

@Composable
fun PrimaryButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) OnboardingDimens.PressedScale else 1f,
        animationSpec = OnboardingDimens.PressSpring,
        label = "buttonScale",
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (enabled) 1f else OnboardingDimens.DisabledContentAlpha,
        animationSpec = tween(OnboardingDimens.SelectionTransitionDurationMs),
        label = "buttonAlpha",
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(OnboardingDimens.ButtonHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = contentAlpha
            }
            .clip(CircleShape)
            .background(Brush.horizontalGradient(listOf(RosePink, DeepRose)))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White,
        )
    }
}

@Composable
fun SelectionCard(
    icon: Painter,
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) OnboardingDimens.PressedScale else 1f,
        animationSpec = OnboardingDimens.PressSpring,
        label = "cardScale",
    )
    val background by animateColorAsState(
        targetValue = if (selected) DeepRose else SurfaceVariant,
        animationSpec = OnboardingDimens.ColorTween,
        label = "cardBackground",
    )
    val titleColor by animateColorAsState(
        targetValue = if (selected) Color.White else TextPrimary,
        animationSpec = OnboardingDimens.ColorTween,
        label = "cardTitleColor",
    )
    val bodyColor by animateColorAsState(
        targetValue = if (selected) Color.White.copy(alpha = .9f) else TextSecondary,
        animationSpec = OnboardingDimens.ColorTween,
        label = "cardBodyColor",
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) Color.White else DeepRose,
        animationSpec = OnboardingDimens.ColorTween,
        label = "cardIconColor",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(MaterialTheme.shapes.large)
            .background(background)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            )
            .padding(
                horizontal = OnboardingDimens.CardPaddingHorizontal,
                vertical = OnboardingDimens.CardPaddingVertical,
            ),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(OnboardingDimens.SelectionIconSize),
            )

            Spacer(Modifier.width(OnboardingDimens.SpacingSm))

            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                )

                Spacer(Modifier.height(OnboardingDimens.SpacingXs))

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = bodyColor,
                )
            }
        }
    }
}

@Composable
fun RadioSelectionCard(
    icon: Painter,
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) DeepRose else Border,
        animationSpec = OnboardingDimens.ColorTween,
        label = "radioBorderColor",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (selected) 1f else 0f,
        animationSpec = OnboardingDimens.DotPopSpring,
        label = "radioDotScale",
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(SurfaceVariant)
            .clickable(onClick = onClick)
            .padding(
                horizontal = OnboardingDimens.CardPaddingHorizontal,
                vertical = OnboardingDimens.RadioCardPaddingVertical,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painter = icon,
            contentDescription = null,
            tint = if (selected) DeepRose else TextSecondary,
            modifier = Modifier
                .width(OnboardingDimens.RadioSlotWidth)
                .size(OnboardingDimens.RadioIconSize),
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f),
        )

        Box(
            modifier = Modifier
                .size(OnboardingDimens.RadioCircleSize)
                .border(2.dp, borderColor, CircleShape)
                .padding(5.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(OnboardingDimens.RadioDotSize)
                    .graphicsLayer {
                        scaleX = dotScale
                        scaleY = dotScale
                    }
                    .clip(CircleShape)
                    .background(DeepRose)
            )
        }
    }
}

@Composable
fun DecorativePinkBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFFF8C5D8),
                        Color(0xFFF4B0CB),
                        Color(0xFFEFA0C0),
                    )
                )
            ),
    ) {
        Box(
            modifier = Modifier
                .size(260.dp)
                .align(Alignment.TopStart)
                .offset(x = (-120).dp, y = (-100).dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            DeepRose.copy(alpha = .40f),
                            RosePink.copy(alpha = .08f),
                            Color.Transparent,
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .size(330.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 120.dp, y = 100.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        listOf(
                            BlossomPink.copy(alpha = .75f),
                            RosePink.copy(alpha = .20f),
                            Color.Transparent,
                        )
                    )
                )
        )

        content()
    }
}
