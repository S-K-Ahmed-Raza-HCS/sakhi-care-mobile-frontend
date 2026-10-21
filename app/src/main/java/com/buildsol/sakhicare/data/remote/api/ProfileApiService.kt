package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.profile.ProfileResponse
import retrofit2.http.GET
import retrofit2.http.Header

interface ProfileApiService {

    @GET("api/v1/profile")
    suspend fun getProfile(): ProfileResponse
}