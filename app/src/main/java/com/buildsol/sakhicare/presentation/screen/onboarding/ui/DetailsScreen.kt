package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.data.local.text.TextKey
import com.buildsol.sakhicare.presentation.component.SakhiBody
import com.buildsol.sakhicare.presentation.component.SakhiButton
import com.buildsol.sakhicare.presentation.component.SakhiDivider
import com.buildsol.sakhicare.presentation.component.SakhiHeading
import com.buildsol.sakhicare.presentation.component.SakhiHtmlBody
import com.buildsol.sakhicare.presentation.component.SakhiHtmlHeading
import com.buildsol.sakhicare.presentation.component.SakhiIconButton
import com.buildsol.sakhicare.presentation.component.SakhiText
import com.buildsol.sakhicare.presentation.component.SakhiTextField
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingAction
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingEvent
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingUiState
import com.buildsol.sakhicare.presentation.screen.onboarding.OnboardingViewModel
import com.buildsol.sakhicare.presentation.screen.onboarding.component.SakhiOnboardingTopBar

@Composable
fun DetailsScreen(
    viewModel: OnboardingViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()


    DetailsContent(
        uiState = uiState,
        onAction = viewModel::onAction,
        modifier = modifier,
    )
}

@Composable
private fun DetailsContent(
    uiState: OnboardingUiState,
    onAction: (OnboardingAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val texts = uiState.texts
    val entranceKey = uiState.currentStep

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                horizontal = 24.dp,
                vertical = 16.dp,
            ),
    ) {

        // Back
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

        // Title
        StaggeredEntrance(key = entranceKey, delayIndex = 1) {
            SakhiHtmlHeading(
                html = texts[
                    TextKey.Onboarding.DETAILS_TITLE
                ].orEmpty(),
            )
        }

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        // Subtitle
        StaggeredEntrance(key = entranceKey, delayIndex = 2) {
            SakhiHtmlBody(
                html = texts[
                    TextKey.Onboarding.DETAILS_SUBTITLE
                ].orEmpty(),
            )
        }

        Spacer(
            modifier = Modifier.height(28.dp)
        )

        // Name
        StaggeredEntrance(key = entranceKey, delayIndex = 3) {
            SakhiTextField(
                value = uiState.name,
                onValueChange = {
                    onAction(
                        OnboardingAction.OnNameChanged(it)
                    )
                },
                label = "Name",
                placeholder = "What should we call you?",
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // Age
        StaggeredEntrance(key = entranceKey, delayIndex = 4) {
            SakhiTextField(
                value = uiState.age,
                onValueChange = { onAction(OnboardingAction.OnAgeChanged(it)) },
                label = "Age",
                placeholder = "e.g. 24",
                supportingText = "Minimum age 18",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                )
            )
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // Mobile number
        StaggeredEntrance(key = entranceKey, delayIndex = 5) {
            SakhiTextField(
                value = uiState.phoneNumber,
                onValueChange = { onAction(OnboardingAction.OnPhoneNumberChanged(it)) },
                label = "Mobile number",
                placeholder = "1234567890",
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone
                )
            )
        }

        Spacer(
            modifier = Modifier.height(8.dp)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 6) {
            SakhiText(
                text = "We never share your phone number with anyone.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(
            modifier = Modifier.weight(1f)
        )

        StaggeredEntrance(key = entranceKey, delayIndex = 7) {
            SakhiDivider()
        }

        Spacer(
            modifier = Modifier.height(16.dp)
        )

        // Continue
        StaggeredEntrance(key = entranceKey, delayIndex = 8) {
            SakhiButton(
                text = "Continue",
                onClick = {
                    onAction(
                        OnboardingAction.OnContinueClicked
                    )
                },
                enabled = uiState.isDetailsValid,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        Spacer(
            modifier = Modifier.height(10.dp)
        )

    }
}