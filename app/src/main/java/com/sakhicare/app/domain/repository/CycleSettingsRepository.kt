package com.sakhicare.app.domain.repository

import com.sakhicare.app.domain.model.CycleSettings
import kotlinx.coroutines.flow.Flow

interface CycleSettingsRepository {
    fun observeSettings(): Flow<CycleSettings>
    suspend fun update(settings: CycleSettings)
}
