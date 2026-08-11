package com.buildsol.sakhicare.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "flow_logs")
data class FlowLogEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val cycleId: String?,
    val logDate: Long,
    val padCount: Int,
    val flowIntensity: String,
    val updatedAt: Long,
    val isSynced: Boolean = false,
    val isMarkedForDeletion: Boolean = false
)
