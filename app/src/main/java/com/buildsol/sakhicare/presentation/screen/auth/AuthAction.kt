package com.buildsol.sakhicare.presentation.screen.auth

import android.content.Context

sealed interface AuthAction {
    data object BackClicked : AuthAction
    data class ModeChanged(val mode: AuthMode) : AuthAction

    data class EmailChanged(val value: String) : AuthAction
    data class PasswordChanged(val value: String) : AuthAction
    data object TogglePasswordVisibility : AuthAction
    data class RememberMeChanged(val checked: Boolean) : AuthAction
    data class FirstNameChanged(val value: String) : AuthAction
    data class LastNameChanged(val value: String) : AuthAction
    data class AgeChanged(val value: String) : AuthAction
    data class TermsChecked(val checked: Boolean) : AuthAction

    data object TermsClicked : AuthAction
    data object ForgotPasswordClicked : AuthAction
    data object LoginClicked : AuthAction
    data object RegisterClicked : AuthAction

    // Only use this context for the call itself. Never store it.
    data class GoogleClicked(val context: Context) : AuthAction

    data class OtpCodeChanged(val value: String) : AuthAction
    data object OtpVerifyClicked : AuthAction
    data object OtpResendClicked : AuthAction
    data object OtpDismissed : AuthAction

    data object RestoreAccountConfirmed : AuthAction
    data object RestoreDialogDismissed : AuthAction
}
