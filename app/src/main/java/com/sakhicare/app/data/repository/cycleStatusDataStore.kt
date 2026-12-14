package com.sakhicare.app.data.repository

import androidx.datastore.preferences.core.booleanPreferencesKey
import com.sakhicare.app.data.local.datastore.DataStoreHelper
import com.sakhicare.app.data.local.datastore.DataStoreKey
import com.sakhicare.app.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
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