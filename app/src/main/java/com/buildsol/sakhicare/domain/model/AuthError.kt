package com.buildsol.sakhicare.domain.model

import com.buildsol.sakhicare.core.model.Error

enum class AuthError(
    override val message: String
) : Error {

    // Validation
    INVALID_EMAIL("Invalid email address"),
    INVALID_PASSWORD("Invalid password"),
    VALIDATION_FAILED("Please check the entered details"),

    // Authentication
    INVALID_CREDENTIALS("Invalid email or password"),
    INVALID_GOOGLE_TOKEN("Google authentication failed"),
    UNAUTHORIZED("Unauthorized"),
    ACCOUNT_PENDING_DELETION("Your account is pending deletion"),

    // OTP
    INVALID_OTP("Invalid verification code"),
    OTP_EXPIRED("Verification code has expired"),
    OTP_MAX_ATTEMPTS("Maximum verification attempts exceeded"),
    RATE_LIMIT_EXCEEDED("Too many requests. Please try again later"),

    // Account
    ACCOUNT_ALREADY_EXISTS("An account with this email already exists"),
    ACCOUNT_NOT_FOUND("Account not found"),
    ACCOUNT_RESTORE_FAILED("Unable to restore your account"),

    // Session
    TOKEN_EXPIRED("Your session has expired"),
    TOKEN_REVOKED("Your session is no longer valid"),

    // Network / General
    TIMEOUT("Request timed out. Please try again."),
    NO_INTERNET("No internet connection"),
    UNKNOWN("Something went wrong")
}
