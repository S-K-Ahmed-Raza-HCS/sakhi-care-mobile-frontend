package com.buildsol.sakhicare.presentation.screen.fertileDay

/**
 * Step 4 / 5 — this screen only ever shows the "building" state now that the
 * ready summary is its own step (5 / 5). No more sealed Building/Ready
 * status here; once the window is computed the ViewModel navigates forward
 * instead of switching this screen's content in place.
 */
data class FertileDayUiState(
    val currentStep: Int = 4,
    val totalSteps: Int = 5,
)