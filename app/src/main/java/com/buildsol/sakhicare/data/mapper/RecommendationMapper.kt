package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.recommendation.InsightDto
import com.buildsol.sakhicare.data.remote.dto.recommendation.MythBusterDto
import com.buildsol.sakhicare.data.remote.dto.recommendation.RecommendationDto
import com.buildsol.sakhicare.domain.model.Recommendation

fun RecommendationDto.toDomain(): Recommendation {
    return when (this) {
        is InsightDto -> Recommendation.Insight(
            id = id,
            body = body
        )

        is MythBusterDto -> Recommendation.MythBuster(
            id = id,
            question = question,
            correctAnswer = correctAnswer,
            explanation = explanation
        )
    }
}