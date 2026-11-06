package com.buildsol.sakhicare.presentation.screen.auth.forgot

import com.buildsol.sakhicare.presentation.screen.auth.otp.OtpUiState

enum class ForgotStep { EMAIL, NEW_PASSWORD, SUCCESS }

data class ForgotPasswordUiState(
    val step: ForgotStep = ForgotStep.EMAIL,
    val email: String = "",
    val newPassword: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmError: String? = null,
    val formError: String? = null,
    val isLoading: Boolean = false,
    val otp: OtpUiState = OtpUiState()
)

sealed interface ForgotPasswordAction {
    data object BackClicked : ForgotPasswordAction
    data class EmailChanged(val value: String) : ForgotPasswordAction
    data object SendCodeClicked : ForgotPasswordAction

    data class OtpCodeChanged(val value: String) : ForgotPasswordAction
    data object OtpVerifyClicked : ForgotPasswordAction
    data object OtpResendClicked : ForgotPasswordAction
    data object OtpDismissed : ForgotPasswordAction

    data class NewPasswordChanged(val value: String) : ForgotPasswordAction
    data class ConfirmPasswordChanged(val value: String) : ForgotPasswordAction
    data object TogglePasswordVisibility : ForgotPasswordAction
    data object ResetPasswordClicked : ForgotPasswordAction
}

sealed interface ForgotPasswordEvent {
    data object NavigateBack : ForgotPasswordEvent
}
