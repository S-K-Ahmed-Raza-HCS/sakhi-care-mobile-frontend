package com.buildsol.sakhicare.presentation.screen.onboarding
data class OnboardingUiState(
    val currentStep: OnboardingStep = OnboardingStep.WhatSakhiDoes,
    val texts: Map<String, String> = emptyMap(),
    val privacyConsents: PrivacyConsents = PrivacyConsents(),
    val selectedGoals: Set<OnboardingGoal> = emptySet(),
    val selectedUsageOption: UsageOption? = null,
    val name: String = "",
    val age: String = "",
    val phoneNumber: String = "",
    val selectedFamilyMember: FamilyMember? = null,
    val orgCode: String = "",
){
    val isDetailsValid: Boolean
        get() =
            name.isNotBlank() &&
                    age.toIntOrNull()?.let { it >= 18 } == true &&
                    phoneNumber.length == 10

    val isOrgCodeValid: Boolean
        get() = orgCode.isNotBlank()
}