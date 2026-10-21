package com.buildsol.sakhicare.domain.model

import com.buildsol.sakhicare.core.model.Error

enum class AuthError(
    override val message: String
) : Error {

    INVALID_EMAIL("Invalid email address"),
    INVALID_PASSWORD("Invalid password"),
    INVALID_CREDENTIALS("Invalid email or password"),

    INVALID_GOOGLE_TOKEN("Google authentication failed"),
    NO_INTERNET("No internet connection"),
    UNAUTHORIZED("Unauthorized"),
    UNKNOWN("Something went wrong")
}

