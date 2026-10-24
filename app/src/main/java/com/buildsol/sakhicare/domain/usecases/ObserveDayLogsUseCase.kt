package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import kotlinx.coroutines.flow.Flow
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Raw logs for UI that needs per-day state (week strip, quick question, streak). */
class ObserveDayLogsUseCase @Inject constructor(
    private val dayLogs: DayLogRepository,
    private val clock: Clock,
) {
    operator fun invoke(lookbackDays: Long = DEFAULT_LOOKBACK_DAYS): Flow<List<DayLog>> =
        dayLogs.observeDays(LocalDate.now(clock).minusDays(lookbackDays))

    companion object {
        const val DEFAULT_LOOKBACK_DAYS = 60L
    }
}