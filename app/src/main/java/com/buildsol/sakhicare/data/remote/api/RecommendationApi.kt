package com.buildsol.sakhicare.data.remote.api
import com.buildsol.sakhicare.data.remote.dto.ApiResponseDto
import com.buildsol.sakhicare.data.remote.dto.recommendation.RecommendationResponseDto
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface RecommendationApi {

    @GET("api/v1/recommendations")
    suspend fun getRecommendations(
        @Query("type") type: String = "ALL",
        @Header("x-api-key") apiKey: String? = null
    ): ApiResponseDto<RecommendationResponseDto>
}
