package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.ApiResponse
import com.buildsol.sakhicare.data.remote.dto.HelpSupportResponseDto
import com.buildsol.sakhicare.data.remote.dto.SuggestionResponseDto
import com.buildsol.sakhicare.data.remote.dto.SubmitHelpRequestDto
import com.buildsol.sakhicare.data.remote.dto.SubmitSuggestionRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface HelpSupportApiService {

    @POST("api/v1/help")
    suspend fun submitHelpRequest(
        @Body request: SubmitHelpRequestDto
    ): Response<ApiResponse<HelpSupportResponseDto>>

    @POST("api/v1/suggestion")
    suspend fun submitSuggestion(
        @Body request: SubmitSuggestionRequestDto
    ): Response<ApiResponse<SuggestionResponseDto>>
}