package com.sakhicare.app.data.remote.dto.recommendation
import kotlinx.serialization.Serializable

@Serializable
sealed interface RecommendationDto {
    val id: String
    val category: String
}



