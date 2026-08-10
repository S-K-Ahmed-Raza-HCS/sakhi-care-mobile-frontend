package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.AuthResponseDto
import com.buildsol.sakhicare.data.remote.dto.LoginRequestDto
import com.buildsol.sakhicare.data.remote.dto.RefreshRequestDto
import com.buildsol.sakhicare.data.remote.dto.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequestDto): AuthResponseDto

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequestDto): AuthResponseDto

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequestDto): AuthResponseDto
}