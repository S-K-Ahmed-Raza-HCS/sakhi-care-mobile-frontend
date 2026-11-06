package com.buildsol.sakhicare.data.remote.dto.recommendation

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("MYTH_BUSTER")
data class MythBusterDto(
    override val id: String,
    override val category: String,
    val question: String,
    val correctAnswer: Boolean,
    val explanation: String
) : RecommendationDto