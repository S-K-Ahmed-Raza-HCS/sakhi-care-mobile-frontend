package com.buildsol.sakhicare.data.remote.dto

import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.model.DayType
import java.time.LocalDate

/** API payload. Keep this separate from the domain model so backend JSON can evolve independently. */
data class DayLogDto(
    val date: String,
    val type: String,
) {
    fun toDomain(): DayLog = DayLog(LocalDate.parse(date), DayType.valueOf(type.uppercase()))

    companion object {
        fun fromDomain(log: DayLog) = DayLogDto(date = log.date.toString(), type = log.type.name)
    }
}
