package com.buildsol.sakhicare.data.repository

import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.remote.api.RecommendationApi
import com.buildsol.sakhicare.domain.model.Recommendation
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.TextError
import com.buildsol.sakhicare.domain.repository.RecommendationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import javax.inject.Inject

// Stub data. Replace with Room/Retrofit later; the domain layer won't change.
class RecommendationRepositoryImpl @Inject constructor(
    private val recommendationApi: RecommendationApi
): RecommendationRepository {

    override suspend fun getTodayRecommendations(): Result<List<Recommendation>> {
        val response = recommendationApi.getRecommendations()

        response.result.error?.let { error ->
            return Result.failure(
                TextError.UNKNOWN
            )
        }

        val data = response.result.data?.items
        return if(data == null){
            Result.failure(TextError.INVALID_RESPONSE)
        }else {
            Result.success(data.map{ it.toDomain() })
        }


    }

}
