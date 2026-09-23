package com.buildsol.sakhicare.domain.model

data class AuthResult(
    val token: String,
    val user: User
)