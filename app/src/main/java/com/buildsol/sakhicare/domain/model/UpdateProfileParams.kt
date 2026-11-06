package com.buildsol.sakhicare.domain.model

/**
 * Only non-null fields are sent in the PATCH request.
 * null means "unchanged".
 */
data class UpdateProfileParams(
    val name: String? = null,
    val age: Int? = null,
    val phoneNumber: String? = null,
    val avatarUrl: String? = null
)