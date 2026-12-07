package com.buildsol.sakhicare.domain.model

data class HelpSupportResult(
    val id: String,
    val subject: String,
    val message: String,
    val category: String,
    val status: String,
    val createdAt: String
)