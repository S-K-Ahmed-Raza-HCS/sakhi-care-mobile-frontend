package com.buildsol.sakhicare.presentation.screen.auth

import com.buildsol.sakhicare.presentation.screen.auth.otp.OtpUiState

enum class AuthMode(val label: String) {
    LOGIN("Log In"),
    REGISTER("Sign Up")
}

data class AuthFieldErrors(
    val email: String? = null,
    val password: String? = null,
    val firstName: String? = null,
    val age: String? = null,
    val terms: String? = null
) {
    val hasAny: Boolean
        get() = email != null || password != null || firstName != null || age != null || terms != null
}

data class AuthUiState(
    val mode: AuthMode = AuthMode.LOGIN,

    // Shared by both tabs, so switching tabs keeps what the user typed
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,

    // Login only
    val rememberMe: Boolean = false,

    // Register only
    val firstName: String = "",
    val lastName: String = "",
    val age: String = "",
    val termsAccepted: Boolean = false,

    val errors: AuthFieldErrors = AuthFieldErrors(),
    val formError: String? = null,
    val isLoading: Boolean = false,
    val showRestoreDialog: Boolean = false,
    val otp: OtpUiState = OtpUiState()
)
