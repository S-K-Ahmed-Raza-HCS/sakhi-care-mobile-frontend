package com.buildsol.sakhicare.presentation.screen.privacy

import com.buildsol.sakhicare.domain.model.PrivacyConsentUiItem


data class PrivacyPolicyUiState(
    val title: String = "Privacy First",
    val subtitle: String = "Your health data belongs to you. Sakhi encrypts your\n" +
        "data and never sells your personal history.",
    val consents: List<PrivacyConsentUiItem> = defaultPrivacyConsents(),
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
) {
    val canContinue: Boolean
        get() = consents
            .filter { it.isRequired }
            .all { it.checked }

    val acceptedConsents: List<PrivacyConsentUiItem>
        get() = consents.filter { it.checked }
}

private fun defaultPrivacyConsents(): List<PrivacyConsentUiItem> {
    return listOf(
        PrivacyConsentUiItem(
            policyKey = "TERMS_AND_PRIVACY_CONSENT",
            text = "I agree to Sakhi's Privacy Policy and Terms of Use.",
            isRequired = true
        ),
        PrivacyConsentUiItem(
            policyKey = "HEALTH_DATA_PROCESSING",
            text = "I consent to the processing of my cycle history, daily symptom logs, and general health metrics to provide personal tracking and non-diagnostic wellness insights.",
            isRequired = true
        ),
        PrivacyConsentUiItem(
            policyKey = "TELEMEDICINE_HISTORY_SHARING",
            text = "I consent to sharing my raw, uninterpreted log history with qualified telemedicine doctors only when I explicitly choose to request a consultation or export my history.",
            isRequired = true
        ),
        PrivacyConsentUiItem(
            policyKey = "MARKETING_CONSENT",
            text = "I agree to anonymized app usage tracking to help improve app performance and regional accessibility across India.",
            isRequired = false,
            showOptionalLabel = true
        )
    )
}
