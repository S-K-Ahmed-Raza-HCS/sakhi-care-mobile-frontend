package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.RememberMeProfile

interface ProfileStorage {
    suspend fun getProfile(): RememberMeProfile?
    suspend fun saveProfile(profile: RememberMeProfile)
    suspend fun clearProfile()
}