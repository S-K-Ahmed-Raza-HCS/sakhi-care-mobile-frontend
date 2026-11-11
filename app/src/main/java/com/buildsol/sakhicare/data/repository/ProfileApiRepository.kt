package com.buildsol.sakhicare.data.repository

import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.mapper.toDto
import com.buildsol.sakhicare.data.remote.api.ProfileApiService
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.TextError
import com.buildsol.sakhicare.domain.model.UpdateProfileParams
import com.buildsol.sakhicare.domain.model.UserProfile
import com.buildsol.sakhicare.domain.repository.ProfileRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class ProfileApiRepository @Inject constructor(
    private val profileApi: ProfileApiService
) : ProfileRepository {

    override suspend fun getProfile(): Result<UserProfile> {
        return try {
            val response = profileApi.getProfile()

            response.result.error?.let {
                return Result.failure(TextError.UNKNOWN)
            }

            val data = response.result.data
                ?: return Result.failure(TextError.INVALID_RESPONSE)

            Result.success(data.toDomain())

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(TextError.UNKNOWN)
        }
    }

    override suspend fun updateProfile(
        params: UpdateProfileParams
    ): Result<UserProfile> {
        return try {
            val response = profileApi.updateProfile(
                params.toDto()
            )

            response.result.error?.let {
                return Result.failure(TextError.UNKNOWN)
            }

            val data = response.result.data
                ?: return Result.failure(TextError.INVALID_RESPONSE)

            Result.success(data.toDomain())

        }catch (e: CancellationException) {
                throw e
        } catch (e: IOException) {
                Result.failure(TextError.NETWORK_ERROR)
        } catch (e: Exception) {
                Result.failure(TextError.UNKNOWN)
        }
    }
}