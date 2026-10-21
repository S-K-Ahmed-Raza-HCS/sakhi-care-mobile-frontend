package com.buildsol.sakhicare.domain.repository

import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val isOnboardingComplete: Flow<Boolean>
    suspend fun setOnboardingComplete(value:Boolean)
    fun observeEnabled(): Flow<Boolean>
    suspend fun setEnabled(enabled: Boolean)
}