package com.buildsol.sakhicare.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "profiles")
data class ProfileEntity(
    @PrimaryKey val id: String,
    val relationship: String,
    val createdAt: Long
)