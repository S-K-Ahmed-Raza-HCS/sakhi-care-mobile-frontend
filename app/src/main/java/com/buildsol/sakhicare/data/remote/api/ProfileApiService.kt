package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.ApiResponse
import com.buildsol.sakhicare.data.remote.dto.profile.AccountDeletionDataDto
import com.buildsol.sakhicare.data.remote.dto.profile.ProfileResponse
import com.buildsol.sakhicare.data.remote.dto.profile.UpdateProfileRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH

interface ProfileApiService {

    @GET("api/v1/profile")
    suspend fun getProfile(): ProfileResponse

    @PATCH("api/v1/profile")
    suspend fun updateProfile(
        @Body request: UpdateProfileRequestDto
    ) : ProfileResponse

    @DELETE("api/v1/profile")
    suspend fun deleteAccount() : ApiResponse<AccountDeletionDataDto>

}