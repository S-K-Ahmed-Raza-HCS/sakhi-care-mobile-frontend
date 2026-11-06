package com.buildsol.sakhicare.data.remote.dto.recommendation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("INSIGHT")
data class InsightDto(
    override val id: String,
    override val category: String,
    val body: String
) : RecommendationDto