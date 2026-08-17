package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.ConsentRequestDto
import com.buildsol.sakhicare.data.remote.dto.ConsentResponseDto
import com.buildsol.sakhicare.data.remote.dto.PrivacyScreenDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface PrivacyApiService {

    @GET("ui/screens/PRIVACY_POLICY_SCREEN")
    suspend fun getPrivacyPolicyScreen(
        @Header("Accept-Language") language: String? = null,
        @Header("x-app-version") appVersion: Int? = null
    ): PrivacyScreenDto

    @POST("consent/submit")
    suspend fun submitConsent(
        @Header("Authorization") token: String? = null,
        @Body body: ConsentRequestDto
    ): ConsentResponseDto
}