package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.Recommendation
import com.sakhicare.app.domain.model.Result

interface RecommendationRepository {
    suspend fun getTodayRecommendations(): Result<List<Recommendation>>
}
