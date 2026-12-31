package com.sakhicare.app.data.repository

import com.sakhicare.app.data.local.datastore.DataStoreHelper
import com.sakhicare.app.data.local.datastore.DataStoreKey
import com.sakhicare.app.domain.repository.StreakPopupRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class StreakPopupRepositoryImpl @Inject constructor(
    private val dataStoreHelper: DataStoreHelper,
) : StreakPopupRepository {

    override val seen: Flow<Boolean> =
        dataStoreHelper.get(DataStoreKey.STREAK_POPUP_SEEN, false).distinctUntilChanged()

    override suspend fun setSeen(value: Boolean) =
        dataStoreHelper.put(DataStoreKey.STREAK_POPUP_SEEN, value)
}

