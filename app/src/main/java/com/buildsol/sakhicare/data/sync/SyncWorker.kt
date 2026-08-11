package com.buildsol.sakhicare.data.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

/**
 * Keep synchronization logic in SyncManager.
 *
 * Because SyncManager/AuthTokenProvider are constructor dependencies, provide
 * this Worker through your existing DI WorkerFactory.
 */
class SyncWorker(
    appContext: Context,
    workerParams: WorkerParameters,
    private val syncManager: SyncManager,
    private val authTokenProvider: AuthTokenProvider
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val token = authTokenProvider.getAccessToken() ?: return Result.success()

        val result = syncManager.sync(token)

        return when {
            result.success -> Result.success()
            result.errorMessage != null -> Result.retry()
            result.failedCount > 0 -> Result.retry()
            else -> Result.failure()
        }
    }
}
