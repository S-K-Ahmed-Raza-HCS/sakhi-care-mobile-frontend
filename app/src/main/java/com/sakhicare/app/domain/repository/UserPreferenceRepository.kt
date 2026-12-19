package com.sakhicare.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    val isOnboardingComplete: Flow<Boolean>
    suspend fun setOnboardingComplete(value:Boolean)
    fun observeEnabled(): Flow<Boolean>
    suspend fun setEnabled(enabled: Boolean)

    suspend fun updateLastOpened(timeInMillis : Long)

    suspend fun updateStreak()

    suspend fun getCurrentStreak() : Flow<Int>
}