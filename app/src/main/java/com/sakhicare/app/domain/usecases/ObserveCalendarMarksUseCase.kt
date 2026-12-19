package com.sakhicare.app.domain.usecases

import com.sakhicare.app.core.domain.fertileWindow
import com.sakhicare.app.domain.model.DayLog
import com.sakhicare.app.domain.model.DayType
import com.sakhicare.app.domain.model.DerivedCycleData
import com.sakhicare.app.domain.repository.UserPreferencesRepository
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

    /** Compute marks from data already loaded by a caller sharing a wider log range. */
    fun from(data: DerivedCycleData, logs: List<DayLog>, fertileOn: Boolean, today: LocalDate): Map<LocalDate, CalendarMark> =
        compute(data, logs, fertileOn, today)

    fun observeFertileEnabled(): Flow<Boolean> = fertilePrefs.observeEnabled()

    /** The expected start moves one day for every logged no-period answer on/after its estimate. */
    fun estimatedPeriodStart(
        data: DerivedCycleData,
        logs: List<DayLog>,
        today: LocalDate
    ): LocalDate? {
        val cycle = data.currentCycle ?: return null

        val baseStart = millisToLocalDate(cycle.startDateMillis)
            .plusDays(cycle.cycleLengthDays.toLong())

        val logsByDate = logs.associateBy {
            millisToLocalDate(it.startDateMillis)
        }

        var expectedStart = baseStart

        while (!expectedStart.isAfter(today)) {
            when (logsByDate[expectedStart]?.type) {
                DayType.NOT_PERIOD -> {
                    expectedStart = expectedStart.plusDays(1)
                }

                DayType.PERIOD -> {
                    break
                }

                else -> {
                    break
                }
            }
        }

        return expectedStart
    }

    private fun compute(
        data: DerivedCycleData,
        logs: List<DayLog>,
        fertileOn: Boolean,
        today: LocalDate,
    ): Map<LocalDate, CalendarMark> {
        val marks = HashMap<LocalDate, CalendarMark>()
        val logged = logs.associateBy { millisToLocalDate(it.startDateMillis) }

        // Days logged as PERIOD or SPOTTING. NOT_PERIOD is deliberately excluded: it suppresses
        // period predictions (it caps a period run) but must still show the fertile window, because
        // "no period today" and "fertile" are not mutually exclusive.
        val periodLogged = logged.filterValues { it.type != DayType.NOT_PERIOD }.keys

        // 1. Logged facts always win. NOT_PERIOD gets no mark, and (below) blocks period predictions.
        for ((startDateMillis, type) in logs) {
            when (type) {
                DayType.PERIOD -> marks[millisToLocalDate(startDateMillis)] = CalendarMark.PERIOD
                DayType.SPOTTING -> marks[millisToLocalDate(startDateMillis)] = CalendarMark.SPOTTING
                DayType.NOT_PERIOD -> Unit
            }
        }

        // 2. Predictions never touch a day the user has logged. "blocked" is the set of days to
        // suppress: period predictions block any logged day, but the fertile window only blocks
        // days logged as an actual period/spotting (so NOT_PERIOD days keep their fertile mark).
        fun predict(date: LocalDate, mark: CalendarMark, blocked: Set<LocalDate> = logged.keys) {
            if (date !in blocked) marks.putIfAbsent(date, mark)
        }

        fun predictRange(startMillis: Long, endMillis: Long, mark: CalendarMark, blocked: Set<LocalDate> = logged.keys) {
            val start = millisToLocalDate(startMillis)
            val end = millisToLocalDate(endMillis)
            for (i in 0..ChronoUnit.DAYS.between(start, end)) {
                predict(start.plusDays(i), mark, blocked)
            }
        }

        val cycle = data.currentCycle ?: return marks

        // Unlogged days inside the current period (already capped by NOT_PERIOD logs).
        data.estimatedPeriodDays.forEach { predict(millisToLocalDate(it), CalendarMark.PREDICTED_PERIOD) }

        // Move the predicted period one day for every "no period" answer on its estimated days.
        val nextStart = estimatedPeriodStart(data, logs, today) ?: return marks
        val projectNext = !nextStart.isBefore(today)
        if (projectNext) {
            predictRange(
                nextStart.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                nextStart.plusDays(cycle.periodLengthDays - 1L)
                    .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli(),
                CalendarMark.PREDICTED_PERIOD,
            )
        }

        if (fertileOn) {
            // Fertile predictions belong to a cycle with an actual PERIOD start. Do not
            // prepaint the fertile window of the next, still-estimated cycle.
//            it does not shift now because according to some studies delayed period does not mean delayed
//            fertile days but some times ovulation itself becomes the reason for the delay so in that case
//            we does not proper info about the reason so we are not shifting the fetile window
            cycle.fertileWindow()?.let { predictRange(it.startMillis, it.endMillis, CalendarMark.FERTILE, periodLogged) }
        }

        return marks
    }

    private fun millisToLocalDate(millis: Long) = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

    private companion object {
        // Standalone callers need enough recent logs for the week strip.
        const val LOGS_LOOKBACK_DAYS = 62L
    }
}
