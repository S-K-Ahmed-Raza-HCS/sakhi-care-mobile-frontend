package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.login.AuthActionResponseDto
import com.buildsol.sakhicare.data.remote.dto.login.AuthResponseDto
import com.buildsol.sakhicare.data.remote.dto.login.GoogleAuthRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.LoginRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.LogoutRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.PasswordResetRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.RefreshTokenRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.RefreshTokenResponseDto
import com.buildsol.sakhicare.data.remote.dto.login.RestoreAccountRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.SendOtpRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.SignupRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.VerifyOtpRequestDto
import retrofit2.http.Body
import retrofit2.http.POST
interface AuthApiService {

    @POST("api/v1/auth/otp/send")
    suspend fun sendOtp(
        @Body request: SendOtpRequestDto
    ): AuthActionResponseDto

    @POST("api/v1/auth/otp/verify")
    suspend fun verifyOtp(
        @Body request: VerifyOtpRequestDto
    ): AuthActionResponseDto

    @POST("api/v1/auth/signup")
    suspend fun signup(
        @Body request: SignupRequestDto
    ): AuthResponseDto

    @POST("api/v1/auth/login")
    suspend fun login(
        @Body request: LoginRequestDto
    ): AuthResponseDto

    @POST("api/v1/auth/google")
    suspend fun googleLogin(
        @Body request: GoogleAuthRequestDto
    ): AuthResponseDto

    @POST("api/v1/auth/refresh-token")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequestDto
    ): RefreshTokenResponseDto

    @POST("api/v1/auth/password-reset")
    suspend fun resetPassword(
        @Body request: PasswordResetRequestDto
    ): AuthActionResponseDto

    @POST("api/v1/auth/logout")
    suspend fun logout(
        @Body request: LogoutRequestDto
    ): AuthActionResponseDto

    @POST("api/v1/auth/restore-account")
    suspend fun restoreAccount(
        @Body request: RestoreAccountRequestDto
    ): AuthResponseDto
}