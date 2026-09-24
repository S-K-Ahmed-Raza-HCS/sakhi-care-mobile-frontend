package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.appConfig.AppConfigResponse
import com.buildsol.sakhicare.data.remote.dto.appConfig.AppConfigResponseDto
import retrofit2.http.GET

interface ConfigApi {

    @GET("api/v1/config")
    suspend fun getConfig(): AppConfigResponse
}