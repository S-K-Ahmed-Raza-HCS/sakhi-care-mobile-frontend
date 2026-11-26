package com.buildsol.sakhicare.data.repository

import com.buildsol.sakhicare.data.local.cache.InMemoryRuntimeCache
import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.remote.api.RecommendationApi
import com.buildsol.sakhicare.domain.model.Recommendation
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.TextError
import com.buildsol.sakhicare.domain.repository.RecommendationRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import timber.log.Timber

@Singleton
class RecommendationRepositoryImpl @Inject constructor(
    private val recommendationApi: RecommendationApi,
) : RecommendationRepository {

    private companion object {
        const val TAG = "RecommendationCache"
        const val CACHE_TTL_MILLIS = 30 * 60 * 1_000L
    }

    private class RecommendationLoadException(val reason: TextError) : Exception()

    // Empty lists are valid cached values; isLoaded in the cache snapshot distinguishes them
    // from a cache that has never been populated.
    private val cache = InMemoryRuntimeCache<List<Recommendation>>(TAG)

    override suspend fun getTodayRecommendations(): Result<List<Recommendation>> {
        return try {
            val recommendations = cache.getOrLoad(CACHE_TTL_MILLIS) {
                val response = recommendationApi.getRecommendations()
                response.result.error?.let {
                    throw RecommendationLoadException(TextError.UNKNOWN)
                }
                val items = response.result.data?.items
                    ?: throw RecommendationLoadException(TextError.INVALID_RESPONSE)
                items.map { it.toDomain() }
            }
            Result.success(recommendations)
        } catch (e: CancellationException) {
            throw e
        } catch (e: RecommendationLoadException) {
            Result.failure(e.reason)
        } catch (e: IOException) {
            Timber.tag(TAG).w(e, "RECOMMENDATIONS_NETWORK_ERROR")
            Result.failure(TextError.NETWORK_ERROR)
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "RECOMMENDATIONS_LOAD_FAILED")
            Result.failure(TextError.UNKNOWN)
        }
    }

    suspend fun invalidateRecommendations() = cache.invalidate()

    suspend fun clearRecommendationsCache() = cache.clear()

    suspend fun clearCache() = cache.clear()
}
