package com.sakhicare.app.domain.usecases

import com.sakhicare.app.core.domain.CycleCalculator
import com.sakhicare.app.domain.model.DayLog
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

/** Loads one wide day-log range for all dashboard cycle and calendar data. */
class ObserveDashboardCycleDataUseCase @Inject constructor(
    private val dayLogs: DayLogRepository,
    private val settings: CycleSettingsRepository,
    private val calculator: CycleCalculator,
    private val calendarMarks: ObserveCalendarMarksUseCase,
    private val observeToday: ObserveTodayUseCase,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<DashboardCycleData> = flow {
        val logsFrom = LocalDate.now(clock).minusMonths(ObserveCycleDataUseCase.LOOKBACK_MONTHS)
        val logs = dayLogs.observeDays(logsFrom)
        val cycleData = combine(logs, settings.observeSettings()) { days, cycleSettings ->
            calculator.derive(days, cycleSettings)
        }

        emitAll(
            combine(
                cycleData,
                logs,
                calendarMarks.observeFertileEnabled(),
                observeToday(),
            ) { cycle, days, fertileOn, today ->
                DashboardCycleData(
                    cycleData = cycle,
                    logs = days,
                    estimatedPeriodStart = calendarMarks.estimatedPeriodStart(cycle, days, today),
                    calendarMarks = calendarMarks.from(cycle, days, fertileOn, today),
                )
            }
        )
    }
}

data class DashboardCycleData(
    val cycleData: DerivedCycleData,
    val logs: List<DayLog>,
    val estimatedPeriodStart: LocalDate?,
    val calendarMarks: Map<LocalDate, CalendarMark>,
)
