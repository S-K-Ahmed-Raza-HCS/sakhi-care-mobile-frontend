package com.buildsol.sakhicare.domain.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Cycle(
    val startDate: LocalDate,
    val nextStartDate: LocalDate,
) {
    val lengthDays: Int
        get() = ChronoUnit.DAYS.between(startDate, nextStartDate).toInt()
}