package com.buildsol.sakhicare.domain.repository

import android.content.Context
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.Result
interface AuthRepository {

    suspend fun signup(
        email: String,
        password: String,
        name: String? = null
    ): Result<AuthResult>

    suspend fun login(
        email: String,
        password: String
    ): Result<AuthResult>

    suspend fun googleLogin(context : Context): Result<AuthResult>
}