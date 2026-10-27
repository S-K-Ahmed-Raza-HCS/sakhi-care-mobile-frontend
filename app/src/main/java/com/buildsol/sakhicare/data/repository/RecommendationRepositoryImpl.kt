package com.buildsol.sakhicare.data.repository

import com.buildsol.sakhicare.domain.model.Recommendation
import com.buildsol.sakhicare.domain.repository.RecommendationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

// Stub data. Replace with Room/Retrofit later; the domain layer won't change.
class RecommendationRepositoryImpl @Inject constructor(): RecommendationRepository {

    override fun getTodayRecommendations(): Flow<List<Recommendation>> = flowOf(
        listOf(
            Recommendation.Insight(
                id = "insight_cramps",
                body = "You've tended to feel cramps around day 12–13. " +
                    "Logging today sharpens next month's prediction."
            ),
            Recommendation.MythBuster(
                id = "myth_sour_food",
                question = "Does eating sour food increase period bleeding?",
                correctAnswer = false,
                explanation = "No, sour foods do not increase menstrual bleeding; it's a myth."
            )
        )
    )
}
