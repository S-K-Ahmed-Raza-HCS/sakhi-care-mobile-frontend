package com.buildsol.sakhicare.domain.model

data class UserProfile(
    val id: String,
    val email: String,
    val name: String,
    val age: Int? = null,
    val phoneNumber: String? = null,
    val avatarUrl: String?
)