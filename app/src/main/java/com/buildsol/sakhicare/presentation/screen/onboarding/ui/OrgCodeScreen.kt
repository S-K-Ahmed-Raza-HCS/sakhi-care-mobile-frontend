package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.res.painterResource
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = 24.dp,
                vertical = 16.dp,
            ),
    ) {

        SakhiOnboardingTopBar(
            stepCount = uiState.currentStep.totalSteps,
            currentStep = uiState.currentStep.stepIndex,
            onBackClick = {
                onAction(
                    OnboardingAction.OnBackClicked
                )
            },
        )

        Spacer(
            modifier = Modifier.height(24.dp)
        )

        SakhiIconBox(
            icon = painterResource(
                R.drawable.ic_org
            ),
        )

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        SakhiHtmlHeading(
            html = t[
                TextKey.Onboarding.ORG_CODE_TITLE
            ].orEmpty(),
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        SakhiHtmlBody(
            html = t[
                TextKey.Onboarding.ORG_CODE_SUBTITLE
            ].orEmpty(),
        )

        Spacer(
            modifier = Modifier.height(28.dp)
        )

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

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        SakhiText(
            text = "Don't have one? You can skip and add it later from settings.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(
            modifier = Modifier.weight(1f)
        )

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

        Spacer(
            modifier = Modifier.height(8.dp)
        )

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