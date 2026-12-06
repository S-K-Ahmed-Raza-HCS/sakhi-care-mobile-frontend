package com.buildsol.sakhicare.domain.model

data class HelpSupportResult(
    val success: Boolean,
    val message: String,
    val ticketId: String? = null
)