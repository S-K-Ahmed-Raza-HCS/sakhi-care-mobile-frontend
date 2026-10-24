package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.domain.model.CycleSettings
import com.buildsol.sakhicare.domain.repository.CycleSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FakeCycleSettingsRepository @Inject constructor() : CycleSettingsRepository {
    private val settings = MutableStateFlow(CycleSettings())

    override fun observeSettings(): Flow<CycleSettings> = settings

    override suspend fun update(settings: CycleSettings) {
        this.settings.value = settings
    }
}
