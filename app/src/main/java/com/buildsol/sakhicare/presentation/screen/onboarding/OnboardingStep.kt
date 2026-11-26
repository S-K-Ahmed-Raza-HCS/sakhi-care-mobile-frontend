package com.buildsol.sakhicare.presentation.screen.onboarding

enum class OnboardingStep(
    val stepIndex: Int,
    val totalSteps: Int,
) {
    WhatSakhiDoes(stepIndex = 1, totalSteps = 4),
    PrivacyFirst(stepIndex = 2, totalSteps = 4),
    WhatMattersMost(stepIndex = 3, totalSteps = 4),
    HowWouldYouUseSakhi(stepIndex = 4, totalSteps = 4),
    FamilyMemberSelection(stepIndex = 5, totalSteps = 5),
    OrgCode(stepIndex = 5, totalSteps = 5),
}