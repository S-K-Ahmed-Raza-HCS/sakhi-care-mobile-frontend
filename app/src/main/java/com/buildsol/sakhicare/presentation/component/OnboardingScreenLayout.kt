package com.buildsol.sakhicare.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingStepHeader
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingContinueButton
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.DisclaimerBanner
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.LogoBadge

/**
 * Shared onboarding screen layout that wraps content with the standard
 * step header, logo, and disclaimer banner.
 *
 * This is used by all onboarding screens to reduce boilerplate and ensure
 * consistent spacing and alignment across the flow.
 *
 * @param currentStep The current step number (1-indexed)
 * @param totalSteps The total number of steps in the onboarding flow
 * @param onBackClick Called when the back button is clicked (null hides it)
 * @param onContinueClick Called when the continue button is clicked
 * @param content The screen-specific content
 */
@Composable
fun OnboardingScreenLayout(
    currentStep: Int,
    totalSteps: Int,
    onBackClick: (() -> Unit)? = null,
    onContinueClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingStepHeader(
            currentStep = currentStep,
            totalSteps = totalSteps,
            onBackClick = onBackClick,
        )

        Spacer(Modifier.height(32.dp))

        LogoBadge(modifier = Modifier.align(Alignment.CenterHorizontally))

        Spacer(Modifier.height(20.dp))

        content()

        Spacer(modifier = Modifier.weight(1f))

        DisclaimerBanner(text = "Calendar estimate only. This is not a contraceptive method.")

        Spacer(Modifier.height(16.dp))

        OnboardingContinueButton(onClick = onContinueClick)
    }
}