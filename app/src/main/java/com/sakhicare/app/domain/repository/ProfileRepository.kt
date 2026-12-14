package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.AccountDeletion
import com.sakhicare.app.domain.model.Result
import com.sakhicare.app.domain.model.UpdateProfileParams
import com.sakhicare.app.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getProfile(): Result<UserProfile>

    suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile>

    suspend fun deleteAccount(): Result<AccountDeletion>

}