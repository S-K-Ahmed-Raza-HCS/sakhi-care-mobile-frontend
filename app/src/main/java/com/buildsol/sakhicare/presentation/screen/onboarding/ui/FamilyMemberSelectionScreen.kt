package com.buildsol.sakhicare.presentation.screen.onboarding.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiHtmlHeading
import com.buildsol.sakhicare.presentation.component.SakhiHtmlText
import com.buildsol.sakhicare.presentation.component.SakhiText
import com.buildsol.sakhicare.presentation.screen.onboarding.FamilyMember
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingAction
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.component.FamilyMemberButton
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar
import com.buildsol.sakhicare.presentation.screen.onboarding.component.StaggeredEntrance


@Composable
fun FamilyMemberSelectionScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    FamilyMemberSelectionContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}


@Composable
private fun FamilyMemberSelectionContent(
    uiState: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val entranceKey = uiState.currentStep

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(
                horizontal = 24.dp,
                vertical = 16.dp,
            ),
    ) {

        StaggeredEntrance(key = entranceKey, delayIndex = 0) {
            SakhiOnboardingTopBar(
                stepCount = uiState.currentStep.totalSteps,
                currentStep = uiState.currentStep.stepIndex,
                onBackClick = {
                    onAction(
                        OnboardingAction.OnBackClicked
                    )
                },
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 1) {
            SakhiHtmlHeading(
                html = "Who are you logging for?",
            )
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 2) {
            SakhiHtmlText(
                html = "We'll create a separate, private profile for them.",
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 3) {
            FamilyMemberGrid(
                selectedMember = uiState.selectedFamilyMember,
                onMemberSelected = {
                    onAction(
                        OnboardingAction.OnFamilyMemberSelected(it)
                    )
                },
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

//        FamilyPrivacyMessage()

        Spacer(
            modifier = Modifier.weight(1f)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 4) {
            SakhiButton(
                text = "Continue",
                onClick = {
                    onAction(
                        OnboardingAction.OnContinueClicked
                    )
                },
                enabled = uiState.selectedFamilyMember != null,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 5) {
            SakhiText(
                text = "You can add or switch profiles anytime from settings.",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontWeight = FontWeight(300)
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun FamilyMemberGrid(
    selectedMember: FamilyMember?,
    onMemberSelected: (FamilyMember) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {

        Row(
            modifier = Modifier.fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            FamilyMemberButton(
                text = "My Mother",
                selected = selectedMember == FamilyMember.Mother,
                onClick = {
                    onMemberSelected(FamilyMember.Mother)
                },
                modifier = Modifier.weight(1f),
            )

            FamilyMemberButton(
                text = "My Sister",
                selected = selectedMember == FamilyMember.Sister,
                onClick = {
                    onMemberSelected(FamilyMember.Sister)
                },
                modifier = Modifier
                    .weight(1f),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {

            FamilyMemberButton(
                text = "My Daughter",
                selected = selectedMember == FamilyMember.Daughter,
                onClick = {
                    onMemberSelected(FamilyMember.Daughter)
                },
                modifier = Modifier.weight(1f),
            )

            FamilyMemberButton(
                text = "Someone else",
                selected = selectedMember == FamilyMember.SomeoneElse,
                onClick = {
                    onMemberSelected(FamilyMember.SomeoneElse)
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}