package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.data.local.text.TextKey
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiButtonVariant
import com.buildsol.sakhicare.presentation.component.SakhiHtmlBody
import com.buildsol.sakhicare.presentation.component.SakhiHtmlHeading
import com.buildsol.sakhicare.presentation.component.SakhiText
import com.buildsol.sakhicare.presentation.component.SakhiTextField
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingAction
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingEvent
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiIconBox
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar

@Composable
fun OrgCodeScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()


    OrgCodeContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun OrgCodeContent(
    uiState: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val t = uiState.texts
    val entranceKey = uiState.currentStep

    Column(
        modifier = modifier
            .fillMaxSize()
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
            SakhiIconBox(
                icon = painterResource(
                    R.drawable.ic_org
                ),
            )
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 2) {
            SakhiHtmlHeading(
                html = t[
                    TextKey.Onboarding.ORG_CODE_TITLE
                ].orEmpty(),
            )
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 3) {
            SakhiHtmlBody(
                html = t[
                    TextKey.Onboarding.ORG_CODE_SUBTITLE
                ].orEmpty(),
            )
        }

        Spacer(
            modifier = Modifier.height(28.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 4) {
            SakhiTextField(
                value = uiState.orgCode,
                onValueChange = {
                    onAction(
                        OnboardingAction.OnOrgCodeChanged(it)
                    )
                },
                label = "Partner or organisation code",
                placeholder = "E.G. SAKHI-4241",
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 5) {
            SakhiText(
                text = "Don't have one? You can skip and add it later from settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 6) {
            SakhiButton(
                text = "Apply Now",
                onClick = {
                    onAction(
                        OnboardingAction.OnContinueClicked
                    )
                },
                enabled = uiState.isOrgCodeValid,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 7) {
            SakhiButton(
                text = "Skip for now",
                onClick = {
                    onAction(
                        OnboardingAction.OnContinueClicked
                    )
                },
                variant = SakhiButtonVariant.Text,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}