package com.buildsol.sakhicare.presentation.screen.padlog.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.modifier.modifierLocalConsumer
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.LevelContainer
import com.buildsol.sakhicare.presentation.component.dropletPath
import com.buildsol.sakhicare.presentation.component.OnboardingCard
import com.buildsol.sakhicare.presentation.screen.padlog.PadLogViewModel

@Composable

fun PadLogScreen(
    modifier: Modifier,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    viewModel: PadLogViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    OnboardingCard(
        modifier = modifier,
        title = "Pad Log",
        description = "Track pad changes to spot patterns over time.",
        count = uiState.level,
        accentColor = Color(0xFFD81B60),
        canIncrement = uiState.canIncrement,
        canDecrement = uiState.canDecrement,
        onIncrement = viewModel::increment,
        onDecrement = viewModel::decrement,
        onSkip = onSkip,
        onNext = onNext,
        icon = {
            LevelContainer(
                modifier = Modifier.size(width = 150.dp, height = 250.dp),
                level = uiState.level,
                min = uiState.min,
                max = uiState.max,
                fillColorLight = Color(0xFFF48FB1),
                fillColorDark = Color(0xFFD81B60),
                waveHeightPx = 3f,
                emptyColor = Color(0xFFF48FB1).copy(alpha = 0.3f),
                shapePath = ::dropletPath
            )
        }
    )
}