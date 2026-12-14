package com.sakhicare.app.data.remote.api

import com.sakhicare.app.data.remote.dto.uiText.TextResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TextApi {

    @GET("api/v1/texts")
    suspend fun getTexts(
        @Query("lang") language: String,
        @Query("format") format: String = "dict"
    ): TextResponse
}