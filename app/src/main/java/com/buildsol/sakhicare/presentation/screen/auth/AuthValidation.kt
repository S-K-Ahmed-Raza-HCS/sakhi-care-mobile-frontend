package com.buildsol.sakhicare.presentation.screen.auth

internal object AuthValidation {
    // Assumed password rule. Align it with the backend's validation.
    const val MIN_PASSWORD_LENGTH = 8
    const val MIN_AGE = 1
    const val MAX_AGE = 120

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun email(value: String): String? = when {
        value.isBlank() -> "Enter your email"
        !emailRegex.matches(value) -> "Enter a valid email"
        else -> null
    }

    /** Login only checks that something was typed. The server decides if it is correct. */
    fun loginPassword(value: String): String? =
        if (value.isEmpty()) "Enter your password" else null

    fun newPassword(value: String): String? =
        if (value.length < MIN_PASSWORD_LENGTH) "Use at least $MIN_PASSWORD_LENGTH characters" else null

    fun firstName(value: String): String? =
        if (value.isBlank()) "Enter your first name" else null

    fun age(value: String): String? {
        val age = value.toIntOrNull() ?: return "Enter your age"
        return if (age in MIN_AGE..MAX_AGE) null else "Enter a valid age"
    }
}
