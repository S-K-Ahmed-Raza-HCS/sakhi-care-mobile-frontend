package com.sakhicare.app.data.remote.api

import com.sakhicare.app.data.remote.dto.appConfig.AppConfigResponse
import retrofit2.http.GET

interface ConfigApi {

    @GET("api/v1/config")
    suspend fun getConfig(): AppConfigResponse
}