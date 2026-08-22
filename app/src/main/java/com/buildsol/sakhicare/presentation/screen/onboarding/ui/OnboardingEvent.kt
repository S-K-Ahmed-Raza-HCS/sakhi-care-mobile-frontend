package com.buildsol.sakhicare.presentation.screen.onboarding.ui

sealed interface OnboardingEvent {
    data class UsageSelected(val usage: OnboardingUsage) : OnboardingEvent
    data class RelationshipSelected(val relationship: FamilyRelationship) : OnboardingEvent
    data class OrganizationCodeChanged(val value: String) : OnboardingEvent
    data class LastPeriodDateSelected(val millis: Long) : OnboardingEvent
    data object OpenDatePicker : OnboardingEvent
    data object CloseDatePicker : OnboardingEvent
    data object IncrementCycleLength : OnboardingEvent
    data object DecrementCycleLength : OnboardingEvent
    data object IncrementPeriodLength : OnboardingEvent
    data object DecrementPeriodLength : OnboardingEvent
    data object Next : OnboardingEvent
    data object Back : OnboardingEvent
    data object Skip : OnboardingEvent
    data object AllowNotifications : OnboardingEvent
    data object NotNowNotifications : OnboardingEvent
}
