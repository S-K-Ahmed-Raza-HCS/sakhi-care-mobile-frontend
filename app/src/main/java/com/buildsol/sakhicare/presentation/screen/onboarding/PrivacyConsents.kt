package com.buildsol.sakhicare.presentation.screen.onboarding

data class PrivacyConsents(
    val agreedToTerms: Boolean = false,
    val agreedToDataProcessing: Boolean = false,
    val agreedToTelemedicineSharing: Boolean = false,
) {
    val allAccepted: Boolean
        get() = agreedToTerms && agreedToDataProcessing && agreedToTelemedicineSharing
}

