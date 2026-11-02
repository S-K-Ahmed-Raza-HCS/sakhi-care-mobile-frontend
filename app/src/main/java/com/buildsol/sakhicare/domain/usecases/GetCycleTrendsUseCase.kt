package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.CycleTrends
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import kotlin.math.roundToInt

class GetCycleTrendsUseCase @Inject constructor(
    private val cycleData: ObserveCycleDataUseCase,
) {
    operator fun invoke(): Flow<CycleTrends> =
        cycleData().map { data ->
            val recent = data.completedCycles
                .sortedBy { it.startDateMillis }
                .takeLast(REQUIRED_CYCLES)

            if (recent.size < REQUIRED_CYCLES) {
                CycleTrends.Locked(logged = recent.size, required = REQUIRED_CYCLES)
            } else {
                CycleTrends.Unlocked(
                    cycles = recent,
                    averageLengthDays = recent.map { it.lengthDays }.average().roundToInt(),
                    freeDays = null, // TODO: not derivable until "free days" is defined
                )
            }
        }

    companion object {
        const val REQUIRED_CYCLES = 3
    }
}
