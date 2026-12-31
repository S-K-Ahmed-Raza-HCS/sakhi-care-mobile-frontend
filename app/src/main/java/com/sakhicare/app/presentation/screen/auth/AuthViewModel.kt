package com.sakhicare.app.presentation.screen.auth

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sakhicare.app.domain.model.AuthError
import com.sakhicare.app.domain.model.OtpType
import com.sakhicare.app.domain.model.Result
import com.sakhicare.app.domain.model.SignupParams
import com.sakhicare.app.domain.usecases.GetRememberMeProfileUseCase
import com.sakhicare.app.domain.usecases.GoogleSignInUseCase
import com.sakhicare.app.domain.usecases.LoginUseCase
import com.sakhicare.app.domain.usecases.RestoreAccountUseCase
import com.sakhicare.app.domain.usecases.SaveRememberMeProfileUseCase
import com.sakhicare.app.domain.usecases.SendOtpUseCase
import com.sakhicare.app.domain.usecases.SignupUseCase
import com.sakhicare.app.domain.usecases.VerifyOtpUseCase
import com.sakhicare.app.presentation.screen.auth.otp.OtpController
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
class AuthViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val signupUseCase: SignupUseCase,
    private val googleSignInUseCase: GoogleSignInUseCase,
    private val restoreAccountUseCase: RestoreAccountUseCase,
    private val saveRememberMeProfileUseCase: SaveRememberMeProfileUseCase,
    private val getRememberMeProfileUseCase: GetRememberMeProfileUseCase,
    sendOtpUseCase: SendOtpUseCase,
    verifyOtpUseCase: VerifyOtpUseCase
) : ViewModel() {

    init {
        loadSavedProfile()
    }

    private fun loadSavedProfile() {
        viewModelScope.launch {
            val savedProfile = getRememberMeProfileUseCase()
            if (savedProfile != null) {
                _uiState.update {
                    it.copy(
                        email = savedProfile.email,
                        password = savedProfile.password,
                        rememberMe = true
                    )
                }
            }
        }
    }

    private val otp = OtpController(
        scope = viewModelScope,
        type = OtpType.SIGNUP_VERIFICATION,
        sendOtpUseCase = sendOtpUseCase,
        verifyOtpUseCase = verifyOtpUseCase
    )

    private val _uiState = MutableStateFlow(AuthUiState())

    // The OTP dialog state lives in OtpController and is merged into the single UI state here
    val uiState: StateFlow<AuthUiState> = combine(_uiState, otp.state) { state, otpState ->
        state.copy(otp = otpState)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AuthUiState())

    private val _events = Channel<AuthEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: AuthAction) {
        when (action) {
            AuthAction.BackClicked -> sendEvent(AuthEvent.NavigateBack)

            is AuthAction.ModeChanged -> _uiState.update {
                it.copy(email =  "" , password = "",mode = action.mode, errors = AuthFieldErrors(), formError = null)
            }
            is AuthAction.EmailChanged -> _uiState.update {
                it.copy(
                    email = action.value.filterNot(Char::isWhitespace),
                    errors = it.errors.copy(email = null),
                    formError = null
                )
            }
            is AuthAction.PasswordChanged -> _uiState.update {
                it.copy(
                    password = action.value,
                    errors = it.errors.copy(password = null),
                    formError = null
                )
            }
            AuthAction.TogglePasswordVisibility -> _uiState.update {
                it.copy(isPasswordVisible = !it.isPasswordVisible)
            }
            is AuthAction.RememberMeChanged -> _uiState.update { it.copy(rememberMe = action.checked) }
            is AuthAction.FirstNameChanged -> _uiState.update {
                it.copy(
                    firstName = action.value,
                    errors = it.errors.copy(firstName = null),
                    formError = null
                )
            }
            is AuthAction.LastNameChanged -> _uiState.update { it.copy(lastName = action.value) }
            is AuthAction.AgeChanged -> _uiState.update {
                it.copy(
                    age = action.value.filter(Char::isDigit).take(3),
                    errors = it.errors.copy(age = null),
                    formError = null
                )
            }
            is AuthAction.TermsChecked -> _uiState.update {
                it.copy(termsAccepted = action.checked, errors = it.errors.copy(terms = null))
            }

            AuthAction.TermsClicked -> sendEvent(AuthEvent.NavigateToTerms)
            AuthAction.ForgotPasswordClicked -> sendEvent(AuthEvent.NavigateToForgotPassword)
            AuthAction.LoginClicked -> login()
            AuthAction.RegisterClicked -> register()
            is AuthAction.GoogleClicked -> googleLogin(action.context)

            is AuthAction.OtpCodeChanged -> otp.onCodeChanged(action.value)
            AuthAction.OtpVerifyClicked -> verifyOtpAndSignup()
            AuthAction.OtpResendClicked -> otp.resend(_uiState.value.email)
            AuthAction.OtpDismissed -> {
                if (!_uiState.value.isLoading) otp.dismiss()
            }

            AuthAction.RestoreAccountConfirmed -> restoreAccount()
            AuthAction.RestoreDialogDismissed -> _uiState.update { it.copy(showRestoreDialog = false) }
        }
    }

    private fun login() {
        val state = _uiState.value
        if (state.isLoading) return

        val errors = AuthFieldErrors(
            email = AuthValidation.email(state.email),
            password = AuthValidation.loginPassword(state.password)
        )
        if (errors.hasAny) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, formError = null) }

            when (val result = loginUseCase(state.email, state.password)) {
                is Result.Success -> {
                    saveRememberMeProfileUseCase(
                        email = state.email,
                        password = state.password,
                        isRememberMe = state.rememberMe
                    )
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(AuthEvent.NavigateToHome)
                }
                is Result.Failure -> {
                    if (result.error == AuthError.ACCOUNT_PENDING_DELETION) {
                        _uiState.update { it.copy(isLoading = false, showRestoreDialog = true) }
                    } else {
                        _uiState.update { it.copy(isLoading = false, formError = result.error.message) }
                    }
                }
            }
        }
    }

    /** Register step 1: validate, then send the OTP. The dialog opens when the code was sent. */
    private fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        val errors = AuthFieldErrors(
            email = AuthValidation.email(state.email),
            password = AuthValidation.newPassword(state.password),
            firstName = AuthValidation.firstName(state.firstName),
            age = AuthValidation.age(state.age),
            terms = if (state.termsAccepted) null else "Please accept the Terms of Conditions"
        )
        if (errors.hasAny) {
            _uiState.update { it.copy(errors = errors) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, formError = null) }
            val error = otp.send(state.email)
            _uiState.update { it.copy(isLoading = false, formError = error) }
        }
    }

    /** Register step 2: verify the OTP, then create the account with the verified code. */
    private fun verifyOtpAndSignup() {
        val state = _uiState.value
        if (state.isLoading || !otp.state.value.canVerify) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            if (!otp.verify(state.email)) {
                _uiState.update { it.copy(isLoading = false) }
                return@launch
            }

            val params = SignupParams(
                email = state.email,
                password = state.password,
                name = "${state.firstName.trim()} ${state.lastName.trim()}".trim(),
                age = state.age.toInt(), // already validated before the OTP was sent
                otpCode = otp.code
            )

            when (val result = signupUseCase(params)) {
                is Result.Success -> {
                    otp.dismiss()
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(AuthEvent.NavigateToHome)
                }
                is Result.Failure -> {
                    // For example CONFLICT: the email is already registered
                    otp.dismiss()
                    _uiState.update { it.copy(isLoading = false, formError = result.error.message) }
                }
            }
        }
    }

    private fun googleLogin(context: Context) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, formError = null) }

            when (val result = googleSignInUseCase(context)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(AuthEvent.NavigateToHome)
                }
                is Result.Failure -> {
                    _uiState.update { it.copy(isLoading = false, formError = result.error.message) }
                }
            }
        }
    }

    private fun restoreAccount() {
        val state = _uiState.value
        if (state.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, showRestoreDialog = false, formError = null) }

            when (val result = restoreAccountUseCase(state.email, state.password)) {
                is Result.Success -> {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(AuthEvent.NavigateToHome)
                }
                is Result.Failure -> {
                    _uiState.update { it.copy(isLoading = false, formError = result.error.message) }
                }
            }
        }
    }

    private fun sendEvent(event: AuthEvent) {
        viewModelScope.launch { _events.send(event) }
    }
}
