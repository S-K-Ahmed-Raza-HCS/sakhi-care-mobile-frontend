package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.remote.dto.cyclesettings.CycleSettingsDto
import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogDto
import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogUpsertItemDto
import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogUpsertRequest
import com.buildsol.sakhicare.domain.model.CycleSettings
import com.buildsol.sakhicare.domain.model.DayLog
import com.buildsol.sakhicare.domain.model.DayType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * The backend identifies a day by its `YYYY-MM-DD` calendar date, while the app stores every day as
 * an epoch-millisecond timestamp (start of day, device zone). These helpers are the only place the
 * two representations meet.
 */
private val wireDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ISO_LOCAL_DATE

fun millisToWireDate(millis: Long): String =
    Instant.ofEpochMilli(millis)
        .atZone(ZoneId.systemDefault())
        .toLocalDate()
        .format(wireDateFormatter)

fun LocalDate.toWireDate(): String =
    format(wireDateFormatter)

fun wireDateToMillis(date: String): Long =
    LocalDate.parse(date, wireDateFormatter)
        .atStartOfDay(ZoneId.systemDefault())
        .toInstant()
        .toEpochMilli()

fun PeriodLogDto.toDomain(): DayLog? {
    val dayType = DayType.entries.firstOrNull {
        it.name == type.uppercase()
    } ?: return null

    return DayLog(
        startDateMillis = wireDateToMillis(date),
        type = dayType
    )
}

fun DayLog.toUpsertRequest(): PeriodLogUpsertRequest =
    PeriodLogUpsertRequest(
        type = type.name
    )

fun DayLog.toBatchUpsertItem(): PeriodLogUpsertItemDto =
    PeriodLogUpsertItemDto(
        date = millisToWireDate(startDateMillis),
        type = type.name
    )