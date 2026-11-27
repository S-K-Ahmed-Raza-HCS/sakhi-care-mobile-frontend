package com.buildsol.sakhicare.data.repository

import com.buildsol.sakhicare.data.local.cache.InMemoryRuntimeCache
import com.buildsol.sakhicare.data.local.cache.CacheManager
import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.mapper.toDto
import com.buildsol.sakhicare.data.remote.api.ProfileApiService
import com.buildsol.sakhicare.data.remote.dto.profile.AccountDeletionDataDto
import com.buildsol.sakhicare.domain.model.AccountDeletion
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.TextError
import com.buildsol.sakhicare.domain.model.UpdateProfileParams
import com.buildsol.sakhicare.domain.model.UserProfile
import com.buildsol.sakhicare.domain.repository.ProfileRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException
import timber.log.Timber

@Singleton
class ProfileApiRepository @Inject constructor(
    private val profileApi: ProfileApiService,
    private val cacheManager: CacheManager,
) : ProfileRepository {

    private companion object {
        const val TAG = "ProfileCache"
        const val CACHE_TTL_MILLIS = 5 * 60 * 1_000L
    }

    private class ProfileLoadException(val reason: TextError) : Exception()

    private val cache = InMemoryRuntimeCache<UserProfile>(TAG)

    override suspend fun getProfile(): Result<UserProfile> {
        return try {
            val profile = cache.getOrLoad(CACHE_TTL_MILLIS) {
                val response = profileApi.getProfile()
                response.result.error?.let { throw ProfileLoadException(TextError.UNKNOWN) }
                response.result.data?.toDomain()
                    ?: throw ProfileLoadException(TextError.INVALID_RESPONSE)
            }
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: ProfileLoadException) {
            Result.failure(e.reason)
        } catch (e: IOException) {
            Timber.tag(TAG).w(e, "PROFILE_LOAD_NETWORK_ERROR")
            Result.failure(TextError.NETWORK_ERROR)
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "PROFILE_LOAD_FAILED")
            Result.failure(TextError.UNKNOWN)
        }
    }

    override suspend fun updateProfile(
        params: UpdateProfileParams,
    ): Result<UserProfile> {
        return try {
            val response = profileApi.updateProfile(params.toDto())
            response.result.error?.let {
                return Result.failure(TextError.UNKNOWN)
            }

            val updated = response.result.data?.toDomain()
                ?: return Result.failure(TextError.INVALID_RESPONSE)

            // Update cache only after the server confirms the mutation.
            cache.set(updated)
            Timber.tag(TAG).d("PROFILE_UPDATE_APPLIED_TO_CACHE")
            Result.success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Timber.tag(TAG).w(e, "PROFILE_UPDATE_NETWORK_ERROR")
            Result.failure(TextError.NETWORK_ERROR)
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "PROFILE_UPDATE_FAILED")
            Result.failure(TextError.UNKNOWN)
        }
    }

    /** Useful for account changes or an explicit refresh action wired in the data layer. */
    suspend fun invalidateProfileCache() = cache.invalidate()

    suspend fun clearProfileCache() = cache.clear()

    override suspend fun deleteAccount(): Result<AccountDeletion> {
        return try {
            val response = profileApi.deleteAccount()
            response.result.error?.let {
                return Result.failure(TextError.UNKNOWN)
            }
            val deleted = response.result.data?.toDomain()
                ?: return Result.failure(TextError.INVALID_RESPONSE)

            // Clear all caches and session data after successful account deletion
            cacheManager.clearAllCaches()

            Result.success(deleted)
        } catch (e: IOException) {
            Timber.tag(TAG).w(e, "DELETE_ACCOUNT_NETWORK_ERROR")
            Result.failure(TextError.NETWORK_ERROR)
        } catch (e: Exception) {
            Timber.tag(TAG).e(e, "DELETE_ACCOUNT_FAILED")
            Result.failure(TextError.UNKNOWN)
        }
    }
}
