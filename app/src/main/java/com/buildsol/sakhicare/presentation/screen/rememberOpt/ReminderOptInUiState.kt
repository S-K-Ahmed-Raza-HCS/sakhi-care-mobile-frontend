package com.buildsol.sakhicare.presentation.screen.rememberOpt

/**
 * Step 6 / 6 — the last onboarding step. NOTE: your other screens
 * (WhatSakhiDoes, TrackingPreferences, EstimatedFertileDays, FertileDayView,
 * FertileWindowReadyView) currently hardcode `totalSteps = 5`. Now that this
 * step exists, all of them need `totalSteps = 6` too, or the step counter
 * will read "Step 4 / 5" on one screen and "Step 6 / 6" on this one within
 * the same flow. Happy to make that pass across the other files if you want
 * — just say so.
 */
data class ReminderOptInUiState(
    val currentStep: Int = 6,
    val totalSteps: Int = 6,
)