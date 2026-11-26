package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.core.network.RequestCoordinator
import com.buildsol.sakhicare.data.mapper.millisToWireDate
import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.mapper.toUpsertRequest
import com.buildsol.sakhicare.data.mapper.toWireDate
import com.buildsol.sakhicare.data.remote.api.PeriodLogApiService
import com.buildsol.sakhicare.data.remote.dto.ApiErrorDto
import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.flow.update
import timber.log.Timber
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Runtime-only day-log cache with date-range coverage.
 *
 * A request for a wider range is not considered satisfied by a narrower cached range. Successful
 * mutations update the cached record directly. The same mutex serializes range loads and writes,
 * preventing an older in-flight GET from overwriting a newer successful mutation.
 */
@Singleton
class RemoteDayLogRepository @Inject constructor(
    private val api: PeriodLogApiService,
    private val clock: Clock,
) : DayLogRepository {

    private companion object {
        const val TAG = "DayLogCache"
        const val CACHE_TTL_MILLIS = 5 * 60 * 1_000L
        const val MAX_CACHED_RANGES = 20
    }

    private data class CachedRange(
        val from: LocalDate,
        val to: LocalDate,
        val fetchedAtMillis: Long,
    ) {
        fun covers(requestFrom: LocalDate, requestTo: LocalDate, now: Long): Boolean {
            val age = now - fetchedAtMillis
            return from <= requestFrom && to >= requestTo &&
                age >= 0L && age < CACHE_TTL_MILLIS
        }
    }

    private val cache = MutableStateFlow<Map<LocalDate, DayLog>>(emptyMap())
    private val cacheMutex = Mutex()
    private val cachedRanges = mutableListOf<CachedRange>()

    override fun observeDays(from: LocalDate): Flow<List<DayLog>> = flow {
        ensureRangeLoaded(from, today())
        emitAll(
            cache.asStateFlow().map { all ->
                all.filterKeys { it >= from }
                    .values
                    .sortedBy { it.startDateMillis }
            }
        )
    }

    private suspend fun ensureRangeLoaded(from: LocalDate, to: LocalDate) {
        if (from > to) return

        cacheMutex.withLock {
            val now = clock.millis()
            if (cachedRanges.any { it.covers(from, to, now) }) {
                Timber.tag(TAG).d("CACHE_HIT range=$from..$to")
                return
            }

            Timber.tag(TAG).d("CACHE_MISS range=$from..$to")
            val response = api.getDayLogs(
                startDate = from.toWireDate(),
                endDate = to.toWireDate(),
            )
            response.result.error?.let { error(it.asMessage("load period logs")) }

            val logs = response.result.data?.logs.orEmpty().mapNotNull { it.toDomain() }
            cache.update { old ->
                // A successful range response is authoritative for the requested interval. Remove
                // old entries in that interval first so server-side deletions cannot linger.
                old.filterKeys { it !in from..to } +
                    logs.associateBy { localDateOf(it.startDateMillis) }
            }

            cachedRanges.removeAll { it.from >= from && it.to <= to }
            cachedRanges += CachedRange(from, to, clock.millis())
            while (cachedRanges.size > MAX_CACHED_RANGES) {
                cachedRanges.removeAt(0)
            }

            Timber.tag(TAG).d("CACHE_REFRESH_SUCCESS range=$from..$to records=${logs.size}")
        }
    }

    override suspend fun upsert(log: DayLog) = RequestCoordinator.withDayLogLock {
        cacheMutex.withLock {
            val date = localDateOf(log.startDateMillis)
            Timber.tag(TAG).d("UPSERT_START date=$date")

            val response = api.upsertDayLog(
                millisToWireDate(log.startDateMillis),
                log.toUpsertRequest(),
            )
            response.result.error?.let { error(it.asMessage("upsert period log")) }

            val saved = response.result.data?.toDomain()
                ?: error("No period log returned by the server")

            cache.update { it + (localDateOf(saved.startDateMillis) to saved) }
            // The updated record is authoritative. Keep range coverage fresh because this mutation
            // only changes this one date and the API response supplied its canonical value.
            Timber.tag(TAG).d("UPSERT_SUCCESS date=${localDateOf(saved.startDateMillis)}")
        }
    }

    override suspend fun delete(date: LocalDate) = RequestCoordinator.withDayLogLock {
        cacheMutex.withLock {
            Timber.tag(TAG).d("DELETE_START date=$date")
            val response = api.deleteDayLog(date.toWireDate())

            response.result.error?.let {
                error(it.message ?: it.code ?: "Failed to delete period log")
            }
            if (response.result.data == null) {
                error("No delete confirmation returned by server")
            }

            cache.update { it - date }
            Timber.tag(TAG).d("DELETE_SUCCESS date=$date")
        }
    }

    /**
     * Call after a known external change if the affected record is not available locally.
     * The next observer will reload its requested range from the backend.
     */
    suspend fun invalidateFrom(date: LocalDate) {
        cacheMutex.withLock {
            cachedRanges.removeAll { it.to >= date }
            Timber.tag(TAG).d("CACHE_INVALIDATED from=$date")
        }
    }

    suspend fun invalidateAll() {
        cacheMutex.withLock {
            cachedRanges.clear()
            Timber.tag(TAG).d("CACHE_INVALIDATED all_ranges")
        }
    }

    suspend fun clearCache() {
        cacheMutex.withLock {
            cache.value = emptyMap()
            cachedRanges.clear()
            Timber.tag(TAG).d("CACHE_CLEARED")
        }
    }

    private fun today(): LocalDate = LocalDate.now(clock)

    private fun localDateOf(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

    private fun ApiErrorDto.asMessage(action: String) =
        "Failed to $action: ${message ?: code ?: "unknown error"}"
}
