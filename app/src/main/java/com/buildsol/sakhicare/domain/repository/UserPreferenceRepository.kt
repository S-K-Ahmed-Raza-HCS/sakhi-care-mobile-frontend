package com.buildsol.sakhicare.domain.repository

import kotlinx.coroutines.flow.Flow

interface UserPreferenceRepository {
    val isOnboardingComplete: Flow<Boolean>
    suspend fun setOnboardingComplete(value:Boolean)
}