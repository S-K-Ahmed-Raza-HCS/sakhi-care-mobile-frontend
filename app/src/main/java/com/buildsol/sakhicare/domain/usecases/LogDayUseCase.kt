package com.buildsol.sakhicare.domain.usecases 

import com.buildsol.sakhicare.core.domain.CycleCalculator
import com.buildsol.sakhicare.core.domain.PeriodLogDecision
import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.model.DayType
import com.buildsol.sakhicare.domain.repository.CycleSettingsRepository
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import javax.inject.Inject

sealed interface PeriodLogResult {
    data object Saved : PeriodLogResult
    data object SavedAsSpotting : PeriodLogResult
    data class NeedsConfirmation(val date: LocalDate) : PeriodLogResult
}

class LogDayUseCase @Inject constructor(
    private val days: DayLogRepository,
    private val settings: CycleSettingsRepository,
    private val calculator: CycleCalculator,
) {
    suspend fun logPeriod(date: LocalDate): PeriodLogResult {
        val decision = calculator.checkPeriodLog(
            days = days.observeDays(date.minusMonths(4)).first(),
            settings = settings.observeSettings().first(),
            date = date,
        )
        return when (decision) {
            PeriodLogDecision.ACCEPT -> {
                days.upsert(DayLog(date, DayType.PERIOD))
                PeriodLogResult.Saved
            }
            PeriodLogDecision.SPOTTING -> {
                days.upsert(DayLog(date, DayType.SPOTTING))
                PeriodLogResult.SavedAsSpotting
            }
            PeriodLogDecision.ASK_USER -> PeriodLogResult.NeedsConfirmation(date)
        }
    }

    /** Called after the user answers the "new period or spotting?" prompt. */
    suspend fun resolvePeriod(date: LocalDate, isNewPeriod: Boolean) {
        days.upsert(DayLog(date, if (isNewPeriod) DayType.PERIOD else DayType.SPOTTING))
    }

    suspend fun logNotPeriod(date: LocalDate) {
        days.upsert(DayLog(date, DayType.NOT_PERIOD))
    }
}