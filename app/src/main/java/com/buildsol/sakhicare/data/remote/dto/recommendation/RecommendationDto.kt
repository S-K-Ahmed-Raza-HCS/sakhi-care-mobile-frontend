package com.buildsol.sakhicare.data.remote.dto.recommendation
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
sealed interface RecommendationDto {
    val id: String
    val category: String
}



