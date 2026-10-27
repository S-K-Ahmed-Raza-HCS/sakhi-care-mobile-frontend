package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.Recommendation
import com.buildsol.sakhicare.domain.repository.RecommendationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecommendationsUseCase @Inject constructor(
    private val repository: RecommendationRepository
) {
    operator fun invoke(): Flow<List<Recommendation>> =
        repository.getTodayRecommendations()
}
