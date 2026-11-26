package com.buildsol.sakhicare.presentation.screen.onboarding.ui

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiCheckboxRow
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiIconBox
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar
import com.buildsol.sakhicare.presentation.screen.onboarding.component.StaggeredEntrance


@Composable
fun PrivacyFirstScreen(
    viewModel: OnboardingViewModel,
    onLinkClick: (String) -> Unit ,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PrivacyFirstContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
        onLinkClick = onLinkClick
    )
}

@Composable
private fun PrivacyFirstContent(
    uiState: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    onLinkClick: (String) -> Unit ,
    modifier: Modifier = Modifier,
) {
    val t = uiState.texts
    val consents = uiState.privacyConsents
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
            SakhiIconBox(icon = painterResource(R.drawable.ic_shield))
        }
        Spacer(Modifier.height(16.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 1) {
            SakhiHtmlHeading(html = t[TextKey.Onboarding.PRIVACY].orEmpty(),onLinkClick = onLinkClick)
        }
        Spacer(Modifier.height(4.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 2) {
            SakhiHtmlText(
                html = t[TextKey.Onboarding.PRIVACY_SUBTEXT].orEmpty(),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        Spacer(Modifier.height(24.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 3) {
            SakhiCheckboxRow(
                checked = consents.agreedToTerms,
                onCheckedChange = { onAction(OnboardingAction.OnTermsConsentToggled(it)) },
                html = t[TextKey.Consent.TERMS_AND_PRIVACY_CONSENT].orEmpty(),
                onLinkClick = onLinkClick
            )
        }
        Spacer(Modifier.height(16.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 4) {
            SakhiCheckboxRow(
                checked = consents.agreedToDataProcessing,
                onCheckedChange = { onAction(OnboardingAction.OnDataProcessingConsentToggled(it)) },
                html = t[TextKey.Consent.HEALTH_DATA_PROCESSING].orEmpty(),
                onLinkClick = onLinkClick
            )
        }
        Spacer(Modifier.height(16.dp))
        StaggeredEntrance(key = entranceKey, delayIndex = 5) {
            SakhiCheckboxRow(
                checked = consents.agreedToTelemedicineSharing,
                onCheckedChange = { onAction(OnboardingAction.OnTelemedicineConsentToggled(it)) },
                html = t[TextKey.Consent.TELEMEDICINE_HISTORY_SHARING].orEmpty(),
                onLinkClick = onLinkClick
            )
        }

        Spacer(Modifier.weight(1f))

        StaggeredEntrance(key = entranceKey, delayIndex = 6) {
            SakhiButton(
                text = "Agree and Continue",
                onClick = { onAction(OnboardingAction.OnContinueClicked) },
                enabled = consents.allAccepted,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}