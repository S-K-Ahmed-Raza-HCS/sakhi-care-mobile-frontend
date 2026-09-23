package com.buildsol.sakhicare.domain.usecases

import android.content.Context
import com.buildsol.sakhicare.domain.model.AuthError
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.repository.AuthRepository
import javax.inject.Inject

class GoogleSignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {

    suspend operator fun invoke(context : Context): Result<AuthResult> {
        return authRepository.googleLogin(context)
    }
}