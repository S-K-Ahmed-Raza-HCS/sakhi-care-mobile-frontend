package com.buildsol.sakhicare.presentation.screen.auth.otp

import com.buildsol.sakhicare.domain.model.AuthError
import com.buildsol.sakhicare.domain.model.OtpType
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.usecases.SendOtpUseCase
import com.buildsol.sakhicare.domain.usecases.VerifyOtpUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * OTP dialog logic shared by the register and forgot-password view models,
 * so the cooldown timer and the error handling exist only once.
 */
class OtpController(
    private val scope: CoroutineScope,
    private val type: OtpType,
    private val sendOtpUseCase: SendOtpUseCase,
    private val verifyOtpUseCase: VerifyOtpUseCase
) {
    private val _state = MutableStateFlow(OtpUiState())
    val state: StateFlow<OtpUiState> = _state.asStateFlow()

    private var timerJob: Job? = null

    /** The code the user typed. Still available after a successful [verify]. */
    val code: String get() = _state.value.code

    /** Sends a code and opens the dialog. Returns an error message, or null on success. */
    suspend fun send(email: String): String? {
        _state.update { it.copy(isResending = true, error = null) }

        return when (val result = sendOtpUseCase(email, type)) {
            is Result.Success -> {
                val cooldown = result.value.cooldownSeconds
                _state.value = OtpUiState(isVisible = true, resendSeconds = cooldown)
                startTimer(cooldown)
                null
            }
            is Result.Failure -> {
                _state.update { it.copy(isResending = false) }
                result.error.message
            }
        }
    }

    /** Resend from inside the dialog. Errors are shown in the dialog. */
    fun resend(email: String) {
        val current = _state.value
        if (current.resendSeconds > 0 || current.isResending || current.isVerifying) return

        scope.launch {
            val error = send(email)
            if (error != null) _state.update { it.copy(error = error) }
        }
    }

    fun onCodeChanged(value: String) {
        if (_state.value.requiresNewCode) return
        _state.update {
            it.copy(code = value.filter(Char::isDigit).take(OTP_LENGTH), error = null)
        }
    }

    /** Returns true when the server accepted the code. */
    suspend fun verify(email: String): Boolean {
        val current = _state.value
        if (!current.canVerify) return false

        _state.update { it.copy(isVerifying = true, error = null) }

        return when (val result = verifyOtpUseCase(email, current.code, type)) {
            is Result.Success -> {
                _state.update { it.copy(isVerifying = false) }
                true
            }
            is Result.Failure -> {
                val code = result.error
                val needsNewCode = code == AuthError.OTP_EXPIRED ||
                    code == AuthError.OTP_MAX_ATTEMPTS
                _state.update {
                    it.copy(
                        isVerifying = false,
                        code = "",
                        error = result.error.message,
                        requiresNewCode = needsNewCode
                    )
                }
                false
            }
        }
    }

    fun dismiss() {
        timerJob?.cancel()
        _state.value = OtpUiState()
    }

    private fun startTimer(seconds: Int) {
        timerJob?.cancel()
        timerJob = scope.launch {
            var remaining = seconds
            while (remaining > 0) {
                delay(1_000)
                remaining--
                _state.update { it.copy(resendSeconds = remaining) }
            }
        }
    }
}
