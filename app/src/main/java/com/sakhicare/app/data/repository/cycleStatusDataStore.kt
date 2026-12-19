package com.sakhicare.app.data.repository

import androidx.datastore.preferences.core.booleanPreferencesKey
import com.sakhicare.app.data.local.datastore.DataStoreHelper
import com.sakhicare.app.data.local.datastore.DataStoreKey
import com.sakhicare.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreFertileWindowPreferences @Inject constructor(
    private val dataStore: DataStoreHelper,
) : UserPreferencesRepository {

    private val enabledKey = booleanPreferencesKey("fertile_window_enabled")

    override val isOnboardingComplete: Flow<Boolean> =
        dataStore.get(DataStoreKey.ONBOARDING_COMPLETED, false)

    override suspend fun setOnboardingComplete(value: Boolean) {
        dataStore.put(DataStoreKey.ONBOARDING_COMPLETED, value)
    }

    override fun observeEnabled(): Flow<Boolean> =
        dataStore.get(DataStoreKey.FERTILE_WINDOW_ENABLED, false)

    override suspend fun setEnabled(enabled: Boolean) {
        dataStore.put(DataStoreKey.FERTILE_WINDOW_ENABLED, enabled)
    }

    override suspend fun updateLastOpened(timeInMillis: Long) {
        dataStore.put(DataStoreKey.LAST_OPENED_TIME, timeInMillis)
    }

    override suspend fun updateStreak() {
        val nowMillis = System.currentTimeMillis()
        val today = Instant.ofEpochMilli(nowMillis)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()

        val lastOpenedMillis = dataStore.get(DataStoreKey.LAST_OPENED_TIME, 0L).first()
        val currentStreak = dataStore.get(DataStoreKey.CURRENT_STREAK, 0).first()

        if (lastOpenedMillis == 0L) {
            dataStore.put(DataStoreKey.CURRENT_STREAK, 1)
            dataStore.put(DataStoreKey.LAST_OPENED_TIME, nowMillis)
        } else {
            val lastOpenedDate = Instant.ofEpochMilli(lastOpenedMillis)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

            when (lastOpenedDate) {
                today -> {
                    // Already opened today: do not update streak again
                }
                today.minusDays(1) -> {
                    dataStore.put(DataStoreKey.CURRENT_STREAK, currentStreak + 1)
                    dataStore.put(DataStoreKey.LAST_OPENED_TIME, nowMillis)
                }
                else -> {
                    dataStore.put(DataStoreKey.CURRENT_STREAK, 1)
                    dataStore.put(DataStoreKey.LAST_OPENED_TIME, nowMillis)
                }
            }
        }
    }

    override suspend fun getCurrentStreak(): Flow<Int> {
        return dataStore.get(DataStoreKey.CURRENT_STREAK, 0)
    }
}