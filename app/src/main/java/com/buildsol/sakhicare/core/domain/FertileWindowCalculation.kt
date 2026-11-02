package com.buildsol.sakhicare.core.domain


import com.buildsol.sakhicare.domain.model.CurrentCycle
import com.buildsol.sakhicare.domain.model.FertileWindow

private const val LUTEAL_PHASE_DAYS = 14
private const val DAYS_BEFORE_OVULATION = 5

/**
 * Calendar method: ovulation ~14 days before the next period starts, fertile window =
 * 5 days before ovulation + ovulation day. Clamped so it never overlaps the period.
 * This is an estimate and is unreliable for irregular cycles.
 *
 * Shared by the status card and the week strip so the two can never disagree.
 */
fun CurrentCycle.fertileWindow(): FertileWindow? {
    val ovulationDay = cycleLengthDays - LUTEAL_PHASE_DAYS + 1
    val startDay = maxOf(ovulationDay - DAYS_BEFORE_OVULATION, periodLengthDays + 1)
    if (startDay > ovulationDay) return null
    return FertileWindow(
        startMillis = startDateMillis + (startDay - 1L) * 86_400_000L,
        endMillis = startDateMillis + (ovulationDay - 1L) * 86_400_000L,
        startDay = startDay,
        endDay = ovulationDay,
    )
}