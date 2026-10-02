package com.buildsol.sakhicare.presentation.screen.onboarding

enum class OnboardingStep(
    val stepIndex: Int,
    val totalSteps: Int,
) {
    WhatSakhiDoes(stepIndex = 1, totalSteps = 5),
    PrivacyFirst(stepIndex = 2, totalSteps = 5),
    WhatMattersMost(stepIndex = 3, totalSteps = 5),
    HowWouldYouUseSakhi(stepIndex = 4, totalSteps = 5),
    Details(stepIndex = 5, totalSteps = 5),
    FamilyMemberSelection(stepIndex = 5, totalSteps = 6),
    OrgCode(stepIndex = 5, totalSteps = 6),
}