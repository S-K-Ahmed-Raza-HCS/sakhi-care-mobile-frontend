package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.data.remote.api.CycleDayLogApi
import com.buildsol.sakhicare.data.remote.dto.DayLogDto
import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Server-backed implementation. The StateFlow is only an in-memory UI cache; Room is not used.
 * Every write is sent to the server first, and the cache changes only after the request succeeds.
 *
 * Dates cross the wire as epoch-millisecond timestamps, so [from] is converted before the request
 * and each response is read back as a timestamp.
 */
@Singleton
class RemoteDayLogRepository @Inject constructor(
    private val api: CycleDayLogApi,
) : DayLogRepository {
    private val cache = MutableStateFlow<Map<Long, DayLog>>(emptyMap())

    override fun observeDays(from: LocalDate): Flow<List<DayLog>> = flow {
        val response = api.getDayLogs(toMillis(from).toString()).map(DayLogDto::toDomain)
        cache.update { old ->
            old.filterKeys { toDate(it).isBefore(from) } + response.associateBy { it.startDateMillis }
        }
        emitAll(
            cache.map { all ->
                all.values.filter { !toDate(it.startDateMillis).isBefore(from) }.sortedBy { it.startDateMillis }
            }
        )
    }

    override suspend fun upsert(log: DayLog) {
        val saved = api.upsertDayLog(DayLogDto.fromDomain(log)).toDomain()
        cache.update { it + (saved.startDateMillis to saved) }
    }

    override suspend fun delete(date: LocalDate) {
        api.deleteDayLog(toMillis(date).toString())
        cache.update { it - toMillis(date) }
    }

    private fun toMillis(date: LocalDate) = date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    private fun toDate(millis: Long) = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
}
