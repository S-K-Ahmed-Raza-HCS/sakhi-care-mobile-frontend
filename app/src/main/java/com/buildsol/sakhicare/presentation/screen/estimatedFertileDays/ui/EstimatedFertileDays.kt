package com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.presentation.component.OnboardingScreenLayout
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.EstimatedFertileDaysViewModel
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.DisclaimerBanner
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.LogoBadge
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingContinueButton
import com.buildsol.sakhicare.presentation.theme.TextSecondary

/**
 * Step 5 of the onboarding flow (totalSteps = 6).
 *
 * Asks the user whether they want to see estimated fertile days.
 *
 * Flow order:
 * 1. Privacy Policy
 * 2. Onboarding (usage selection)
 * 3. What Sakhi does
 * 4. Tracking preferences
 * 5. Estimated fertile days (this screen)
 * 6. Fertile day view
 * 7. Reminder opt-in
 */

/**
 * Step 5 of the onboarding flow (totalSteps = 6).
 *
 * Asks the user whether they want to see estimated fertile days.
 *
 * Flow order:
 * 1. Privacy Policy
 * 2. Onboarding (usage selection)
 * 3. What Sakhi does
 * 4. Tracking preferences
 * 5. Estimated fertile days (this screen)
 * 6. Fertile day view
 * 7. Reminder opt-in
 */
@Composable
fun EstimatedFertileDays(
    onBackClick: () -> Unit,
    onShowFertileView: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EstimatedFertileDaysViewModel,
) {
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                EstimatedFertileDaysViewModel.Event.ShowFertileView -> onShowFertileView()
                EstimatedFertileDaysViewModel.Event.Skip -> onSkip()
            }
        }
    }

    OnboardingScreenLayout(
        currentStep = 5, // Estimated fertile days is step 5
        totalSteps = 6,
        onBackClick = onBackClick,
        onContinueClick = { /* Not used here - we have custom continue/skip */ }
    ) {
        // Screen-specific content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(32.dp)) // Account for header spacing

            LogoBadge(modifier = Modifier.align(Alignment.CenterHorizontally))

            Spacer(Modifier.height(20.dp))

            Text(
                text = "Would you like to see estimated fertile days?",
                style = MaterialTheme.typography.headlineSmall,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "See an estimated window based on your cycle history.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Spacer(modifier = Modifier.weight(1f))

            OnboardingContinueButton(onClick = viewModel::onShowMeClick) {
                Image(
                    painter = painterResource(R.drawable.ic_cherry_blossom),
                    contentDescription = "Cherry Blossom",
                    modifier = Modifier.padding(start = 8.dp),
                )
                Text(text = "Yes, show me")
            }
            Spacer(modifier = Modifier.height(15.dp))
            TextButton(onClick = viewModel::onNotNowClick) {
                Text(
                    text = "Not now",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            DisclaimerBanner(text = "Estimated Only Calculated using your cycle history and calendar estimates.")
        }
    }
}