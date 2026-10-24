package com.buildsol.sakhicare.domain.repository

import com.buildsol.sakhicare.domain.model.DayLog
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface DayLogRepository {
    /** All logs from [from] (inclusive) up to today, oldest first. */
    fun observeDays(from: LocalDate): Flow<List<DayLog>>

    /** One log per date: writing the same date again replaces it. */
    suspend fun upsert(log: DayLog)

    /** Removes the answer, so the day goes back to "unknown". */
    suspend fun delete(date: LocalDate)
}
