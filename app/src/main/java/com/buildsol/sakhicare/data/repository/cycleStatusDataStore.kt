package com.buildsol.sakhicare.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import com.buildsol.sakhicare.data.local.datastore.DataStoreHelper
import com.buildsol.sakhicare.data.local.datastore.DataStoreKey
import com.buildsol.sakhicare.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class DataStoreFertileWindowPreferences @Inject constructor(
    private val dataStore: DataStoreHelper,
) : UserPreferencesRepository {

    private val enabledKey = booleanPreferencesKey("fertile_window_enabled")

    override val isOnboardingComplete: Flow<Boolean> =
        dataStore.get(DataStoreKey.ONBOARDING_COMPLETED,false)

    override suspend fun setOnboardingComplete(value: Boolean) {
        dataStore.put(DataStoreKey.ONBOARDING_COMPLETED,value)
    }

    override fun observeEnabled(): Flow<Boolean> =
        dataStore.get(DataStoreKey.FERTILE_WINDOW_ENABLED, false)

    override suspend fun setEnabled(enabled: Boolean) {
        dataStore.put(DataStoreKey.FERTILE_WINDOW_ENABLED, enabled)
    }
}