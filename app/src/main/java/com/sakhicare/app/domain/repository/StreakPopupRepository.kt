package com.sakhicare.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface StreakPopupRepository {
    val seen: Flow<Boolean>
    suspend fun setSeen(value: Boolean)
}