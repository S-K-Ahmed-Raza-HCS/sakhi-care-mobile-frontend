package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.core.network.RequestCoordinator
import com.buildsol.sakhicare.data.local.cache.InMemoryRuntimeCache
import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.remote.api.CycleSettingsApiService
import com.buildsol.sakhicare.data.remote.dto.ApiErrorDto
import com.buildsol.sakhicare.data.remote.dto.cyclesettings.CycleSettingsPatchRequest
import com.buildsol.sakhicare.domain.model.CycleSettings
import com.buildsol.sakhicare.domain.repository.CycleSettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.mapNotNull
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RemoteCycleSettingsRepository @Inject constructor(
    private val api: CycleSettingsApiService,
) : CycleSettingsRepository {

    private companion object {
        const val TAG = "CycleSettingsCache"
        const val CACHE_TTL_MILLIS = 30 * 60 * 1_000L
    }

    private val cache = InMemoryRuntimeCache<CycleSettings>(TAG)

    override fun observeSettings(): Flow<CycleSettings> = flow {
        cache.getOrLoad(ttlMillis = CACHE_TTL_MILLIS) {
            val response = api.getSettings()
            response.result.error?.let { error(it.asMessage("load cycle settings")) }
            response.result.data?.toDomain()
                ?: error("No cycle settings returned by the server")
        }
        emitAll(cache.state.mapNotNull { it.value })
    }

    override suspend fun update(settings: CycleSettings) =
        RequestCoordinator.withCycleSettingsLock {
            val response = api.updateSettings(
                CycleSettingsPatchRequest(
                    averageCycleLengthDays = settings.averageCycleLengthDays,
                    averagePeriodLengthDays = settings.averagePeriodLengthDays,
                )
            )
            response.result.error?.let { error(it.asMessage("update cycle settings")) }

            // Prefer the server's canonical response; fall back to the submitted value only if
            // the endpoint intentionally omits the updated representation.
            val saved = response.result.data?.toDomain() ?: settings
            cache.set(saved)
            Timber.tag(TAG).d("SETTINGS_MUTATION_APPLIED_TO_CACHE")
        }

    suspend fun clearCache() = cache.clear()

    suspend fun invalidateCache() = cache.invalidate()


    private fun ApiErrorDto.asMessage(action: String) =
        "Failed to $action: ${message ?: code ?: "unknown error"}"
}
