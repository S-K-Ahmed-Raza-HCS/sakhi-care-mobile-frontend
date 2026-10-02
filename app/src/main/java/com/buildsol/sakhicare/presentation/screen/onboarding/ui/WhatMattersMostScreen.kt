package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.data.local.text.TextKey
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiHtmlHeading
import com.buildsol.sakhicare.presentation.component.SakhiHtmlText
import com.buildsol.sakhicare.presentation.component.SakhiText
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingAction
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingEvent
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingGoal
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiToggleOptionCard
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar

@Composable
fun WhatMattersMostScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WhatMattersMostContent(uiState = uiState, onAction = viewModel::onAction, modifier = modifier)
}

@Composable
private fun WhatMattersMostContent(
    uiState: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = uiState.texts
    val selected = uiState.selectedGoals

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
        SakhiHtmlHeading(html = t[TextKey.Onboarding.SAKHI_FEATURE_TITLE].orEmpty())
        Spacer(Modifier.height(4.dp))
        SakhiHtmlText(
            html = t[TextKey.Onboarding.SAKHI_FEATURE_SUBTITLE].orEmpty(),
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SakhiToggleOptionCard(
                icon = painterResource(R.drawable.ic_drop_filled),
                title = t[TextKey.Onboarding.SAKHI_FEATURE_TRACKING_PERIOD_FEAT].orEmpty(),
                iconTint = Color(0xFF3B82F6),
                selected = OnboardingGoal.TrackPeriod in selected,
                onClick = { onAction(OnboardingAction.OnGoalToggled(OnboardingGoal.TrackPeriod)) },
                modifier = Modifier.weight(1f),
            )
            SakhiToggleOptionCard(
                icon = painterResource(R.drawable.ic_mood),
                title = "Understand my mood",
                iconTint = Color(0xFFF97316),
                selected = OnboardingGoal.UnderstandMood in selected,
                onClick = { onAction(OnboardingAction.OnGoalToggled(OnboardingGoal.UnderstandMood)) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            SakhiToggleOptionCard(
                icon = painterResource(R.drawable.ic_chart),
                title = t[TextKey.Onboarding.SAKHI_FEATURE_LOG_HEALTH_FEAT].orEmpty(),
                iconTint = Color(0xFF22C55E),
                selected = OnboardingGoal.LogHealthMetrics in selected,
                onClick = { onAction(OnboardingAction.OnGoalToggled(OnboardingGoal.LogHealthMetrics)) },
                modifier = Modifier.weight(1f),
            )
            SakhiToggleOptionCard(
                icon = painterResource(R.drawable.ic_stethoscope),
                title = t[TextKey.Onboarding.SAKHI_FEATURE_DOCTOR_VISIT_FEAT].orEmpty(),
                iconTint = Color(0xFF3B82F6),
                selected = OnboardingGoal.PrepareForDoctorVisit in selected,
                onClick = { onAction(OnboardingAction.OnGoalToggled(OnboardingGoal.PrepareForDoctorVisit)) },
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.weight(1f))

        SakhiButton(
            text = "Continue",
            onClick = { onAction(OnboardingAction.OnContinueClicked) },
            enabled = selected.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(8.dp))
        SakhiText(
            text = "You can pick more than one goal anytime from settings.",
            style = MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}