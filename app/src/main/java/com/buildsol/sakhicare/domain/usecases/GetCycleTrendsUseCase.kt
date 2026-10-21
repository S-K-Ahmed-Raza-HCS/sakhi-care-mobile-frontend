package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.CycleTrends
import com.buildsol.sakhicare.domain.repository.CycleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.math.roundToInt

class GetCycleTrendsUseCase @Inject constructor(
    private val repository: CycleRepository,
) {
    operator fun invoke(): Flow<CycleTrends> =
        repository.observeHistory().map { history ->
            val recent = history.completedCycles
                .sortedBy{ it.startDate }
                .takeLast(REQUIRED_CYCLES)

            if (recent.size < REQUIRED_CYCLES) {
                CycleTrends.Locked(logged = recent.size, required = REQUIRED_CYCLES)
            } else {
                CycleTrends.Unlocked(
                    cycles = recent,
                    averageLengthDays = recent.map { it.lengthDays }.average().roundToInt(),
                    freeDays = history.freeDays,
                )
            }
        }

    companion object {
        const val REQUIRED_CYCLES = 3
    }
}