package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.domain.model.CurrentCycle
import com.buildsol.sakhicare.domain.model.Cycle
import com.buildsol.sakhicare.domain.model.CycleHistory
import com.buildsol.sakhicare.domain.repository.CycleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

class FakeCycleRepository @Inject constructor(
    private val clock: Clock
) : CycleRepository {
    override fun observeHistory(): Flow<CycleHistory> = flowOf(
        CycleHistory(
            completedCycles = listOf(
                Cycle(LocalDate.of(2026, 8, 20), LocalDate.of(2026, 9, 17)),
                Cycle(LocalDate.of(2026, 9, 17), LocalDate.of(2026, 10, 14)),
                Cycle(LocalDate.of(2026, 10, 14), LocalDate.of(2026, 11, 12)),
            ),
            freeDays = 12,
        ),
    )

    override fun observeCurrentCycle(): Flow<CurrentCycle?> = flowOf(
        CurrentCycle(
            startDate = LocalDate.now(clock).minusDays(8),
            cycleLengthDays = 28,
            periodLengthDays = 5,
        ),
    )
}

