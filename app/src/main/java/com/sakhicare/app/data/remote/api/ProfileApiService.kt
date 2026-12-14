package com.sakhicare.app.data.remote.api

import com.sakhicare.app.data.remote.dto.ApiResponse
import com.sakhicare.app.data.remote.dto.profile.AccountDeletionDataDto
import com.sakhicare.app.data.remote.dto.profile.ProfileResponse
import com.sakhicare.app.data.remote.dto.profile.UpdateProfileRequestDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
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