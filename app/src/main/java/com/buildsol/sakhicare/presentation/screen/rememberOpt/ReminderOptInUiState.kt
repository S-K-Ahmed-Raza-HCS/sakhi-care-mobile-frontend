package com.buildsol.sakhicare.presentation.screen.rememberOpt

/**
 * Step 5 of the onboarding flow (totalSteps = 6).
 *
 * The onboarding flow consists of:
 * 1. Privacy Policy
 * 2. Onboarding (usage selection)
 * 3. What Sakhi does
 * 4. Tracking preferences
 * 5. Estimated fertile days
 * 6. Fertile day view (this screen)
 * 7. Reminder opt-in (step 7)
 *
 * NOTE: The currentStep numbering may need adjustment based on
 * the actual nav flow order. totalSteps = 6 is consistent across
 * all onboarding screens. If the flow changes, update totalSteps
 * in ALL onboarding screens consistently.
 */
data class ReminderOptInUiState(
    val currentStep: Int = 6,
    val totalSteps: Int = 6,
)