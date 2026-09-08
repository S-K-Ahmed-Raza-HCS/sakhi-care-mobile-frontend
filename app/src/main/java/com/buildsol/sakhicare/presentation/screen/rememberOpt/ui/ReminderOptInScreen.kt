package com.buildsol.sakhicare.presentation.screen.rememberOpt.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.screen.rememberOpt.ReminderOptInViewModel
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.LogoBadge
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingContinueButton
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingStepHeader
import com.buildsol.sakhicare.presentation.theme.TextSecondary

/**
 * Step 6 / 6 — same layout shape as EstimatedFertileDays: header, logo,
 * title, subtitle, spacer, primary action, text action. No disclaimer
 * banner on this one, per the mockup.
 *
 * "Remind me to log" also launches the POST_NOTIFICATIONS runtime
 * permission prompt on Android 13+ before reporting the choice, since a
 * "gentle reminders" opt-in is meaningless without it. The permission
 * result (granted or denied) doesn't block navigation — recording the
 * user's *intent* to get reminders is treated as the outcome here; if you
 * want a different behavior on denial (e.g. showing a rationale), say so.
 */
@Composable
fun ReminderOptInScreen(
    onBackClick: () -> Unit,
    onRemindersEnabled: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReminderOptInViewModel,
) {
    val uiState = viewModel.uiState

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { viewModel.onRemindMeClick() },
    )

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                ReminderOptInViewModel.Event.RemindersEnabled -> onRemindersEnabled()
                ReminderOptInViewModel.Event.Skipped -> onSkip()
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingStepHeader(
            currentStep = uiState.currentStep,
            totalSteps = uiState.totalSteps,
            onBackClick = onBackClick,
        )

        Spacer(Modifier.height(32.dp))

        LogoBadge(modifier = Modifier.align(Alignment.CenterHorizontally))

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Would you like gentle reminders?",
            style = MaterialTheme.typography.headlineSmall,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Turn on notifications so you never miss a day of logging. " +
                "You can change this anytime in Settings.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        Spacer(modifier = Modifier.weight(1f))

        OnboardingContinueButton(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    viewModel.onRemindMeClick()
                }
            },
        ) {
            Text(text = "Remind me to log")
        }

        Spacer(modifier = Modifier.height(15.dp))

        TextButton(onClick = viewModel::onNotNowClick) {
            Text(text = "Not now")
        }
    }
}