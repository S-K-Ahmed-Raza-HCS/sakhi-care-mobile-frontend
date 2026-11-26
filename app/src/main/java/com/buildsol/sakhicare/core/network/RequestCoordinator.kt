package com.buildsol.sakhicare.core.network

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Coordinates API requests to prevent duplicate simultaneous calls to the same endpoint.
 * Uses Mutex to ensure only one request of a given type runs at a time.
 */
object RequestCoordinator {

    // Mutexes for critical endpoints
    private val authMutex = Mutex()
    private val dayLogMutex = Mutex()
    private val profileMutex = Mutex()
    private val cycleSettingsMutex = Mutex()

    /**
     * Executes an authentication-related request with mutex protection.
     * Covers: login, signup, sendOtp, restoreAccount
     */
    suspend fun <T> withAuthLock(block: suspend () -> T): T = authMutex.withLock {
        block()
    }

    /**
     * Executes a day log upsert request with mutex protection.
     */
    suspend fun <T> withDayLogLock(block: suspend () -> T): T = dayLogMutex.withLock {
        block()
    }

    /**
     * Executes a profile update request with mutex protection.
     */
    suspend fun <T> withProfileLock(block: suspend () -> T): T = profileMutex.withLock {
        block()
    }

    /**
     * Executes a cycle settings update request with mutex protection.
     */
    suspend fun <T> withCycleSettingsLock(block: suspend () -> T): T = cycleSettingsMutex.withLock {
        block()
    }
}