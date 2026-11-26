package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.data.local.text.TextKey
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiHtmlHeading
import com.buildsol.sakhicare.presentation.component.SakhiHtmlText
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingAction
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiFunctionalityRow
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiIconBox
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar
import com.buildsol.sakhicare.presentation.screen.onboarding.component.StaggeredEntrance
import com.buildsol.sakhicare.presentation.theme.OnboardingIconRecord

private data class SakhiFeature(
    @param:DrawableRes val icon: Int,
    val title: String,
    val subtitle: String,
    val useAccent: Boolean = true,
)

@Composable
fun WhatSakhiDoesScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WhatSakhiDoesContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun WhatSakhiDoesContent(
    uiState: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = uiState.texts
    val entranceKey = uiState.currentStep

    val features = remember(t) {
        listOf(
            SakhiFeature(
                R.drawable.ic_drop,
                t[TextKey.Onboarding.ABOUT_FEAT_TRACK].orEmpty(),
                t[TextKey.Onboarding.ABOUT_FEAT_TRACK_SUBTEXT].orEmpty(),
            ),
            SakhiFeature(
                R.drawable.ic_record,
                t[TextKey.Onboarding.ABOUT_FEAT_RECORD].orEmpty(),
                t[TextKey.Onboarding.ABOUT_FEAT_RECORD_SUBTEXT].orEmpty(),
                useAccent = false,
            ),
            SakhiFeature(
                R.drawable.ic_chart,
                t[TextKey.Onboarding.ABOUT_FEAT_PATTERN].orEmpty(),
                t[TextKey.Onboarding.ABOUT_FEAT_PATTERN_SUBTEXT].orEmpty(),
            ),
        )
    }

    // Gentle pulse on the leaf icon — an intro moment for the first screen.
    val leafPulse by rememberInfiniteTransition(label = "leaf_pulse").animateFloat(
        initialValue = 1f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = EaseOutCubic),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "leaf_pulse_value",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        SakhiOnboardingTopBar(
            stepCount = uiState.currentStep.totalSteps,
            currentStep = uiState.currentStep.stepIndex,
            onBackClick = { onAction(OnboardingAction.OnBackClicked) },
        )

        Spacer(Modifier.height(24.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 0) {
            SakhiIconBox(
                icon = painterResource(R.drawable.ic_leaf),
                modifier = Modifier.graphicsLayer { scaleX = leafPulse; scaleY = leafPulse },
            )
        }
        Spacer(Modifier.height(16.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 1) {
            SakhiHtmlHeading(html = t[TextKey.Onboarding.ABOUT_TITLE].orEmpty())
        }
        Spacer(Modifier.height(4.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 2) {
            SakhiHtmlText(
                html = t[TextKey.Onboarding.ABOUT_SUBTITLE].orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(24.dp))
        features.forEachIndexed { index, f ->
            StaggeredEntrance(key = entranceKey, delayIndex = 3 + index) {
                SakhiFunctionalityRow(
                    icon = painterResource(f.icon),
                    title = f.title,
                    subtitle = f.subtitle,
                    iconTint = if (f.useAccent) MaterialTheme.colorScheme.primary
                    else OnboardingIconRecord,
                )
            }
        }

        Spacer(Modifier.fillMaxWidth().weight(1f))

        StaggeredEntrance(key = entranceKey, delayIndex = 6) {
            SakhiButton(
                text = "Continue",
                onClick = { onAction(OnboardingAction.OnContinueClicked) },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(8.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 7) {
            SakhiHtmlText(
                html = t[TextKey.Onboarding.ABOUT_DIAGNOSE_WARNING].orEmpty(),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight(300)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}