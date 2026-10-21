package com.buildsol.sakhicare.data.repository

import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.remote.api.ProfileApiService
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.TextError
import com.buildsol.sakhicare.domain.model.UserProfile
import com.buildsol.sakhicare.domain.repository.ProfileRepository
import javax.inject.Inject

class ProfileApiRepository @Inject constructor(
    private val profileApi: ProfileApiService
) : ProfileRepository {
    override suspend fun getProfile(): Result<UserProfile> {
        val response = profileApi.getProfile()

        response.result.error?.let { error ->
            return Result.failure(
                TextError.UNKNOWN
            )
        }

        val data = response.result.data
        return if(data == null){
            Result.failure(TextError.INVALID_RESPONSE)
        }else {
            Result.success(data.toDomain())
        }

    }
}