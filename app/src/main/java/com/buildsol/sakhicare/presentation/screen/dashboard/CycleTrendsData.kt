package com.buildsol.sakhicare.presentation.screen.dashboard

import com.buildsol.sakhicare.domain.model.Cycle
import com.buildsol.sakhicare.domain.model.CycleHistory
import com.buildsol.sakhicare.domain.repository.CycleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate
import javax.inject.Inject

/** Replace with a Room-backed implementation. Return only the Flow<CycleHistory>. */
class FakeCycleRepository @Inject constructor() : CycleRepository {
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
}

