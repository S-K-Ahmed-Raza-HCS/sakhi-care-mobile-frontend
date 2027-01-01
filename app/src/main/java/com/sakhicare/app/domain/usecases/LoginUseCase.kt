package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.AuthError
import com.sakhicare.app.domain.model.AuthResult
import com.sakhicare.app.domain.repository.AuthRepository
import com.sakhicare.app.domain.model.Result
import javax.inject.Inject


class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(
        email: String,
        password: String
    ): Result<AuthResult> {

        if (email.isBlank()) {
            return Result.failure(AuthError.INVALID_EMAIL)
        }

        if (password.isBlank()) {
            return Result.failure(AuthError.INVALID_PASSWORD)
        }
        println("email : $email and password : $password")
        return authRepository.login(
            email = email.trim(),
            password = password
        )
    }
}