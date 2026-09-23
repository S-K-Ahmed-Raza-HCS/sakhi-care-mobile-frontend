package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.uiText.TextResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface TextApi {

    @GET("api/v1/texts")
    suspend fun getTexts(
        @Query("lang") language: String,
        @Query("format") format: String = "dict"
    ): TextResponse
}