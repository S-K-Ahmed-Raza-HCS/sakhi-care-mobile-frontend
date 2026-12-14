package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.CurrentCycle
import com.sakhicare.app.domain.model.CycleHistory
import kotlinx.coroutines.flow.Flow

interface CycleRepository {
    fun observeHistory(): Flow<CycleHistory>
    fun observeCurrentCycle(): Flow<CurrentCycle?>
}