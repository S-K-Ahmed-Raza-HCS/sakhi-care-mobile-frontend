package com.sakhicare.app.data.remote.api

import com.sakhicare.app.data.remote.dto.ApiResponse
import com.sakhicare.app.data.remote.dto.HelpSupportResponseDto
import com.sakhicare.app.data.remote.dto.SuggestionResponseDto
import com.sakhicare.app.data.remote.dto.SubmitHelpRequestDto
import com.sakhicare.app.data.remote.dto.SubmitSuggestionRequestDto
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