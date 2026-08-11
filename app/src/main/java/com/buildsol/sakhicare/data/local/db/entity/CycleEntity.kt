package com.buildsol.sakhicare.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cycles")
data class CycleEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val startDate: Long,
    val endDate: Long?,
    val avgCycleLength: Int,
    val avgPeriodLength: Int,
    val updatedAt: Long,
    val isSynced: Boolean = false,
    val isMarkedForDeletion: Boolean = false
)
