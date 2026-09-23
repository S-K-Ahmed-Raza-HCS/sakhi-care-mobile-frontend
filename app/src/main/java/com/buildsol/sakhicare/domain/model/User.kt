package com.buildsol.sakhicare.domain.model

data class User(
    val id: String,
    val email: String,
    val name: String?,
    val role: String,
    val avatarUrl: String?
)