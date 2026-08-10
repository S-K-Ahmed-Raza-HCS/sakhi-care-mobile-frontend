package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.ProfileDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PUT

interface ProfileApiService {
    @GET("profile")
    suspend fun getProfile(@Header("Authorization") token: String): ProfileDto

    @PUT("profile")
    suspend fun updateProfile(
        @Header("Authorization") token: String,
        @Body body: ProfileDto
    ): ProfileDto
}