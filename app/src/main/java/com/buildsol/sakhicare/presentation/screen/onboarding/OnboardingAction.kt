package com.buildsol.sakhicare.presentation.screen.onboarding


sealed interface OnboardingAction {

    data object OnContinueClicked : OnboardingAction

    data object OnBackClicked : OnboardingAction

    data class OnTermsConsentToggled(
        val checked: Boolean
    ) : OnboardingAction

    data class OnDataProcessingConsentToggled(
        val checked: Boolean
    ) : OnboardingAction

    data class OnTelemedicineConsentToggled(
        val checked: Boolean
    ) : OnboardingAction

    data class OnUsageOptionSelected(
        val option: UsageOption
    ) : OnboardingAction

    data class OnGoalToggled(
        val goal: OnboardingGoal
    ) : OnboardingAction

    // Details screen
    data class OnNameChanged(
        val value: String
    ) : OnboardingAction

    data class OnAgeChanged(
        val value: String
    ) : OnboardingAction

    data class OnPhoneNumberChanged(
        val value: String
    ) : OnboardingAction

    // Family member
    data class OnFamilyMemberSelected(
        val member: FamilyMember
    ) : OnboardingAction

    // Organisation
    data class OnOrgCodeChanged(
        val value: String
    ) : OnboardingAction

}


