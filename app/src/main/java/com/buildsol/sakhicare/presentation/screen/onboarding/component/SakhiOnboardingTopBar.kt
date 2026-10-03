package com.buildsol.sakhicare.presentation.screen.onboarding.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
    stepCount: Int = 4,
    currentStep: Int = 1,
    onBackClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().height(IconSize.small),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedVisibility(
            visible = currentStep > 1,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.8f, animationSpec = tween(200)),
            exit = fadeOut(tween(200)) + scaleOut(targetScale = 0.8f, animationSpec = tween(200)),
            modifier = Modifier.align(Alignment.CenterStart),
        ) {
            SakhiIconButton(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = "Back",
                onClick = onBackClick,
                modifier = Modifier.size(IconSize.small),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(0.35f),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            repeat(stepCount) { index ->
                val isDone = index < currentStep
                val color by animateColorAsState(
                    targetValue = MaterialTheme.colorScheme.primary.copy(alpha = if (isDone) 1f else 0.15f),
                    animationSpec = tween(durationMillis = 300),
                    label = "step_bar_color",
                )
                Spacer(
                    Modifier
                        .weight(1f)
                        .height(4.dp)
                        .background(color, RoundedCornerShape(2.dp)),
                )
            }
        }
    }
}