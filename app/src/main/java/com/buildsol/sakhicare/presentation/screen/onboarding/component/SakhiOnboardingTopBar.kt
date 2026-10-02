package com.buildsol.sakhicare.presentation.screen.onboarding.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.SakhiIconButton
import com.buildsol.sakhicare.presentation.theme.IconSize

@Composable
@Preview
fun SakhiOnboardingTopBar(
    stepCount: Int = 1,
    currentStep: Int = 5,
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Progress fill animates smoothly as the step changes.
    val progress by animateFloatAsState(
        targetValue = currentStep.coerceAtLeast(1) / stepCount.toFloat(),
        animationSpec = tween(380, easing = EaseOutCubic),
        label = "onboarding_progress",
    )

    // Back button visibility: 1f when step > 1, 0f otherwise
    val showBackAlpha by animateFloatAsState(
        targetValue = if (currentStep > 1) 1f else 0f,
        animationSpec = tween(220),
        label = "onboarding_back",
    )

    Box(
        modifier = modifier.fillMaxWidth().size(IconSize.small),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = showBackAlpha > 0.5f,
            enter = slideInHorizontally(initialOffsetX = { -it / 4 }) + fadeIn(tween(220)),
            exit = slideOutHorizontally(targetOffsetX = { -it / 4 }) + fadeOut(tween(220)),
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            SakhiIconButton(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = "Back",
                onClick = onBackClick,
                modifier = Modifier.size(IconSize.small),
            )
        }

        // Track + animated fill.
        Box(
            modifier = Modifier
                .fillMaxWidth(0.35f)
                .height(4.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                        RoundedCornerShape(2.dp),
                    ),
            )
            Spacer(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(4.dp)
                    .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp)),
            )
        }
    }
}