package com.buildsol.sakhicare.presentation.screen.onboarding

sealed interface OnboardingEvent {
    data object NavigateNext : OnboardingEvent
    data object NavigateBack : OnboardingEvent
    data object NavigateToLoggingForSelection : OnboardingEvent
    data object NavigateToOrgCodeEntry : OnboardingEvent
    data class OnboardingCompleted(
        val name:String,
        val age:Int,
        val phoneNumber:String? = null,
    ) : OnboardingEvent
}