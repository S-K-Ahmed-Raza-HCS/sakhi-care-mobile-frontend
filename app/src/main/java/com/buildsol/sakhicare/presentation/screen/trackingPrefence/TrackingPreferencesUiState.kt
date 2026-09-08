package com.buildsol.sakhicare.presentation.screen.trackingPrefence

import com.buildsol.sakhicare.presentation.screen.trackingPrefence.ui.TrackingOption

data class TrackingPreferencesUiState(
    val currentStep: Int = 2,
    val totalSteps: Int = 5,
    val options: List<TrackingOption> = TrackingOption.defaultOptions,
) {
    // Nothing here is mandatory — the subtitle says "you can change these
    // anytime" — so Continue is always enabled. Flip this to
    // `options.any { it.selected }` if product wants at least one pick.
    val canContinue: Boolean = options.any { it.selected }
}
