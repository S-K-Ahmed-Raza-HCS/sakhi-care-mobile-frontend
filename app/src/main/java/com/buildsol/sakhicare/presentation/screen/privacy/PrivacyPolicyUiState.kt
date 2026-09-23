package com.buildsol.sakhicare.presentation.screen.privacy

import com.buildsol.sakhicare.data.local.text.TextKey
import com.buildsol.sakhicare.domain.model.PrivacyConsentUiItem


data class PrivacyPolicyUiState(
    val title: String = "Privacy First",
    val subtitle: String = "Your health data belongs to you. Sakhi encrypts your\n" +
        "data and never sells your personal history.",
    val consents: List<PrivacyConsentUiItem> = emptyList(),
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

data class ConsentConfig(
    val key: String,
    val defaultText: String,
    val isRequired: Boolean,
    val showOptionalLabel: Boolean = false
)

val consentConfigs = listOf(

    ConsentConfig(
        key = TextKey.Consent.TERMS_AND_PRIVACY_CONSENT,
        defaultText = "I agree to Sakhi's Privacy Policy and Terms of Use.",
        isRequired = true
    ),

    ConsentConfig(
        key = TextKey.Consent.HEALTH_DATA_PROCESSING,
        defaultText = "I consent to the processing of my cycle history, daily symptom logs, and general health metrics to provide personal tracking and non-diagnostic wellness insights.",
        isRequired = true
    ),

    ConsentConfig(
        key = TextKey.Consent.TELEMEDICINE_HISTORY_SHARING,
        defaultText = "I consent to sharing my raw, uninterpreted log history with qualified telemedicine doctors only when I explicitly choose to request a consultation or export my history.",
        isRequired = true
    ),

    ConsentConfig(
        key = TextKey.Consent.MARKETING_CONSENT,
        defaultText = "default I agree to anonymized app usage tracking to help improve app performance and regional accessibility across India.",
        isRequired = false,
        showOptionalLabel = true
    )
)