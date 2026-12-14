package com.sakhicare.app.presentation.screen.onboarding.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sakhicare.app.R
import com.sakhicare.app.data.local.text.TextKey
import com.sakhicare.app.presentation.component.SakhiButton
import com.sakhicare.app.presentation.component.SakhiHtmlHeading
import com.sakhicare.app.presentation.component.SakhiHtmlText
import com.sakhicare.app.presentation.component.SakhiText
import com.sakhicare.app.presentation.screen.onboarding.OnboardingAction
import com.sakhicare.app.presentation.screen.onboarding.OnboardingGoal
import com.sakhicare.app.presentation.screen.onboarding.OnboardingUiState
import com.sakhicare.app.presentation.screen.onboarding.OnboardingViewModel
import com.sakhicare.app.presentation.screen.onboarding.component.SakhiToggleOptionCard
import com.sakhicare.app.presentation.screen.onboarding.component.SakhiOnboardingTopBar
import com.sakhicare.app.presentation.screen.onboarding.component.StaggeredEntrance
import com.sakhicare.app.presentation.theme.OnboardingIconTrackPeriod
import com.sakhicare.app.presentation.theme.OnboardingIconMood
import com.sakhicare.app.presentation.theme.OnboardingIconLogHealth
import com.sakhicare.app.presentation.theme.OnboardingIconDoctorVisit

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
    val entranceKey = uiState.currentStep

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
            SakhiHtmlHeading(html = t[TextKey.Onboarding.SAKHI_FEATURE_TITLE].orEmpty())
        }
        Spacer(Modifier.height(4.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 1) {
            SakhiHtmlText(
                html = t[TextKey.Onboarding.SAKHI_FEATURE_SUBTITLE].orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(24.dp))
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StaggeredEntrance(key = entranceKey, delayIndex = 2, modifier = Modifier.weight(1f)) {
                SakhiToggleOptionCard(
                    icon = painterResource(R.drawable.ic_drop_filled),
                    title = t[TextKey.Onboarding.SAKHI_FEATURE_TRACKING_PERIOD_FEAT].orEmpty(),
                    iconTint = OnboardingIconTrackPeriod,
                    selected = OnboardingGoal.TrackPeriod in selected,
                    onClick = { onAction(OnboardingAction.OnGoalToggled(OnboardingGoal.TrackPeriod)) },
                )
            }
            StaggeredEntrance(key = entranceKey, delayIndex = 3, modifier = Modifier.weight(1f)) {
                SakhiToggleOptionCard(
                    icon = painterResource(R.drawable.ic_mood),
                    title = "Understand my mood",
                    iconTint = OnboardingIconMood,
                    selected = OnboardingGoal.UnderstandMood in selected,
                    onClick = { onAction(OnboardingAction.OnGoalToggled(OnboardingGoal.UnderstandMood)) },
                )
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StaggeredEntrance(key = entranceKey, delayIndex = 4, modifier = Modifier.weight(1f)) {
                SakhiToggleOptionCard(
                    icon = painterResource(R.drawable.ic_chart),
                    title = t[TextKey.Onboarding.SAKHI_FEATURE_LOG_HEALTH_FEAT].orEmpty(),
                    iconTint = OnboardingIconLogHealth,
                    selected = OnboardingGoal.LogHealthMetrics in selected,
                    onClick = { onAction(OnboardingAction.OnGoalToggled(OnboardingGoal.LogHealthMetrics)) },
                )
            }
            StaggeredEntrance(key = entranceKey, delayIndex = 5, modifier = Modifier.weight(1f)) {
                SakhiToggleOptionCard(
                    icon = painterResource(R.drawable.ic_stethoscope),
                    title = t[TextKey.Onboarding.SAKHI_FEATURE_DOCTOR_VISIT_FEAT].orEmpty(),
                    iconTint = OnboardingIconDoctorVisit,
                    selected = OnboardingGoal.PrepareForDoctorVisit in selected,
                    onClick = { onAction(OnboardingAction.OnGoalToggled(OnboardingGoal.PrepareForDoctorVisit)) },
                )
            }
        }

        Spacer(Modifier.weight(1f))

        StaggeredEntrance(key = entranceKey, delayIndex = 6) {
            SakhiButton(
                text = "Continue",
                onClick = { onAction(OnboardingAction.OnContinueClicked) },
                enabled = selected.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(8.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 7) {
            SakhiText(
                text = "You can pick more than one goal anytime from settings.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight(300)
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}