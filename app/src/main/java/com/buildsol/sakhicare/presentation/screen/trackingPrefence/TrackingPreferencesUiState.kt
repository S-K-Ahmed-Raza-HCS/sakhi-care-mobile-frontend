package com.buildsol.sakhicare.presentation.screen.trackingPrefence

import com.buildsol.sakhicare.presentation.screen.trackingPrefence.ui.TrackingOption

/**
 * Step 2 of the onboarding flow.
 *
 * totalSteps = 6 reflects the full onboarding flow:
 * 1. What Sakhi does
 * 2. Tracking preferences (this screen)
 * 3. Estimated fertile days
 * 4. Fertile day view
 * 5. Reminder opt-in
 * 6. Privacy policy (initial screen)
 *
 * NOTE: If the flow changes, update totalSteps in ALL onboarding screens
 * consistently to avoid step counter mismatches.
 */
data class TrackingPreferencesUiState(
    val currentStep: Int = 2,
    val totalSteps: Int = 6,
    val options: List<TrackingOption> = TrackingOption.defaultOptions,
) {
    // Nothing here is mandatory — the subtitle says "you can change these
    // anytime" — so Continue is always enabled. Flip this to
    // `options.any { it.selected }` if product wants at least one pick.
    val canContinue: Boolean = options.any { it.selected }
}
