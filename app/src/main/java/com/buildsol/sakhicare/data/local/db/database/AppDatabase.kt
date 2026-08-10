package com.buildsol.sakhicare.data.local.db.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.buildsol.sakhicare.data.local.db.dao.CycleDao
import com.buildsol.sakhicare.data.local.db.dao.DischargeLogDao
import com.buildsol.sakhicare.data.local.db.dao.FlowLogDao
import com.buildsol.sakhicare.data.local.db.dao.MoodLogDao
import com.buildsol.sakhicare.data.local.db.dao.PainLogDao
import com.buildsol.sakhicare.data.local.db.dao.ProfileDao
import com.buildsol.sakhicare.data.local.db.entity.CycleEntity
import com.buildsol.sakhicare.data.local.db.entity.DischargeLogEntity
import com.buildsol.sakhicare.data.local.db.entity.FlowLogEntity
import com.buildsol.sakhicare.data.local.db.entity.MoodLogEntity
import com.buildsol.sakhicare.data.local.db.entity.PainLogEntity
import com.buildsol.sakhicare.data.local.db.entity.ProfileEntity


@Database(
    entities = [
        ProfileEntity::class,
        CycleEntity::class,
        MoodLogEntity::class,
        FlowLogEntity::class,
        DischargeLogEntity::class,
        PainLogEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun cycleDao(): CycleDao
    abstract fun moodLogDao(): MoodLogDao
    abstract fun flowLogDao(): FlowLogDao
    abstract fun dischargeLogDao(): DischargeLogDao
    abstract fun painLogDao(): PainLogDao
}