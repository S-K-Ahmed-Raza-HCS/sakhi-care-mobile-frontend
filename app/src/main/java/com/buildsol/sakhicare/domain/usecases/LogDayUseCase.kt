package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.core.domain.CycleCalculator
import com.buildsol.sakhicare.core.domain.PeriodLogDecision
import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.model.DayType
import com.buildsol.sakhicare.domain.repository.CycleSettingsRepository
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

sealed interface PeriodLogResult {
    data object Saved : PeriodLogResult
    data object SavedAsSpotting : PeriodLogResult
    data class NeedsConfirmation(val dateMillis: Long) : PeriodLogResult
}

class LogDayUseCase @Inject constructor(
    private val days: DayLogRepository,
    private val settings: CycleSettingsRepository,
    private val calculator: CycleCalculator,
) {
    suspend fun logPeriod(date: LocalDate): PeriodLogResult {
        val millis = localDateToMillis(date)
        val decision = calculator.checkPeriodLog(
            days = days.observeDays(date.minusMonths(4)).first(),
            settings = settings.observeSettings().first(),
            dateMillis = millis,
        )
        return when (decision) {
            PeriodLogDecision.ACCEPT -> {
                days.upsert(DayLog(millis, DayType.PERIOD))
                PeriodLogResult.Saved
            }
            PeriodLogDecision.SPOTTING -> {
                days.upsert(DayLog(millis, DayType.SPOTTING))
                PeriodLogResult.SavedAsSpotting
            }
            PeriodLogDecision.ASK_USER -> PeriodLogResult.NeedsConfirmation(millis)
        }
    }

    /** Called after the user answers the "new period or spotting?" prompt. */
    suspend fun resolvePeriod(dateMillis: Long, isNewPeriod: Boolean) {
        days.upsert(DayLog(dateMillis, if (isNewPeriod) DayType.PERIOD else DayType.SPOTTING))
    }

    suspend fun logNotPeriod(date: LocalDate) {
        days.upsert(DayLog(localDateToMillis(date), DayType.NOT_PERIOD))
    }

    private fun localDateToMillis(ld: LocalDate) = ld.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}