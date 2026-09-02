package com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes

import com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui.SakhiFeature

data class WhatSakhiDoesUiState(
    val currentStep: Int = 1,
    val totalSteps: Int = 5,
    val features: List<SakhiFeature> = SakhiFeature.defaultFeatures,
    val selectedFeatureIds: List<Int> = emptyList(),
)