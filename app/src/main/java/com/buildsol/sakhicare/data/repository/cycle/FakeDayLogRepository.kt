package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.model.DayType
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Clock
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

/** In-memory fake server repository for development and tests. No data survives process death. */
@Singleton
class FakeDayLogRepository @Inject constructor(
    clock: Clock,
) : DayLogRepository {

    private val logs = MutableStateFlow(seed(LocalDate.now(clock)).associateBy { it.startDateMillis })

    override fun observeDays(from: LocalDate): Flow<List<DayLog>> =
        logs.map { all -> all.values.filter { millisToLocalDate(it.startDateMillis) >= from }.sortedBy { it.startDateMillis } }

    override suspend fun upsert(log: DayLog) {
        logs.update { it + (log.startDateMillis to log) }
    }

    override suspend fun delete(date: LocalDate) {
        logs.update { it - localDateToMillis(date) }
    }

    /** 3 completed cycles (27, 29, 28 days) + a current one that started 8 days ago. */
    private fun seed(today: LocalDate): List<DayLog> {
        val startMillis = localDateToMillis(today.minusDays(8))
        val starts = mutableListOf(startMillis)
        listOf(28L, 29L, 27L).forEach { starts += starts.last() - it * 86_400_000L }

        val periodDays = starts.flatMap { start ->
            (0L until 5L).map { DayLog(start + it * 86_400_000L, DayType.PERIOD) }
        }
        val spotting = DayLog(starts[1] + 13 * 86_400_000L, DayType.SPOTTING)
        return periodDays + spotting
    }

    private fun localDateToMillis(ld: LocalDate) = ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    private fun millisToLocalDate(millis: Long) = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
}
