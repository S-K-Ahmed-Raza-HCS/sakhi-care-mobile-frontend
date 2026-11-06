package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.data.mapper.millisToWireDate
import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.mapper.toUpsertRequest
import com.buildsol.sakhicare.data.mapper.toWireDate
import com.buildsol.sakhicare.data.mapper.wireDateToMillis
import com.buildsol.sakhicare.data.remote.api.PeriodLogApiService
import com.buildsol.sakhicare.data.remote.dto.ApiErrorDto
import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Server-backed implementation of [DayLogRepository]. The StateFlow is only an in-memory UI cache;
 * Room is not used. Every write is sent to the server first, and the cache changes only after the
 * request succeeds.
 *
 * The backend keys a log by its `YYYY-MM-DD` calendar date, so timestamps are converted at that
 * boundary (see [com.buildsol.sakhicare.data.mapper.PeriodLogMapper]) and the cache stays keyed by
 * epoch milliseconds like the rest of the app.
 */
@Singleton
class RemoteDayLogRepository @Inject constructor(
    private val api: PeriodLogApiService,
    private val clock: Clock,
) : DayLogRepository {
    private val cache = MutableStateFlow<Map<Long, DayLog>>(emptyMap())

    override fun observeDays(from: LocalDate): Flow<List<DayLog>> = flow {
        val response = api.getDayLogs(startDate = from.toWireDate(), endDate = today().toWireDate())
        response.result.error?.let { error(it.asMessage("load period logs")) }
        val logs = response.result.data?.logs.orEmpty().mapNotNull { it.toDomain() }
        cache.update { old ->
            old.filterKeys { localDateOf(it) >= from } + logs.associateBy { it.startDateMillis }
        }
        emitAll(
            cache.map { all ->
                all.values.filter { localDateOf(it.startDateMillis) >= from }.sortedBy { it.startDateMillis }
            }
        )
    }

    override suspend fun upsert(log: DayLog) {
        val response = api.upsertDayLog(millisToWireDate(log.startDateMillis), log.toUpsertRequest())
        response.result.error?.let { error(it.asMessage("upsert period log")) }
        val saved = response.result.data?.toDomain() ?: error("No period log returned by the server")
        cache.update { it + (saved.startDateMillis to saved) }
    }

    override suspend fun delete(date: LocalDate) {
        val response = api.deleteDayLog(date.toWireDate())

        response.result.error?.let {
            error(it.message ?: it.code ?: "Failed to delete period log")
        }

        if (response.result.data == null) {
            error("No delete confirmation returned by server")
        }

        cache.update {
            it - date.atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }
    }
    private fun today(): LocalDate = LocalDate.now(clock)

    private fun localDateOf(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

    private fun ApiErrorDto.asMessage(action: String) =
        "Failed to $action: ${message ?: code ?: "unknown error"}"
}
