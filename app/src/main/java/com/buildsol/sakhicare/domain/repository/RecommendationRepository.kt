package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.Recommendation
import com.buildsol.sakhicare.domain.model.Result

interface RecommendationRepository {
    suspend fun getTodayRecommendations(): Result<List<Recommendation>>
}
