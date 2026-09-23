package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.login.AuthResponseDto
import com.buildsol.sakhicare.data.remote.dto.login.GoogleAuthRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.LoginRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.SignupRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {

    @POST("api/v1/auth/signup")
    suspend fun signup(
        @Body body: SignupRequestDto
    ): AuthResponseDto

    @POST("api/v1/auth/login")
    suspend fun login(
        @Body body: LoginRequestDto
    ): AuthResponseDto

    @POST("api/v1/auth/google")
    suspend fun googleLogin(
        @Body body: GoogleAuthRequestDto
    ): AuthResponseDto
}