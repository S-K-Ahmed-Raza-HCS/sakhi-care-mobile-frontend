package com.buildsol.sakhicare.domain.repository

import android.content.Context
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.AuthTokens
import com.buildsol.sakhicare.domain.model.OtpInfo
import com.buildsol.sakhicare.domain.model.OtpType
import com.buildsol.sakhicare.domain.model.Result

interface AuthRepository {

    suspend fun sendOtp(
        email: String,
        type: OtpType
    ): Result<OtpInfo>

    suspend fun verifyOtp(
        email: String,
        code: String,
        type: OtpType
    ): Result<Unit>

    suspend fun signup(
        email: String,
        password: String,
        otpCode: String,
        name: String,
        phoneNumber: String? = null,
        age: Int? = null
    ): Result<AuthResult>

    suspend fun login(
        email: String,
        password: String
    ): Result<AuthResult>

    suspend fun googleLogin(context: Context): Result<AuthResult>

    suspend fun refreshToken(): Result<AuthTokens>

    suspend fun resetPassword(
        email: String,
        otpCode: String,
        newPassword: String
    ): Result<Unit>

    suspend fun logout(
        allDevices: Boolean = false
    ): Result<Unit>

    suspend fun restoreAccount(
        email: String,
        password: String
    ): Result<AuthResult>
}

