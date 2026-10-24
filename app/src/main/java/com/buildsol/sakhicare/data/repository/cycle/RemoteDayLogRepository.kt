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
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Server-backed implementation. The StateFlow is only an in-memory UI cache; Room is not used.
 * Every write is sent to the server first, and the cache changes only after the request succeeds.
 */
@Singleton
class RemoteDayLogRepository @Inject constructor(
    private val api: CycleDayLogApi,
) : DayLogRepository {
    private val cache = MutableStateFlow<Map<LocalDate, DayLog>>(emptyMap())

    override fun observeDays(from: LocalDate): Flow<List<DayLog>> = flow {
        val response = api.getDayLogs(from.toString()).map(DayLogDto::toDomain)
        cache.update { old ->
            old.filterKeys { it.isBefore(from) } + response.associateBy { it.date }
        }
        emitAll(cache.map { all -> all.values.filter { !it.date.isBefore(from) }.sortedBy { it.date } })
    }

    override suspend fun upsert(log: DayLog) {
        val saved = api.upsertDayLog(DayLogDto.fromDomain(log)).toDomain()
        cache.update { it + (saved.date to saved) }
    }

    override suspend fun delete(date: LocalDate) {
        api.deleteDayLog(date.toString())
        cache.update { it - date }
    }
}
