package com.buildsol.sakhicare.data.local.datastore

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
        dataStore.edit { preferences ->
            preferences[key] = value
        }
    }

    fun <T> get(
        key: Preferences.Key<T>,
        default :T
    ): Flow<T> {
        return dataStore.data.map { preferences ->
            preferences[key] ?: default
        }
    }

    suspend fun <T> remove(
        key: Preferences.Key<T>
    ) {
        dataStore.edit { preferences ->
            preferences.remove(key)
        }
    }

    suspend fun clear() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}