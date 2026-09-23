package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.AuthError
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.repository.AuthRepository
import com.buildsol.sakhicare.domain.model.Result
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

        return authRepository.login(
            email = email.trim(),
            password = password
        )
    }
}