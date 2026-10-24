package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.CycleSettings
import kotlinx.coroutines.flow.Flow

interface CycleSettingsRepository {
    fun observeSettings(): Flow<CycleSettings>
    suspend fun update(settings: CycleSettings)
}
