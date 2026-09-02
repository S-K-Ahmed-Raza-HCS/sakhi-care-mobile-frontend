package com.buildsol.sakhicare.presentation.screen.fertileDay.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProgressIndicatorDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.ui.DotLoader
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.EstimatedFertileWindow
import com.buildsol.sakhicare.presentation.screen.fertileDay.FertileDayUiState
import com.buildsol.sakhicare.presentation.screen.fertileDay.FertileDayViewModel
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.DisclaimerBanner
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.LogoBadge
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingStepHeader
import com.buildsol.sakhicare.presentation.theme.DeepRose
import com.buildsol.sakhicare.presentation.theme.TextSecondary

/**
 * Step 4 / 5 — transient "building data" screen. No back button (matches
 * the mockup) and no Continue button: it auto-advances to
 * [com.buildsol.sakhicare.presentation.screen.fertileWindow.ui.FertileWindowReadyView] (step 5 / 5) once [FertileDayViewModel] finishes
 * computing the window.
 */
@Composable
fun FertileDayView(
    onReady: (EstimatedFertileWindow) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: FertileDayViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.navigateToReady.collect { window -> onReady(window) }
    }

    FertileDayContent(uiState = uiState, modifier = modifier)
}

@Composable
private fun FertileDayContent(
    uiState: FertileDayUiState,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingStepHeader(
            currentStep = uiState.currentStep,
            totalSteps = uiState.totalSteps,
            onBackClick = null,
        )

        Spacer(Modifier.height(32.dp))

        LogoBadge(modifier = Modifier.align(Alignment.CenterHorizontally))

        Spacer(Modifier.height(20.dp))

        Text(
            text = "Your fertile-day view is turned on",
            style = MaterialTheme.typography.headlineSmall,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Your fertile-day estimate is ready to build. Keep logging your " +
                    "cycles so Sakhi can show a more useful calendar estimate.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        Spacer(Modifier.height(20.dp))

        BuildingCard()

        Spacer(modifier = Modifier.weight(1f))

        DisclaimerBanner(text = "Calendar estimate only. This is not a contraceptive method.")
    }
}

@Composable
private fun BuildingCard(modifier: Modifier = Modifier) {
    // Fake progress purely for the loading feel in the mockup — replace with
    // real incremental progress if FertileWindowProvider ever reports one.
    var progress by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1_400, easing = LinearEasing),
        label = "buildingProgress",
    )
    LaunchedEffect(Unit) { progress = 1f }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            DotLoader(position = animatedProgress, dotSize = 8.dp)

            Spacer(Modifier.height(12.dp))

            Icon(
                imageVector = Icons.Filled.DateRange,
                contentDescription = null,
                tint = DeepRose,
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "BUILDING DATA",
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
            )

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50)),
            color = DeepRose,
            trackColor = ProgressIndicatorDefaults.linearTrackColor,
            strokeCap = ProgressIndicatorDefaults.LinearStrokeCap,
            )
        }
    }
}