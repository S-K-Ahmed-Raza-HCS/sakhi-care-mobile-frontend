package com.buildsol.sakhicare.data.local.cache

import com.buildsol.sakhicare.data.local.datastore.DataStoreHelper
import com.buildsol.sakhicare.data.local.datastore.SessionDataSource
import com.buildsol.sakhicare.data.repository.ProfileApiRepository
import com.buildsol.sakhicare.data.repository.cycle.RemoteCycleSettingsRepository
import com.buildsol.sakhicare.data.repository.RecommendationRepositoryImpl
import com.buildsol.sakhicare.data.repository.cycle.RemoteDayLogRepository
import javax.inject.Inject
import javax.inject.Provider
import javax.inject.Singleton
import timber.log.Timber


@Singleton
class CacheManager @Inject constructor(
    private val profileApiRepositoryProvider: Provider<ProfileApiRepository>,
    private val remoteCycleSettingsRepository: RemoteCycleSettingsRepository,
    private val recommendationRepositoryImpl: RecommendationRepositoryImpl,
    private val remoteDayLogRepository: RemoteDayLogRepository,
    private val dataStoreHelper: DataStoreHelper,
    private val sessionDataSource: SessionDataSource
) {

    companion object {
        private const val TAG = "CacheManager"
    }

    /**
     * Clears all user data including:
     * - In-memory runtime caches
     * - Session from DataStore
     * - User-specific DataStore flags (onboarding, notifications, etc.)
     */
    suspend fun clearAllCaches(
        logout:Boolean = false
    ) {
        Timber.tag(TAG).i("clearAllCaches: starting cache clear")

        // Clear in-memory runtime caches
        clearProfileCache()
        clearSettingsCache()
        clearRecommendationsCache()
        clearDayLogCache()

        // Clear session from DataStore (access tokens, etc.)
        sessionDataSource.clearSession()

        // Clear user-specific DataStore flags (delete only when the account is deleted)
        if(!logout) {
            dataStoreHelper.clearUserData()
        }
        Timber.tag(TAG).i("clearAllCaches: cache clear complete")
    }

    private suspend fun clearProfileCache() {
        try {
            profileApiRepositoryProvider.get().clearProfileCache()
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "Failed to clear profile cache")
        }
    }

    private suspend fun clearSettingsCache() {
        remoteCycleSettingsRepository.clearCache()
    }

    private suspend fun clearRecommendationsCache() {
        recommendationRepositoryImpl.clearCache()
    }

    private suspend fun clearDayLogCache() {
        remoteDayLogRepository.clearCache()
    }
}