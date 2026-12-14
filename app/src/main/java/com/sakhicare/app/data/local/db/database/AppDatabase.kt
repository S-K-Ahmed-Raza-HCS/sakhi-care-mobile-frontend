package com.sakhicare.app.data.local.db.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.sakhicare.app.data.local.db.dao.CycleDao
import com.sakhicare.app.data.local.db.dao.DischargeLogDao
import com.sakhicare.app.data.local.db.dao.FlowLogDao
import com.sakhicare.app.data.local.db.dao.MoodLogDao
import com.sakhicare.app.data.local.db.dao.PainLogDao
import com.sakhicare.app.data.local.db.dao.ProfileDao
import com.sakhicare.app.data.local.db.entity.CycleEntity
import com.sakhicare.app.data.local.db.entity.DischargeLogEntity
import com.sakhicare.app.data.local.db.entity.FlowLogEntity
import com.sakhicare.app.data.local.db.entity.MoodLogEntity
import com.sakhicare.app.data.local.db.entity.PainLogEntity
import com.sakhicare.app.data.local.db.entity.ProfileEntity
import com.sakhicare.app.data.local.db.entity.SyncMetadataEntity
import com.sakhicare.app.data.local.db.entity.SyncOperationEntity


@Database(
    entities = [
        ProfileEntity::class,
        CycleEntity::class,
        MoodLogEntity::class,
        FlowLogEntity::class,
        DischargeLogEntity::class,
        PainLogEntity::class,
        SyncMetadataEntity::class,
        SyncOperationEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class SakhiDatabase : RoomDatabase() {
    abstract fun profileDao(): ProfileDao
    abstract fun cycleDao(): CycleDao
    abstract fun moodLogDao(): MoodLogDao
    abstract fun flowLogDao(): FlowLogDao
    abstract fun dischargeLogDao(): DischargeLogDao
    abstract fun painLogDao(): PainLogDao
}