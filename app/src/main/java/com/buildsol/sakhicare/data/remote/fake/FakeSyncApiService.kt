package com.buildsol.sakhicare.data.remote.fake

import com.buildsol.sakhicare.data.remote.api.SyncApiService
import com.buildsol.sakhicare.data.remote.dto.CycleDto
import com.buildsol.sakhicare.data.remote.dto.DischargeLogDto
import com.buildsol.sakhicare.data.remote.dto.FlowLogDto
import com.buildsol.sakhicare.data.remote.dto.MoodLogDto
import com.buildsol.sakhicare.data.remote.dto.PainLogDto
import com.buildsol.sakhicare.data.remote.dto.SyncResponseDto
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

/**
 * Stateful fake — pushes actually mutate MockDataProvider's in-memory lists,
 * so a push-then-pull round trip behaves like a real server would.
 * Set [simulateFailureIds] to make specific IDs fail, for testing SyncWorker retry logic.
 */
class FakeSyncApiService(
    private val simulateFailureIds: Set<String> = emptySet()
) : SyncApiService {

    // ---- Cycles ----
    override suspend fun pushCycles(token: String, items: List<CycleDto>): SyncResponseDto {
        delay(500.milliseconds)
        return upsert(items, MockDataProvider.cycles) { it.id }
    }

    override suspend fun pullCycles(token: String, since: Long): List<CycleDto> {
        delay(300.milliseconds)
        return MockDataProvider.cycles.filter { it.updatedAt > since }
    }

    // ---- Mood logs ----
    override suspend fun pushMoodLogs(token: String, items: List<MoodLogDto>): SyncResponseDto {
        delay(500.milliseconds)
        return upsert(items, MockDataProvider.moodLogs) { it.id }
    }

    override suspend fun pullMoodLogs(token: String, since: Long): List<MoodLogDto> {
        delay(300.milliseconds)
        return MockDataProvider.moodLogs.filter { it.updatedAt > since }
    }

    // ---- Flow logs ----
    override suspend fun pushFlowLogs(token: String, items: List<FlowLogDto>): SyncResponseDto {
        delay(500.milliseconds)
        return upsert(items, MockDataProvider.flowLogs) { it.id }
    }

    override suspend fun pullFlowLogs(token: String, since: Long): List<FlowLogDto> {
        delay(300.milliseconds)
        return MockDataProvider.flowLogs.filter { it.updatedAt > since }
    }

    // ---- Discharge logs ----
    override suspend fun pushDischargeLogs(token: String, items: List<DischargeLogDto>): SyncResponseDto {
        delay(500.milliseconds)
        return upsert(items, MockDataProvider.dischargeLogs) { it.id }
    }

    override suspend fun pullDischargeLogs(token: String, since: Long): List<DischargeLogDto> {
        delay(300.milliseconds)
        return MockDataProvider.dischargeLogs.filter { it.updatedAt > since }
    }

    // ---- Pain logs ----
    override suspend fun pushPainLogs(token: String, items: List<PainLogDto>): SyncResponseDto {
        delay(500.milliseconds)
        return upsert(items, MockDataProvider.painLogs) { it.id }
    }

    override suspend fun pullPainLogs(token: String, since: Long): List<PainLogDto> {
        delay(300.milliseconds)
        return MockDataProvider.painLogs.filter { it.updatedAt > since }
    }

    /** Shared upsert logic: replace-if-exists, drop if marked for deletion, honor simulated failures. */
    private fun <T> upsert(
        incoming: List<T>,
        store: MutableList<T>,
        idOf: (T) -> String
    ): SyncResponseDto {
        val synced = mutableListOf<String>()
        val failed = mutableListOf<String>()

        incoming.forEach { item ->
            val id = idOf(item)
            if (id in simulateFailureIds) {
                failed.add(id)
                return@forEach
            }
            val isDeleted = when (item) {
                is CycleDto -> item.isMarkedForDeletion
                is MoodLogDto -> item.isMarkedForDeletion
                is FlowLogDto -> item.isMarkedForDeletion
                is DischargeLogDto -> item.isMarkedForDeletion
                is PainLogDto -> item.isMarkedForDeletion
                else -> false
            }
            store.removeAll { idOf(it) == id }
            if (!isDeleted) store.add(item)
            synced.add(id)
        }
        return SyncResponseDto(success = failed.isEmpty(), syncedIds = synced, failedIds = failed)
    }
}
