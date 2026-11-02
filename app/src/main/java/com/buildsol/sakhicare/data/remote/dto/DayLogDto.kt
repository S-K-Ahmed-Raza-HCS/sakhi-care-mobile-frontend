package com.buildsol.sakhicare.data.remote.dto

import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.model.DayType

/** API payload. Keep this separate from the domain model so backend JSON can evolve independently. */
data class DayLogDto(
    val startDateMillis: Long,
    val type: String,
) {
    fun toDomain(): DayLog = DayLog(startDateMillis, DayType.valueOf(type.uppercase()))

    companion object {
        fun fromDomain(log: DayLog) = DayLogDto(startDateMillis = log.startDateMillis, type = log.type.name)
    }
}
