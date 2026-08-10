package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.EntitlementDto
import retrofit2.http.GET
import retrofit2.http.Header

interface EntitlementApiService {
    @GET("entitlement")
    suspend fun getEntitlement(@Header("Authorization") token: String): EntitlementDto
}