package com.sakhicare.app.domain.model

data class HelpSupportRequest(
    val subject: String,
    val message: String,
    val category: String? = null
)