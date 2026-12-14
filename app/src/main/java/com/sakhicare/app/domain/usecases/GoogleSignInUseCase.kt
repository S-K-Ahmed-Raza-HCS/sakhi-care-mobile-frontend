package com.sakhicare.app.domain.usecases

import android.content.Context
import com.sakhicare.app.domain.model.AuthResult
import com.sakhicare.app.domain.model.Result
import com.sakhicare.app.domain.repository.AuthRepository
import javax.inject.Inject

class GoogleSignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(context : Context): Result<AuthResult> {
        return authRepository.googleLogin(context)
    }
}