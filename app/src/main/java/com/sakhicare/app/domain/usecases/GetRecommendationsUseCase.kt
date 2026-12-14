package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.model.Recommendation
import com.sakhicare.app.domain.repository.RecommendationRepository
import javax.inject.Inject
import com.sakhicare.app.domain.model.Result

class GetRecommendationsUseCase @Inject constructor(
    private val repository: RecommendationRepository
) {
    suspend operator fun invoke(): Result<List<Recommendation>> =
        repository.getTodayRecommendations()
}
