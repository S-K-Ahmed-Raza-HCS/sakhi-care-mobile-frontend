package com.buildsol.sakhicare.data.repository

import com.buildsol.sakhicare.domain.model.CurrentCycle
import com.buildsol.sakhicare.domain.repository.CurrentCycleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/**
 * Replace with a Room-backed implementation.
 * Today this puts you on cycle day 9 of 28. Return flowOf(null) to see the empty state,
 * or minusDays(30) to see the late state.
 */
class FakeCurrentCycleRepository @Inject constructor(
    private val clock: Clock,
) : CurrentCycleRepository {
    override fun observeCurrentCycle(): Flow<CurrentCycle?> = flowOf(
        CurrentCycle(
            startDate = LocalDate.now(clock).minusDays(8),
            cycleLengthDays = 28,
            periodLengthDays = 5,
        ),
    )
}