package com.buildsol.sakhicare.presentation.screen.fertileDay

import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.EstimatedFertileWindow

/**
 * Sealed rather than a boolean flag — Ready always carries the window it's
 * ready with, so the UI can't render "ready" without data.
 */
sealed interface FertileWindowStatus {
    data object Building : FertileWindowStatus
    data class Ready(val window: EstimatedFertileWindow) : FertileWindowStatus
}

/**
 * NOTE: currentStep/totalSteps are a placeholder (4/6) — confirm the real
 * numbers now that Building+Ready are one step again instead of two, and
 * update the reminders screen's step count to match.
 */
data class FertileDayUiState(
    val currentStep: Int = 4,
    val totalSteps: Int = 6,
    val status: FertileWindowStatus = FertileWindowStatus.Building,
)