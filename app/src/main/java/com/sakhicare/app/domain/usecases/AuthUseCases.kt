package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.AuthResult
import com.sakhicare.app.domain.model.OtpInfo
import com.sakhicare.app.domain.model.OtpType
import com.sakhicare.app.domain.model.Result
import com.sakhicare.app.domain.model.SignupParams
import com.sakhicare.app.domain.repository.AuthRepository
import com.sakhicare.app.domain.repository.ProfileRepository
import javax.inject.Inject

// GoogleSignInUseCase(context) stays as you already have it. It should end in authRepository.googleLogin(idToken).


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
    suspend operator fun invoke(email: String, password: String): Result<AuthResult> =
        authRepository.restoreAccount(email.trim(), password)
}

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
    private val profileRepository: ProfileRepository

) {
    suspend operator fun invoke(allDevices: Boolean = false): Result<Unit> =
        authRepository.logout(allDevices)
}
