package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.CurrentCycle
import kotlinx.coroutines.flow.Flow

interface CurrentCycleRepository {
    /** Emits null when the user has never logged a period. */
    fun observeCurrentCycle(): Flow<CurrentCycle?>
}