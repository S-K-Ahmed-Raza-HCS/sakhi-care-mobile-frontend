package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.CurrentCycle
import com.buildsol.sakhicare.domain.model.CyclePhase
import com.buildsol.sakhicare.domain.model.CycleStatus
import com.buildsol.sakhicare.domain.model.FertileWindow
import com.buildsol.sakhicare.domain.repository.CurrentCycleRepository
import com.buildsol.sakhicare.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

class GetCycleStatusUseCase @Inject constructor(
    private val cycles: CurrentCycleRepository,
    private val fertilePrefs: UserPreferencesRepository,
    private val clock: Clock,
) {
    operator fun invoke(): Flow<CycleStatus> =
        combine(
            cycles.observeCurrentCycle(),
            fertilePrefs.observeEnabled(),
            today(),
        ) { cycle, fertileOn, today -> compute(cycle, fertileOn, today) }

    /** Re-emits at midnight so the card moves to the next day without a restart. */
    private fun today(): Flow<LocalDate> = flow {
        while (true) {
            val now = LocalDateTime.now(clock)
            emit(now.toLocalDate())
            val untilMidnight = Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay())
            delay((untilMidnight.toMillis() + 500).milliseconds)
        }
    }

    private fun compute(cycle: CurrentCycle?, fertileOn: Boolean, today: LocalDate): CycleStatus {
        if (cycle == null) return CycleStatus.Empty

        val cycleDay = ChronoUnit.DAYS.between(cycle.startDate, today).toInt() + 1
        if (cycleDay < 1) return CycleStatus.Empty // start date in the future: treat as not started

        val nextStart = cycle.startDate.plusDays(cycle.cycleLengthDays.toLong())
        val daysUntil = ChronoUnit.DAYS.between(today, nextStart).toInt()
        val fertile = if (fertileOn) cycle.fertileWindow() else null

        val phase = when {
            daysUntil <= 0 -> CyclePhase.Overdue
            cycleDay <= cycle.periodLengthDays -> CyclePhase.Period
            fertile != null && cycleDay in fertile.startDay..fertile.endDay -> CyclePhase.Fertile
            else -> CyclePhase.Regular
        }

        return CycleStatus.Active(
            cycleDay = cycleDay,
            cycleLengthDays = cycle.cycleLengthDays,
            periodLengthDays = cycle.periodLengthDays,
            phase = phase,
            daysUntilNextPeriod = daysUntil,
            fertileWindow = fertile,
        )
    }

    /**
     * Calendar method: ovulation ~14 days before the next period starts, fertile window =
     * 5 days before ovulation + ovulation day. Clamped so it never overlaps the period.
     * This is an estimate and is unreliable for irregular cycles.
     */
    private fun CurrentCycle.fertileWindow(): FertileWindow? {
        val ovulationDay = cycleLengthDays - LUTEAL_PHASE_DAYS + 1 // 28-day cycle -> day 15
        val startDay = maxOf(ovulationDay - DAYS_BEFORE_OVULATION, periodLengthDays + 1)
        if (startDay > ovulationDay) return null
        return FertileWindow(
            start = startDate.plusDays(startDay - 1L),
            end = startDate.plusDays(ovulationDay - 1L),
            startDay = startDay,
            endDay = ovulationDay,
        )
    }

    private companion object {
        const val LUTEAL_PHASE_DAYS = 14
        const val DAYS_BEFORE_OVULATION = 5
    }
}