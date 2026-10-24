package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.core.domain.CycleCalculator
import com.buildsol.sakhicare.domain.model.DerivedCycleData
import com.buildsol.sakhicare.domain.repository.CycleSettingsRepository
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

/** Single place that turns stored daily logs into derived cycle data. */
class ObserveCycleDataUseCase @Inject constructor(
    private val dayLogs: DayLogRepository,
    private val settings: CycleSettingsRepository,
    private val calculator: CycleCalculator,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<DerivedCycleData> = flow {
        val from = LocalDate.now(clock).minusDays(LOOKBACK_DAYS)
        emitAll(
            combine(dayLogs.observeDays(from), settings.observeSettings()) { days, s ->
                calculator.derive(days, s)
            }
        )
    }

    companion object {
        const val LOOKBACK_DAYS = 365L
    }
}
