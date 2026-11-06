package com.buildsol.sakhicare.presentation.screen.auth.otp

const val OTP_LENGTH = 4

data class OtpUiState(
    val isVisible: Boolean = false,
    val code: String = "",
    val error: String? = null,
    val isVerifying: Boolean = false,
    val isResending: Boolean = false,
    val resendSeconds: Int = 0,
    // The code expired or the attempts ran out, so a new one must be requested
    val requiresNewCode: Boolean = false
) {
    val canVerify: Boolean
        get() = code.length == OTP_LENGTH && !isVerifying && !isResending && !requiresNewCode
}
