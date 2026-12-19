package com.sakhicare.app.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map




class DataStoreHelper(
    private val dataStore: DataStore<Preferences>
) {
    suspend fun <T> put(
        key: Preferences.Key<T>,
        value: T
    ) {
        dataStore.edit { it[key] = value }
    }

    fun <T> get(
        key: Preferences.Key<T>,
        default: T
    ): Flow<T> {
        return dataStore.data.map { it[key] ?: default }
    }

    suspend fun <T> remove(key: Preferences.Key<T>) {
        dataStore.edit { it.remove(key) }
    }

    suspend fun updateSession(
        userId: String,
        accessToken: String,
        refreshToken: String,
        sessionId: String
    ) {
        dataStore.edit { preferences ->
            preferences[DataStoreKey.USER_ID] = userId
            preferences[DataStoreKey.ACCESS_TOKEN] = accessToken
            preferences[DataStoreKey.REFRESH_TOKEN] = refreshToken
            preferences[DataStoreKey.SESSION_ID] = sessionId
            preferences[DataStoreKey.AUTHENTICATED] = true
        }
    }

    suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(DataStoreKey.USER_ID)
            preferences.remove(DataStoreKey.ACCESS_TOKEN)
            preferences.remove(DataStoreKey.REFRESH_TOKEN)
            preferences.remove(DataStoreKey.SESSION_ID)
            preferences.remove(DataStoreKey.AUTHENTICATED)
        }
    }

    suspend fun putBoolean(key: Preferences.Key<Boolean>, value: Boolean) {
        dataStore.edit { it[key] = value }
    }

    /**
     * Clears user-specific DataStore flags that should be reset on logout or account deletion.
     * Note: Session tokens (USER_ID, ACCESS_TOKEN, REFRESH_TOKEN, SESSION_ID, AUTHENTICATED)
     * are cleared separately by clearSession() in SessionDataSource.
     */
    suspend fun clearUserData() {
        dataStore.edit { preferences ->
            preferences.remove(DataStoreKey.ONBOARDING_COMPLETED)
            preferences.remove(DataStoreKey.NOTIFICATIONS_ENABLED)
            preferences.remove(DataStoreKey.FERTILE_WINDOW_ENABLED)
            preferences.remove(DataStoreKey.LAST_OPENED_TIME)
            preferences.remove(DataStoreKey.CURRENT_STREAK)
        }
    }
}
