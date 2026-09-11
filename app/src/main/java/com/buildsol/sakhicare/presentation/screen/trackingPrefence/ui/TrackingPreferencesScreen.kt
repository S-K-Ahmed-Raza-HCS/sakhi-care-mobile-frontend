package com.buildsol.sakhicare.presentation.screen.trackingPrefence.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.screen.trackingPrefence.TrackingPreferencesUiState
import com.buildsol.sakhicare.presentation.screen.trackingPrefence.TrackingPreferencesViewModel
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingStepHeader
import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.SelectionCard
import com.buildsol.sakhicare.presentation.theme.DeepRose
import com.buildsol.sakhicare.presentation.theme.TextSecondary

/**
 * Step 3 / 5 — multi-select checklist of what to track.
 *
 * Reuses the shared [com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.SelectionCard]: `description = null` collapses it to a
 * single-line row, and `highlightBackgroundOnSelect = false` keeps the row
 * background constant (matching the design, where only the trailing circle
 * communicates selection) instead of the original full-card DeepRose fill.
 *
 * NOTE: uses koinViewModel() — register TrackingPreferencesViewModel in your
 * KOIN module (`viewModelOf(::TrackingPreferencesViewModel)`) if it isn't
 * already.
 */
@Composable
fun TrackingPreferencesScreen(
    onBack: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TrackingPreferencesViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()



    TrackingPreferencesContent(
        uiState = uiState,
        onBack = onBack,
        onOptionToggled = viewModel::onOptionToggled,
        onContinueClick = onContinue,
        modifier = modifier,
    )
}

@Composable
private fun TrackingPreferencesContent(
    uiState: TrackingPreferencesUiState,
    onBack: () -> Unit,
    onOptionToggled: (String) -> Unit,
    onContinueClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        OnboardingStepHeader(
            currentStep = uiState.currentStep,
            totalSteps = uiState.totalSteps,
            onBackClick = onBack,
        )

        Spacer(Modifier.height(24.dp))

        Text(
            text = "What would you like to keep an eye on?",
            style = MaterialTheme.typography.headlineSmall,
        )

        Spacer(Modifier.height(4.dp))

        Text(
            text = "Choose what matters to you. You can change these anytime.",
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary,
        )

        Spacer(Modifier.height(20.dp))

        uiState.options.forEach { option ->
            SelectionCard(
                icon = painterResource(id = option.iconRes),
                title = option.label,
                description = null,
                selected = option.selected,
                highlightBackgroundOnSelect = false,
                onClick = { onOptionToggled(option.id) },
                trailing = { SelectionIndicator(selected = option.selected) },
            )
            Spacer(Modifier.height(10.dp))
        }

        Spacer(Modifier.weight(1f))

        _root_ide_package_.com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.OnboardingContinueButton(
            onClick = onContinueClick,
            enabled = uiState.canContinue,
        )
    }
}

/** Trailing circle indicator: empty outline when unselected, filled with a check when selected. */
@Composable
private fun SelectionIndicator(selected: Boolean, modifier: Modifier = Modifier) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) DeepRose else TextSecondary.copy(alpha = .4f),
        label = "indicatorBorder",
    )
    val fillColor by animateColorAsState(
        targetValue = if (selected) DeepRose else Color.Transparent,
        label = "indicatorFill",
    )

    Box(
        modifier = modifier
            .size(22.dp)
            .background(fillColor, CircleShape)
            .border(width = 1.5.dp, color = borderColor, shape = CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}
