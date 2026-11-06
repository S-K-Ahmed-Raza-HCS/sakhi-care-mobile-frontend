package com.buildsol.sakhicare.presentation.screen.auth.forgot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.buildsol.sakhicare.domain.model.AuthError
import com.buildsol.sakhicare.domain.model.OtpType
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.usecases.ResetPasswordUseCase
import com.buildsol.sakhicare.domain.usecases.SendOtpUseCase
import com.buildsol.sakhicare.domain.usecases.VerifyOtpUseCase
import com.buildsol.sakhicare.presentation.screen.auth.AuthValidation
import com.buildsol.sakhicare.presentation.screen.auth.otp.OtpController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val resetPasswordUseCase: ResetPasswordUseCase,
    sendOtpUseCase: SendOtpUseCase,
    verifyOtpUseCase: VerifyOtpUseCase
) : ViewModel() {

    private val otp = OtpController(
        scope = viewModelScope,
        type = OtpType.PASSWORD_RESET,
        sendOtpUseCase = sendOtpUseCase,
        verifyOtpUseCase = verifyOtpUseCase
    )

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = combine(_uiState, otp.state) { state, otpState ->
        state.copy(otp = otpState)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ForgotPasswordUiState())

    private val _events = Channel<ForgotPasswordEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    // Set once the OTP was accepted. Needed again by the reset call.
    private var verifiedCode: String? = null

    fun onAction(action: ForgotPasswordAction) {
        when (action) {
            ForgotPasswordAction.BackClicked -> sendEvent(ForgotPasswordEvent.NavigateBack)

            is ForgotPasswordAction.EmailChanged -> _uiState.update {
                it.copy(
                    email = action.value.filterNot(Char::isWhitespace),
                    emailError = null,
                    formError = null
                )
            }
            ForgotPasswordAction.SendCodeClicked -> sendCode()

            is ForgotPasswordAction.OtpCodeChanged -> otp.onCodeChanged(action.value)
            ForgotPasswordAction.OtpVerifyClicked -> verifyOtp()
            ForgotPasswordAction.OtpResendClicked -> otp.resend(_uiState.value.email)
            ForgotPasswordAction.OtpDismissed -> {
                if (!_uiState.value.isLoading) otp.dismiss()
            }

            is ForgotPasswordAction.NewPasswordChanged -> _uiState.update {
                it.copy(newPassword = action.value, passwordError = null, formError = null)
            }
            is ForgotPasswordAction.ConfirmPasswordChanged -> _uiState.update {
                it.copy(confirmPassword = action.value, confirmError = null, formError = null)
            }
            ForgotPasswordAction.TogglePasswordVisibility -> _uiState.update {
                it.copy(isPasswordVisible = !it.isPasswordVisible)
            }
            ForgotPasswordAction.ResetPasswordClicked -> resetPassword()
        }
    }

    private fun sendCode() {
        val state = _uiState.value
        if (state.isLoading) return

        val emailError = AuthValidation.email(state.email)
        if (emailError != null) {
            _uiState.update { it.copy(emailError = emailError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, formError = null) }
            val error = otp.send(state.email)
            _uiState.update { it.copy(isLoading = false, formError = error) }
        }
    }

    private fun verifyOtp() {
        val state = _uiState.value
        if (state.isLoading || !otp.state.value.canVerify) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val accepted = otp.verify(state.email)
            if (accepted) {
                verifiedCode = otp.code
                otp.dismiss()
            }

            _uiState.update {
                it.copy(
                    isLoading = false,
                    step = if (accepted) ForgotStep.NEW_PASSWORD else it.step
                )
            }
        }
    }

    private fun resetPassword() {
        val state = _uiState.value
        val code = verifiedCode
        if (state.isLoading || code == null) return

        val passwordError = AuthValidation.newPassword(state.newPassword)
        val confirmError = if (state.confirmPassword != state.newPassword) {
            "Passwords do not match"
        } else {
            null
        }
        if (passwordError != null || confirmError != null) {
            _uiState.update { it.copy(passwordError = passwordError, confirmError = confirmError) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, formError = null) }

            when (val result = resetPasswordUseCase(state.email, code, state.newPassword)) {
                is Result.Success -> {
                    verifiedCode = null
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            step = ForgotStep.SUCCESS,
                            newPassword = "",
                            confirmPassword = ""
                        )
                    }
                }
                is Result.Failure -> {
                    val codeRejected = result.error == AuthError.INVALID_OTP ||
                        result.error == AuthError.OTP_EXPIRED
                    if (codeRejected) {
                        // The verified code is no longer valid, so start again from the email step
                        verifiedCode = null
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                step = ForgotStep.EMAIL,
                                formError = result.error.message
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = false, formError = result.error.message) }
                    }
                }
            }
        }
    }

    private fun sendEvent(event: ForgotPasswordEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}
