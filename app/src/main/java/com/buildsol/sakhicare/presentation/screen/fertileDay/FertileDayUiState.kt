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
 * Step 4 of the onboarding flow (totalSteps = 6).
 *
 * currentStep = 4 because the privacy policy screen is step 1.
 * Total steps: Privacy(1) -> Onboarding(2) -> WhatSakhiDoes(3) ->
 * Tracking(4) -> EstimatedFertileDays(5) -> FertileDay(6) -> Reminder(7)
 *
 * NOTE: The step numbering here may need adjustment based on the
 * actual nav flow order. If the flow changes, update totalSteps in ALL
 * onboarding screens consistently to avoid step counter mismatches.
 */
data class FertileDayUiState(
    val currentStep: Int = 4,
    val totalSteps: Int = 6,
    val status: FertileWindowStatus = FertileWindowStatus.Building,
)