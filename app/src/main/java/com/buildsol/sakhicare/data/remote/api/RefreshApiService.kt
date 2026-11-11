
package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.login.RefreshTokenRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.RefreshTokenResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface RefreshApiService {

    @POST("api/v1/auth/refresh-token")
    suspend fun refreshToken(
        @Body request: RefreshTokenRequestDto
    ): RefreshTokenResponseDto
}
