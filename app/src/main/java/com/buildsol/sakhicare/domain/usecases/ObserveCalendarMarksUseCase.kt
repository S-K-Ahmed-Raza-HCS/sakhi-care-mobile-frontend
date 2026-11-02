package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.core.domain.fertileWindow
import com.buildsol.sakhicare.domain.model.CurrentCycle
import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.model.DayType
import com.buildsol.sakhicare.domain.model.DerivedCycleData
import com.buildsol.sakhicare.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject

/** What the calendar shows for a date. One mark per day, already resolved by priority. */
enum class CalendarMark {
    /** Logged by the user. */
    PERIOD,
    SPOTTING,

    /** Estimated: unlogged days inside the current period, or the projected next period. */
    PREDICTED_PERIOD,
    FERTILE,
}

class ObserveCalendarMarksUseCase @Inject constructor(
    private val cycleData: ObserveCycleDataUseCase,
    private val dayLogs: ObserveDayLogsUseCase,
    private val fertilePrefs: UserPreferencesRepository,
    private val observeToday: ObserveTodayUseCase,
) {
    operator fun invoke(): Flow<Map<LocalDate, CalendarMark>> =
        combine(
            cycleData(),
            dayLogs(LOGS_LOOKBACK_DAYS),
            fertilePrefs.observeEnabled(),
            observeToday(),
        ) { data, logs, fertileOn, today -> compute(data, logs, fertileOn, today) }

    private fun compute(
        data: DerivedCycleData,
        logs: List<DayLog>,
        fertileOn: Boolean,
        today: LocalDate,
    ): Map<LocalDate, CalendarMark> {
        val marks = HashMap<LocalDate, CalendarMark>()
        val logged = logs.associateBy { millisToLocalDate(it.startDateMillis) }

        // 1. Logged facts always win. NOT_PERIOD gets no mark, and (below) blocks predictions.
        for (log in logs) {
            when (log.type) {
                DayType.PERIOD -> marks[millisToLocalDate(log.startDateMillis)] = CalendarMark.PERIOD
                DayType.SPOTTING -> marks[millisToLocalDate(log.startDateMillis)] = CalendarMark.SPOTTING
                DayType.NOT_PERIOD -> Unit
            }
        }

        // 2. Predictions never touch a day the user has logged in any way.
        fun predict(date: LocalDate, mark: CalendarMark) {
            if (date !in logged) marks.putIfAbsent(date, mark)
        }

        fun predictRange(startMillis: Long, endMillis: Long, mark: CalendarMark) {
            val start = millisToLocalDate(startMillis)
            val end = millisToLocalDate(endMillis)
            for (i in 0..ChronoUnit.DAYS.between(start, end)) {
                predict(start.plusDays(i), mark)
            }
        }

        val cycle = data.currentCycle ?: return marks

        // Unlogged days inside the current period (already capped by NOT_PERIOD logs).
        data.estimatedPeriodDays.forEach { predict(millisToLocalDate(it), CalendarMark.PREDICTED_PERIOD) }

        // Next period: only if it hasn't started yet. If the user is late, the status card says
        // so; painting past days as predicted period would be wrong.
        val nextStartMillis = cycle.startDateMillis + cycle.cycleLengthDays * 86_400_000L
        val projectNext = millisToLocalDate(nextStartMillis) >= today
        if (projectNext) {
            predictRange(
                nextStartMillis,
                nextStartMillis + (cycle.periodLengthDays - 1) * 86_400_000L,
                CalendarMark.PREDICTED_PERIOD,
            )
        }

        if (fertileOn) {
            cycle.fertileWindow()?.let { predictRange(it.startMillis, it.endMillis, CalendarMark.FERTILE) }
            if (projectNext) {
                CurrentCycle(
                    startDateMillis = nextStartMillis,
                    cycleLengthDays = cycle.cycleLengthDays,
                    periodLengthDays = cycle.periodLengthDays,
                ).fertileWindow()?.let { predictRange(it.startMillis, it.endMillis, CalendarMark.FERTILE) }
            }
        }

        return marks
    }

    private fun millisToLocalDate(millis: Long) = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

    private companion object {
        // WeekStrip shows from the 1st of last month, which is at most 61 days back.
        const val LOGS_LOOKBACK_DAYS = 62L
    }
}