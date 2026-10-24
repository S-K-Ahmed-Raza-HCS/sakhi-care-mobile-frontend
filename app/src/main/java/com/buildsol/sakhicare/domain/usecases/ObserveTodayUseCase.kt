package com.buildsol.sakhicare.domain.usecases

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

/** Emits today's date and re-emits at midnight, so day-dependent UI refreshes without a restart. */
class ObserveTodayUseCase @Inject constructor(
    private val clock: Clock,
) {
    operator fun invoke(): Flow<LocalDate> = flow {
        while (true) {
            val now = LocalDateTime.now(clock)
            emit(now.toLocalDate())
            val untilMidnight = Duration.between(now, now.toLocalDate().plusDays(1).atStartOfDay())
            delay((untilMidnight.toMillis() + 500).milliseconds)
        }
    }.distinctUntilChanged()
}