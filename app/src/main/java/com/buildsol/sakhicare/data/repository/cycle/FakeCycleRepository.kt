package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.domain.model.CurrentCycle
import com.buildsol.sakhicare.domain.model.Cycle
import com.buildsol.sakhicare.domain.model.CycleHistory
import com.buildsol.sakhicare.domain.repository.CycleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.Clock
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject

class FakeCycleRepository @Inject constructor(
    private val clock: Clock
) : CycleRepository {

    private fun localDateToMillis(ld: LocalDate) = ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    override fun observeHistory(): Flow<CycleHistory> = flowOf(
        CycleHistory(
            completedCycles = listOf(
                Cycle(localDateToMillis(LocalDate.of(2026, 8, 20)), localDateToMillis(LocalDate.of(2026, 9, 17))),
                Cycle(localDateToMillis(LocalDate.of(2026, 9, 17)), localDateToMillis(LocalDate.of(2026, 10, 14))),
                Cycle(localDateToMillis(LocalDate.of(2026, 10, 14)), localDateToMillis(LocalDate.of(2026, 11, 12))),
            ),
            freeDays = 12,
        ),
    )

    override fun observeCurrentCycle(): Flow<CurrentCycle?> = flowOf(
        CurrentCycle(
            startDateMillis = localDateToMillis(LocalDate.now(clock).minusDays(8)),
            cycleLengthDays = 28,
            periodLengthDays = 5,
        ),
    )
}

