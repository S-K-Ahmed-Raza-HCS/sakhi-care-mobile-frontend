package com.buildsol.sakhicare.data.local.datastore

import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SessionDataSource @Inject constructor(
    private val dataStoreHelper: DataStoreHelper
) {

    suspend fun saveSession(
        userId: String,
        accessToken: String
    ) {
        dataStoreHelper.put(
            DataStoreKey.USER_ID,
            userId
        )

        dataStoreHelper.put(
            DataStoreKey.ACCESS_TOKEN,
            accessToken
        )

        dataStoreHelper.put(
            DataStoreKey.AUTHENTICATED,
            true
        )
    }

    fun getAccessToken(): Flow<String> {
        return dataStoreHelper.get(
            key = DataStoreKey.ACCESS_TOKEN,
            default = ""
        )
    }

    fun getUserId(): Flow<String> {
        return dataStoreHelper.get(
            key = DataStoreKey.USER_ID,
            default = ""
        )
    }

    fun isAuthenticated(): Flow<Boolean> {
        return dataStoreHelper.get(
            key = DataStoreKey.AUTHENTICATED,
            default = false
        )
    }

    suspend fun clearSession() {
        dataStoreHelper.remove(DataStoreKey.USER_ID)
        dataStoreHelper.remove(DataStoreKey.ACCESS_TOKEN)
        dataStoreHelper.remove(DataStoreKey.AUTHENTICATED)
    }
}