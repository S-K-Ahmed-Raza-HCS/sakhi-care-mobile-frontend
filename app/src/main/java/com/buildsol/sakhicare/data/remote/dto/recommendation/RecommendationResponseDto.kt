package com.buildsol.sakhicare.data.remote.dto.recommendation
import kotlinx.serialization.Serializable

@Serializable
data class RecommendationResponseDto(
    val items: List<RecommendationDto>
)
