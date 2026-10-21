package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.CycleHistory
import kotlinx.coroutines.flow.Flow

interface CycleRepository {
    fun observeHistory(): Flow<CycleHistory>
}