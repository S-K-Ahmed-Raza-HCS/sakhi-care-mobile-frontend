package com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.ui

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
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.EstimatedFertileDaysViewModel
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.DisclaimerBanner
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.LogoBadge
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingContinueButton
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingStepHeader
import com.buildsol.sakhicare.presentation.theme.TextSecondary

/**
 * Fixes vs. the version you had:
 * - `onBackClick` was accepted as a parameter but never used — the header
 *   was always called with `onBackClick = null`. Now it's forwarded.
 * - `totalSteps` was 4; your mockup shows "Step 4 / 5", so it's 5.
 * - "Yes, show me" and "Not now" did nothing (`onClick = {}`) and `viewModel`
 *   was unused. Both now call the ViewModel, whose events are collected and
 *   turned into the two navigation callbacks below.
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingStepHeader(
            currentStep = 4,
            totalSteps = 5,
            onBackClick = onBackClick,
        )
        Spacer(Modifier.height(32.dp))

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
            Icon(
                painter = painterResource(R.drawable.ic_cherry_blossom),
                contentDescription = "Cherry Blossom",
                modifier = Modifier.padding(start = 8.dp),
            )
            Text(text = "Yes, show me")
        }
        Spacer(modifier = Modifier.height(15.dp))
        TextButton(onClick = viewModel::onNotNowClick) {
            Text(text = "Not now")
        }

        Spacer(modifier = Modifier.weight(1f))

        DisclaimerBanner(text = "Estimated Only Calculated using your cycle history and calendar estimates.")
    }
}