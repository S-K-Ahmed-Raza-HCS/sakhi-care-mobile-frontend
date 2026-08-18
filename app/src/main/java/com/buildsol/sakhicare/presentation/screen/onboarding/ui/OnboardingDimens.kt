package com.buildsol.sakhicare.presentation.onboarding

import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween

/**
 * Single source of truth for spacing / sizing across the onboarding flow.
 * Nothing here is screen-specific — if a value is only used once, it can stay
 * a local literal; anything reused across two or more composables belongs here.
 */
object OnboardingDimens {
    // Layout
    val ScreenPaddingHorizontal = 12.dp
    val ScreenPaddingVertical = 15.dp

    // Spacing scale
    val SpacingXs = 6.dp
    val SpacingSm = 10.dp
    val SpacingMd = 14.dp
    val SpacingLg = 24.dp
    val SpacingXl = 34.dp
    val SpacingXxl = 44.dp

    // Component sizing
    val CardSpacing = 12.dp
    val CardPaddingHorizontal = 20.dp
    val CardPaddingVertical = 17.dp
    val RadioCardPaddingVertical = 19.dp

    val ButtonHeight = 64.dp

    val HeroIconCircleSize = 150.dp
    val HeroIconSize = 72.dp

    val SelectionIconSize = 28.dp
    val RadioIconSize = 28.dp // matches SelectionIconSize so icon weight feels consistent across both card types
    val RadioSlotWidth = 42.dp
    val RadioCircleSize = 28.dp
    val RadioDotSize = 14.dp

    val ProgressBarHeight = 5.dp
    val TopBarItemSpacing = 12.dp

    // Motion
    const val PageTransitionDurationMs = 350
    const val SelectionTransitionDurationMs = 220
    const val TopBarFadeDurationMs = 180
    const val PressedScale = 0.97f
    const val DisabledContentAlpha = 0.55f

    val PageTransitionSpec = tween<Float>(
        durationMillis = PageTransitionDurationMs,
        easing = FastOutSlowInEasing,
    )

    val PressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    val ProgressSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessLow,
    )

    val DotPopSpring = spring<Float>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMedium,
    )

    val ColorTween = tween<androidx.compose.ui.graphics.Color>(
        durationMillis = SelectionTransitionDurationMs,
    )
}