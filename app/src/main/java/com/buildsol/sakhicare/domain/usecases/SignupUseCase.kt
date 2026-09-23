package com.buildsol.sakhicare.domain.usecase.auth

import com.buildsol.sakhicare.domain.model.AuthError
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.repository.AuthRepository
import javax.inject.Inject

class SignupUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(
        email: String,
        password: String,
        name: String?
    ): Result<AuthResult> {

        if (email.isBlank()) {
            return Result.failure(AuthError.INVALID_EMAIL)
        }

        if (password.length < 8) {
            return Result.failure(AuthError.INVALID_PASSWORD)
        }

        return authRepository.signup(
            email = email.trim(),
            password = password,
            name = name?.trim()
        )
    }
}