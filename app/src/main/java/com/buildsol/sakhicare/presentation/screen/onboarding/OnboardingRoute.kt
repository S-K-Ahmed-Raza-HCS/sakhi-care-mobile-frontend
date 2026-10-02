package com.buildsol.sakhicare.presentation.screen.onboarding

sealed interface OnboardingRoute {

    data object WhatSakhiDoes : OnboardingRoute

    data object PrivacyFirst : OnboardingRoute

    data object HowWouldYouUseSakhi : OnboardingRoute

    data object FamilyMemberSelection : OnboardingRoute

    data object OrgCode : OnboardingRoute

    data object Details : OnboardingRoute

    data object WhatMatterMost : OnboardingRoute
}