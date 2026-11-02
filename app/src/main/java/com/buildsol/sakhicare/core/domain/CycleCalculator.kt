package com.buildsol.sakhicare.core.domain

import com.buildsol.sakhicare.domain.model.CurrentCycle
import com.buildsol.sakhicare.domain.model.Cycle
import com.buildsol.sakhicare.domain.model.CycleSettings
import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.model.DayType
import com.buildsol.sakhicare.domain.model.DerivedCycleData
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.math.roundToInt

enum class PeriodLogDecision {

    ACCEPT,
    ASK_USER,
    SPOTTING,
}

class CycleCalculator @Inject constructor() {

    fun derive(days: List<DayLog>, settings: CycleSettings): DerivedCycleData {
        val byDate = days.associateBy { toLocalDate(it.startDateMillis) }
        val runs = buildRuns(byDate, settings.averagePeriodLengthDays)
        if (runs.isEmpty()) return DerivedCycleData.EMPTY

        val starts = runs.map { toEpochMilli(it.start) }

        // History: every plausible cycle, so a confirmed short or long cycle is shown honestly.
        val recordedCycles = starts
            .zipWithNext { a, b -> Cycle(a, b) }
            .filter { it.lengthDays in RECORDED_CYCLE_DAYS }

        // Learning: only typical cycles feed the average.
        val learnableCycles = recordedCycles.filter { it.lengthDays in LEARNABLE_CYCLE_DAYS }

        val cycleLength = learnableCycles
            .takeIf { it.size >= MIN_CYCLES_TO_LEARN }
            ?.takeLast(LEARNING_WINDOW)
            ?.map { it.lengthDays }
            ?.let(::median)
            ?: settings.averageCycleLengthDays

        val latest = runs.last()
        val periodEnd = currentPeriodEnd(latest, byDate, settings.averagePeriodLengthDays)
        val periodLength = ChronoUnit.DAYS.between(latest.start, periodEnd).toInt() + 1

        val estimated = datesBetween(latest.start, periodEnd)
            .filter { byDate[it] == null }
            .map { toEpochMilli(it) }
            .toSet()

        return DerivedCycleData(
            periodStarts = starts,
            completedCycles = recordedCycles,
            currentCycle = CurrentCycle(
                startDateMillis = toEpochMilli(latest.start),
                cycleLengthDays = cycleLength,
                periodLengthDays = periodLength,
            ),
            estimatedPeriodDays = estimated,
        )
    }

    fun checkPeriodLog(
        days: List<DayLog>,
        settings: CycleSettings,
        dateMillis: Long,
    ): PeriodLogDecision {
        val date = toLocalDate(dateMillis)
        val byDate = days.associateBy { toLocalDate(it.startDateMillis) } + (date to DayLog(dateMillis, DayType.PERIOD))
        val starts = buildRuns(byDate, settings.averagePeriodLengthDays).map { it.start }

        val i = starts.indexOf(date)
        if (i == -1) return PeriodLogDecision.ACCEPT // extends an existing run

        val gaps = listOfNotNull(
            starts.getOrNull(i - 1)?.let { ChronoUnit.DAYS.between(it, date) },
            starts.getOrNull(i + 1)?.let { ChronoUnit.DAYS.between(date, it) },
        )
        val nearest = gaps.minOrNull() ?: return PeriodLogDecision.ACCEPT // first ever start

        return when {
            nearest < MIN_RECORDED_CYCLE_DAYS -> PeriodLogDecision.SPOTTING
            nearest < MIN_LEARNABLE_CYCLE_DAYS -> PeriodLogDecision.ASK_USER
            else -> PeriodLogDecision.ACCEPT
        }
    }

    private data class PeriodRun(val start: LocalDate, val loggedEnd: LocalDate)

    // SPOTTING is ignored here on purpose: only PERIOD days form runs.
    private fun buildRuns(byDate: Map<LocalDate, DayLog>, periodLength: Int): List<PeriodRun> {
        val periodDays = byDate.values
            .filter { it.type == DayType.PERIOD }
            .map { toLocalDate(it.startDateMillis) }
            .sorted()

        return periodDays.fold(emptyList()) { runs, date ->
            val current = runs.lastOrNull()
            if (current != null && continues(current, date, byDate, periodLength)) {
                runs.dropLast(1) + current.copy(loggedEnd = date)
            } else {
                runs + PeriodRun(date, date)
            }
        }
    }

    private fun continues(
        run: PeriodRun,
        date: LocalDate,
        byDate: Map<LocalDate, DayLog>,
        periodLength: Int,
    ): Boolean {
        val brokenByNo = datesBetween(run.loggedEnd.plusDays(1), date.minusDays(1))
            .any { byDate[it]?.type == DayType.NOT_PERIOD }
        if (brokenByNo) return false

        val insideEstimate = !date.isAfter(run.start.plusDays(periodLength - 1L))
        val missedDays = ChronoUnit.DAYS.between(run.loggedEnd, date) - 1
        return insideEstimate || missedDays <= MAX_MISSED_DAYS_IN_PERIOD
    }

    private fun currentPeriodEnd(
        run: PeriodRun,
        byDate: Map<LocalDate, DayLog>,
        periodLength: Int,
    ): LocalDate {
        val estimatedEnd = run.start.plusDays(periodLength - 1L)
        val firstNo = datesBetween(run.loggedEnd.plusDays(1), estimatedEnd)
            .firstOrNull { byDate[it]?.type == DayType.NOT_PERIOD }
        val cap = firstNo?.minusDays(1) ?: estimatedEnd
        return maxOf(run.loggedEnd, cap) // logged days always win
    }

    private fun datesBetween(from: LocalDate, toInclusive: LocalDate): Sequence<LocalDate> =
        generateSequence(from) { it.plusDays(1) }.takeWhile { !it.isAfter(toInclusive) }

    private fun median(values: List<Int>): Int? {
        if (values.isEmpty()) return null
        val sorted = values.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) sorted[mid]
        else ((sorted[mid - 1] + sorted[mid]) / 2.0).roundToInt()
    }

    private fun toLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()

    private fun toEpochMilli(ld: LocalDate): Long =
        ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

    companion object {
        /** Shown in history. Anything outside is treated as a data error. */
        val RECORDED_CYCLE_DAYS = 15..60

        /** Feeds the learned average. Keep your trends average on this range too. */
        val LEARNABLE_CYCLE_DAYS = 21..45

        val MIN_RECORDED_CYCLE_DAYS = RECORDED_CYCLE_DAYS.first
        val MIN_LEARNABLE_CYCLE_DAYS = LEARNABLE_CYCLE_DAYS.first

        const val MIN_CYCLES_TO_LEARN = 3
        const val LEARNING_WINDOW = 6

        /** A gap of up to this many unlogged days still merges into one period. */
        const val MAX_MISSED_DAYS_IN_PERIOD = 2L
    }
}
