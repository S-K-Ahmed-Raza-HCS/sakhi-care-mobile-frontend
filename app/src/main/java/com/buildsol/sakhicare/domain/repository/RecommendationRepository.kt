package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.Recommendation
import kotlinx.coroutines.flow.Flow

interface RecommendationRepository {
    fun getTodayRecommendations(): Flow<List<Recommendation>>
}
