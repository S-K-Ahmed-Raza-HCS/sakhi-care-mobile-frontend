package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.AccountDeletion
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.UpdateProfileParams
import com.buildsol.sakhicare.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getProfile(): Result<UserProfile>

    suspend fun updateProfile(params: UpdateProfileParams): Result<UserProfile>

    suspend fun deleteAccount(): Result<AccountDeletion>

}