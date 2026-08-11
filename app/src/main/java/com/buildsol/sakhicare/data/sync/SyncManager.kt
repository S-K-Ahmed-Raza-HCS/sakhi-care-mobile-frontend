package com.buildsol.sakhicare.data.sync

import com.buildsol.sakhicare.data.local.db.dao.*
import com.buildsol.sakhicare.data.local.db.entity.SyncMetadataEntity
import com.buildsol.sakhicare.data.mapper.*
import com.buildsol.sakhicare.data.remote.api.SyncApiService
import kotlinx.coroutines.CancellationException


class SyncManager(
    private val syncApi: SyncApiService,
    private val cycleDao: CycleDao,
    private val moodLogDao: MoodLogDao,
    private val flowLogDao: FlowLogDao,
    private val dischargeLogDao: DischargeLogDao,
    private val painLogDao: PainLogDao,
    private val syncMetadataDao: SyncMetadataDao
) {
    suspend fun sync(token: String): SyncResult {
        var pushed = 0
        var pulled = 0
        var failed = 0

        try {
            pushCycles(token).also { pushed += it.first; failed += it.second }
            pushMoodLogs(token).also { pushed += it.first; failed += it.second }
            pushFlowLogs(token).also { pushed += it.first; failed += it.second }
            pushDischargeLogs(token).also { pushed += it.first; failed += it.second }
            pushPainLogs(token).also { pushed += it.first; failed += it.second }

            pulled += pullCycles(token)
            pulled += pullMoodLogs(token)
            pulled += pullFlowLogs(token)
            pulled += pullDischargeLogs(token)
            pulled += pullPainLogs(token)

            return SyncResult(failed == 0, pushed, pulled, failed)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return SyncResult(false, pushed, pulled, failed, e.message)
        }
    }

    private suspend fun pushCycles(token: String): Pair<Int, Int> {
        val pending = cycleDao.getUnsynced()
        if (pending.isEmpty()) return 0 to 0
        val r = syncApi.pushCycles(token, pending.map { it.toDto() })
        cycleDao.markSynced(r.syncedIds)
        cycleDao.deleteByIds(pending.filter { it.id in r.syncedIds && it.isMarkedForDeletion }.map { it.id })
        return r.syncedIds.size to r.failedIds.size
    }

    private suspend fun pushMoodLogs(token: String): Pair<Int, Int> {
        val pending = moodLogDao.getUnsynced()
        if (pending.isEmpty()) return 0 to 0
        val r = syncApi.pushMoodLogs(token, pending.map { it.toDto() })
        moodLogDao.markSynced(r.syncedIds)
        moodLogDao.deleteByIds(pending.filter { it.id in r.syncedIds && it.isMarkedForDeletion }.map { it.id })
        return r.syncedIds.size to r.failedIds.size
    }

    private suspend fun pushFlowLogs(token: String): Pair<Int, Int> {
        val pending = flowLogDao.getUnsynced()
        if (pending.isEmpty()) return 0 to 0
        val r = syncApi.pushFlowLogs(token, pending.map { it.toDto() })
        flowLogDao.markSynced(r.syncedIds)
        flowLogDao.deleteByIds(pending.filter { it.id in r.syncedIds && it.isMarkedForDeletion }.map { it.id })
        return r.syncedIds.size to r.failedIds.size
    }

    private suspend fun pushDischargeLogs(token: String): Pair<Int, Int> {
        val pending = dischargeLogDao.getUnsynced()
        if (pending.isEmpty()) return 0 to 0
        val r = syncApi.pushDischargeLogs(token, pending.map { it.toDto() })
        dischargeLogDao.markSynced(r.syncedIds)
        dischargeLogDao.deleteByIds(pending.filter { it.id in r.syncedIds && it.isMarkedForDeletion }.map { it.id })
        return r.syncedIds.size to r.failedIds.size
    }

    private suspend fun pushPainLogs(token: String): Pair<Int, Int> {
        val pending = painLogDao.getUnsynced()
        if (pending.isEmpty()) return 0 to 0
        val r = syncApi.pushPainLogs(token, pending.map { it.toDto() })
        painLogDao.markSynced(r.syncedIds)
        painLogDao.deleteByIds(pending.filter { it.id in r.syncedIds && it.isMarkedForDeletion }.map { it.id })
        return r.syncedIds.size to r.failedIds.size
    }

    private suspend fun pullCycles(token: String): Int {
        val key = "cycles"
        val since = syncMetadataDao.getLastSyncedAt(key) ?: 0L
        val remote = syncApi.pullCycles(token, since)
        var applied = 0
        for (dto in remote) {
            val local = cycleDao.getById(dto.id)
            if (local == null || local.isSynced || dto.updatedAt > local.updatedAt) {
                if (dto.isMarkedForDeletion) cycleDao.deleteByIds(listOf(dto.id))
                else cycleDao.insert(dto.toEntity())
                applied++
            }
        }
        saveCursor(key, since, remote.map { it.updatedAt })
        return applied
    }

    private suspend fun pullMoodLogs(token: String): Int {
        val key = "mood_logs"
        val since = syncMetadataDao.getLastSyncedAt(key) ?: 0L
        val remote = syncApi.pullMoodLogs(token, since)
        var applied = 0
        for (dto in remote) {
            val local = moodLogDao.getById(dto.id)
            if (local == null || local.isSynced || dto.updatedAt > local.updatedAt) {
                if (dto.isMarkedForDeletion) moodLogDao.deleteByIds(listOf(dto.id))
                else moodLogDao.insert(dto.toEntity())
                applied++
            }
        }
        saveCursor(key, since, remote.map { it.updatedAt })
        return applied
    }

    private suspend fun pullFlowLogs(token: String): Int {
        val key = "flow_logs"
        val since = syncMetadataDao.getLastSyncedAt(key) ?: 0L
        val remote = syncApi.pullFlowLogs(token, since)
        var applied = 0
        for (dto in remote) {
            val local = flowLogDao.getById(dto.id)
            if (local == null || local.isSynced || dto.updatedAt > local.updatedAt) {
                if (dto.isMarkedForDeletion) flowLogDao.deleteByIds(listOf(dto.id))
                else flowLogDao.insert(dto.toEntity())
                applied++
            }
        }
        saveCursor(key, since, remote.map { it.updatedAt })
        return applied
    }

    private suspend fun pullDischargeLogs(token: String): Int {
        val key = "discharge_logs"
        val since = syncMetadataDao.getLastSyncedAt(key) ?: 0L
        val remote = syncApi.pullDischargeLogs(token, since)
        var applied = 0
        for (dto in remote) {
            val local = dischargeLogDao.getById(dto.id)
            if (local == null || local.isSynced || dto.updatedAt > local.updatedAt) {
                if (dto.isMarkedForDeletion) dischargeLogDao.deleteByIds(listOf(dto.id))
                else dischargeLogDao.insert(dto.toEntity())
                applied++
            }
        }
        saveCursor(key, since, remote.map { it.updatedAt })
        return applied
    }

    private suspend fun pullPainLogs(token: String): Int {
        val key = "pain_logs"
        val since = syncMetadataDao.getLastSyncedAt(key) ?: 0L
        val remote = syncApi.pullPainLogs(token, since)
        var applied = 0
        for (dto in remote) {
            val local = painLogDao.getById(dto.id)
            if (local == null || local.isSynced || dto.updatedAt > local.updatedAt) {
                if (dto.isMarkedForDeletion) painLogDao.deleteByIds(listOf(dto.id))
                else painLogDao.insert(dto.toEntity())
                applied++
            }
        }
        saveCursor(key, since, remote.map { it.updatedAt })
        return applied
    }

    private suspend fun saveCursor(key: String, current: Long, timestamps: List<Long>) {
        val newest = timestamps.maxOrNull() ?: return
        if (newest > current) {
            syncMetadataDao.save(SyncMetadataEntity(key, newest))
        }
    }
}
