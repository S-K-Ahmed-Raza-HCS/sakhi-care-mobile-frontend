package com.buildsol.sakhicare.presentation.screen.waterlog.ui

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.buildsol.sakhicare.presentation.component.LevelContainer
import com.buildsol.sakhicare.presentation.component.glassPath
import com.buildsol.sakhicare.presentation.component.OnboardingCard
import com.buildsol.sakhicare.presentation.screen.waterlog.WaterLogViewModel

@Composable
fun WaterLogScreen(
    modifier: Modifier = Modifier,
    onSkip: () -> Unit,
    onNext: () -> Unit,
    viewModel: WaterLogViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    OnboardingCard(
        modifier = modifier,
        title = "Fluid Log",
        description = "Log hydration and discharge patterns in seconds.",
        count = uiState.level,
        countUnit = "cups",
        accentColor = Color(0xFF2196F3),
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
                fillColorLight = Color(0xFF64B5F6),
                fillColorDark = Color(0xFF1976D2),
                shapePath = ::glassPath
            )
        }
    )
}