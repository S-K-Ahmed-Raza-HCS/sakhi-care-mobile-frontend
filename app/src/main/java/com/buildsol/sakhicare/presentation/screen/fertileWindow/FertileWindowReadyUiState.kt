package com.buildsol.sakhicare.presentation.screen.fertileWindow

import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.EstimatedFertileWindow

/**
 * Step 5 / 5. Unlike FertileDayUiState this never changes shape after
 * construction — the window was already computed by step 4 — so it's just
 * a plain data holder, not something the ViewModel mutates over time.
 */
data class FertileWindowReadyUiState(
    val currentStep: Int = 5,
    val totalSteps: Int = 5,
    val window: EstimatedFertileWindow,
)