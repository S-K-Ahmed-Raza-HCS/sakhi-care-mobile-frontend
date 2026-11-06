package com.buildsol.sakhicare.presentation.screen.auth

/** One-shot events. User input is [AuthAction]. */
sealed interface AuthEvent {
    data object NavigateBack : AuthEvent
    data object NavigateToHome : AuthEvent
    data object NavigateToForgotPassword : AuthEvent
    data object NavigateToTerms : AuthEvent
}
