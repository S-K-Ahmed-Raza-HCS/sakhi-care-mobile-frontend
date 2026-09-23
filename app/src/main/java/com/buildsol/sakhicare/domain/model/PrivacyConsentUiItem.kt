package com.buildsol.sakhicare.domain.model

data class PrivacyConsentUiItem(
    val key:String,
    val text: String,
    val isRequired: Boolean,
    val checked: Boolean = false,
    val showOptionalLabel: Boolean = false
)