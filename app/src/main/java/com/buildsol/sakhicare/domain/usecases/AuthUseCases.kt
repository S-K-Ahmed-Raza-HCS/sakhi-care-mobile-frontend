package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.AuthError
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.AuthSession
import com.buildsol.sakhicare.domain.model.OtpInfo
import com.buildsol.sakhicare.domain.model.OtpType
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.SignupParams
import com.buildsol.sakhicare.domain.repository.AuthRepository
import javax.inject.Inject

// GoogleSignInUseCase(context) stays as you already have it. It should end in authRepository.googleLogin(idToken).

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        rememberMe: Boolean
    ): Result<AuthResult> = authRepository.login(email.trim(), password)
}

class SignupUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(params: SignupParams): Result<AuthResult> =
        authRepository.signup(
            email = params.email.trim(),
            name = params.name.trim(),
            password = params.password.trim(),
            otpCode = params.otpCode,
            phoneNumber = params.phoneNumber,
            age = params.age
        )
}

class SendOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, type: OtpType): Result<OtpInfo> =
        authRepository.sendOtp(email.trim(), type)
}

class VerifyOtpUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, code: String, type: OtpType): Result<Unit> =
        authRepository.verifyOtp(email.trim(), code, type)
}

class ResetPasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        otpCode: String,
        newPassword: String
    ): Result<Unit> = authRepository.resetPassword(email.trim(), otpCode, newPassword)
}

class RestoreAccountUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String):Result<Unit>  = Result.failure(
        AuthError("No impl"))

}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(allDevices: Boolean = false): Result<Unit> =
        authRepository.logout(allDevices)
}
