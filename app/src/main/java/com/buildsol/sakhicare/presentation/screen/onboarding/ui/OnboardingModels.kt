package com.buildsol.sakhicare.presentation.screen.onboarding.ui

import androidx.compose.runtime.Immutable

enum class OnboardingUsage {
    MYSELF,
    FAMILY_MEMBER,
    ORGANIZATION
}

enum class FamilyRelationship {
    MOM,
    SISTER,
    DAUGHTER,
    SOMEONE_ELSE
}

enum class OnboardingPage {
    USAGE,
    FAMILY_RELATIONSHIP,
    ORGANIZATION_CODE,
    STARTING_POINT,
    ALL_SET,
    NOTIFICATIONS
}

@Immutable
data class OnboardingUiState(
    val pages: List<OnboardingPage> = listOf(OnboardingPage.USAGE),
    val currentPage: Int = 0,
    val usage: OnboardingUsage? = null,
    val relationship: FamilyRelationship? = null,
    val organizationCode: String = "",
    val lastPeriodStartMillis: Long? = null,
    val cycleLength: Int = 28,
    val periodLength: Int = 5,
    val notificationsEnabled: Boolean = false,
    val isDatePickerOpen: Boolean = false,
) {
    val currentPageType: OnboardingPage
        get() = pages.getOrElse(currentPage) { OnboardingPage.USAGE }

    val canContinue: Boolean
        get() = when (currentPageType) {
            OnboardingPage.USAGE -> usage != null
            OnboardingPage.FAMILY_RELATIONSHIP -> relationship != null
            OnboardingPage.ORGANIZATION_CODE -> organizationCode.isNotBlank()
            OnboardingPage.STARTING_POINT -> lastPeriodStartMillis != null
            OnboardingPage.ALL_SET -> true
            OnboardingPage.NOTIFICATIONS -> true
        }
}
