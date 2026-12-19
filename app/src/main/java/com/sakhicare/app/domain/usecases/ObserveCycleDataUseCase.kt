package com.sakhicare.app.domain.usecases

import com.sakhicare.app.core.domain.CycleCalculator
import com.sakhicare.app.domain.model.DerivedCycleData
import com.sakhicare.app.domain.repository.CycleSettingsRepository
import com.sakhicare.app.domain.repository.DayLogRepository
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
        val from = LocalDate.now(clock).minusMonths(LOOKBACK_MONTHS)
        emitAll(
            combine(dayLogs.observeDays(from), settings.observeSettings()) { days, s ->
                calculator.derive(days, s)
            }
        )
    }

    companion object {
        const val LOOKBACK_MONTHS = 4L
    }
}
