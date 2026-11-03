package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.remote.api.CycleSettingsApiService
import com.buildsol.sakhicare.data.remote.dto.ApiErrorDto
import com.buildsol.sakhicare.data.remote.dto.cyclesettings.CycleSettingsPatchRequest
import com.buildsol.sakhicare.domain.model.CycleSettings
import com.buildsol.sakhicare.domain.repository.CycleSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Server-backed cycle settings. The first [observeSettings] collector loads from the backend (which
 * answers with the clinical 28/5 defaults for a first-time user); later collectors replay the cache.
 * Writes go to the server first and only then update the cache.
 */
@Singleton
class RemoteCycleSettingsRepository @Inject constructor(
    private val api: CycleSettingsApiService,
) : CycleSettingsRepository {
    private val cache = MutableStateFlow<CycleSettings?>(null)

    override fun observeSettings(): Flow<CycleSettings> = flow {
        if (cache.value == null) {
            val response = api.getSettings()
            response.result.error?.let { error(it.asMessage("load cycle settings")) }
            val loaded = response.result.data?.toDomain() ?: error("No cycle settings returned by the server")
            cache.update { loaded }
        }
        emitAll(cache.mapNotNull { it })
    }

    override suspend fun update(settings: CycleSettings) {
        val response = api.updateSettings(
            CycleSettingsPatchRequest(
                averageCycleLengthDays = settings.averageCycleLengthDays,
                averagePeriodLengthDays = settings.averagePeriodLengthDays,
            )
        )
        response.result.error?.let { error(it.asMessage("update cycle settings")) }
        cache.update { response.result.data?.toDomain() ?: settings }
    }

    private fun ApiErrorDto.asMessage(action: String) = "Failed to $action: ${message ?: code ?: "unknown error"}"
}
