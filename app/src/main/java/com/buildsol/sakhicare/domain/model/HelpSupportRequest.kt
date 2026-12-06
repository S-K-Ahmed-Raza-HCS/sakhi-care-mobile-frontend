package com.buildsol.sakhicare.domain.model

data class HelpSupportRequest(
    val category: HelpSupportCategory,
    val message: String
)