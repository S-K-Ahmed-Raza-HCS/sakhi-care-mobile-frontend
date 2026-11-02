package com.buildsol.sakhicare.domain.model

import java.time.Instant
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class Cycle(
    val startDateMillis: Long,
    val nextStartDateMillis: Long,
) {
    val lengthDays: Int
        get() {
            val start = Instant.ofEpochMilli(startDateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
            val next = Instant.ofEpochMilli(nextStartDateMillis).atZone(ZoneId.systemDefault()).toLocalDate()
            return ChronoUnit.DAYS.between(start, next).toInt()
        }
}