package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.Recommendation
import com.buildsol.sakhicare.domain.repository.RecommendationRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import com.buildsol.sakhicare.domain.model.Result

class GetRecommendationsUseCase @Inject constructor(
    private val repository: RecommendationRepository
) {
    suspend operator fun invoke(): Result<List<Recommendation>> =
        repository.getTodayRecommendations()
}
