package com.buildsol.sakhicare.data.local.datastore

import com.buildsol.sakhicare.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionDataSource @Inject constructor(
    private val dataStoreHelper: DataStoreHelper,
    @param:ApplicationScope private val applicationScope: CoroutineScope
) : TokenProvider {

    @Volatile
    private var cachedAccessToken: String? = null

    init {
        applicationScope.launch {
            getToken().collect { token ->
                cachedAccessToken = token.takeIf { it.isNotBlank() }
            }
        }
    }

    override fun getAccessToken(): String? = cachedAccessToken

    suspend fun saveSession(userId: String, accessToken: String) {
        dataStoreHelper.put(DataStoreKey.USER_ID, userId)
        dataStoreHelper.put(DataStoreKey.ACCESS_TOKEN, accessToken)
        dataStoreHelper.put(DataStoreKey.AUTHENTICATED, true)
    }

    fun getToken(): Flow<String> =
        dataStoreHelper.get(DataStoreKey.ACCESS_TOKEN, "")

    fun getUserId(): Flow<String> =
        dataStoreHelper.get(DataStoreKey.USER_ID, "")

    fun isAuthenticated(): Flow<Boolean> =
        dataStoreHelper.get(DataStoreKey.AUTHENTICATED, false)

    suspend fun clearSession() {
        dataStoreHelper.remove(DataStoreKey.USER_ID)
        dataStoreHelper.remove(DataStoreKey.ACCESS_TOKEN)
        dataStoreHelper.remove(DataStoreKey.AUTHENTICATED)
        cachedAccessToken = null
    }
}