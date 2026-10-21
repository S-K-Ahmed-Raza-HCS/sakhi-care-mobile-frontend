package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.UserProfile

interface ProfileRepository {
    suspend fun getProfile(): Result<UserProfile>
}