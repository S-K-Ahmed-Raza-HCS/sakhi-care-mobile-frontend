package com.buildsol.sakhicare.presentation.screen.symptomlog

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.buildsol.sakhicare.presentation.screen.symptomlog.ui.SymptomLogPager

@Composable
fun SymptomLogScreen(
    modifier: Modifier = Modifier,
    viewModel: SymptomLogViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SymptomLogPager(
        uiState = uiState,
        onBackClick = viewModel::onBackClick,
        onTimingSelected = viewModel::onTimingSelected,
        onDizzinessFeelingToggled = viewModel::onDizzinessFeelingToggled,
        onCustomFeelingAdded = viewModel::onCustomFeelingAdded,
        onFrequencySelected = viewModel::onFrequencySelected,
        onDurationSelected = viewModel::onDurationSelected,
        onImpactToggled = viewModel::onImpactToggled,
        onContextToggled = viewModel::onContextToggled,
        onContinueClicked = viewModel::onContinueClicked,
        onPageChanged = viewModel::onPageChanged,
        modifier = modifier
    )
}
