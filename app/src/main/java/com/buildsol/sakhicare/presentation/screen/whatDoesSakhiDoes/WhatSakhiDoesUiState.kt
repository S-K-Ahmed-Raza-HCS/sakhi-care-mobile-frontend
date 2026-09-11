package com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes

import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.SakhiFeature

/**
 * Step 1 of the onboarding flow.
 *
 * totalSteps = 6 reflects the full onboarding flow:
 * 1. What Sakhi does (this screen)
 * 2. Tracking preferences
 * 3. Estimated fertile days
 * 4. Fertile day view
 * 5. Reminder opt-in
 * 6. Privacy policy (initial screen)
 *
 * NOTE: If the flow changes, update totalSteps in ALL onboarding screens
 * consistently to avoid step counter mismatches.
 */
data class WhatSakhiDoesUiState(
    val currentStep: Int = 1,
    val totalSteps: Int = 6,
    val features: List<SakhiFeature> = SakhiFeature.defaultFeatures,
    val selectedFeatureIds: List<Int> = emptyList(),
)