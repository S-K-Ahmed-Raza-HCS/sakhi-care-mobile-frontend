package com.buildsol.sakhicare.data.mapper

import com.buildsol.sakhicare.data.local.db.entity.*
import com.buildsol.sakhicare.data.remote.dto.*


fun CycleEntity.toDto() = CycleDto(
    id,
    profileId,
    startDate,
    endDate,
    avgCycleLength,
    avgPeriodLength,
    updatedAt,
    isMarkedForDeletion
)
fun CycleDto.toEntity() = CycleEntity(id, profileId, startDate, endDate, avgCycleLength, avgPeriodLength, updatedAt, true, isMarkedForDeletion)

fun MoodLogEntity.toDto() = MoodLogDto(id, profileId, cycleId, logDate, stressLevel, moodLabel, updatedAt, isMarkedForDeletion)
fun MoodLogDto.toEntity() = MoodLogEntity(id, profileId, cycleId, logDate, stressLevel, moodLabel, updatedAt, true, isMarkedForDeletion)

fun FlowLogEntity.toDto() = FlowLogDto(id, profileId, cycleId, logDate, padCount, flowIntensity, updatedAt, isMarkedForDeletion)
fun FlowLogDto.toEntity() = FlowLogEntity(id, profileId, cycleId, logDate, padCount, flowIntensity, updatedAt, true, isMarkedForDeletion)

fun DischargeLogEntity.toDto() = DischargeLogDto(id, profileId, logDate, colorCategory, shade, texture, odor, updatedAt, isMarkedForDeletion)
fun DischargeLogDto.toEntity() = DischargeLogEntity(id, profileId, logDate, colorCategory, shade, texture, odor, updatedAt, true, isMarkedForDeletion)

fun PainLogEntity.toDto() = PainLogDto(id, profileId, logDate, zone, intensityLevel, updatedAt, isMarkedForDeletion)
fun PainLogDto.toEntity() = PainLogEntity(id, profileId, logDate, zone, intensityLevel, updatedAt, true, isMarkedForDeletion)
