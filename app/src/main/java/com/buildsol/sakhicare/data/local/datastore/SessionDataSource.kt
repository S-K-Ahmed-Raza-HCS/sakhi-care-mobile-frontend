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

    @Volatile
    private var cachedUserId: String? = null

    init {
        applicationScope.launch {
            getToken().collect { token ->
                cachedAccessToken = token.takeIf { it.isNotBlank() }
            }
        }
        applicationScope.launch {
            getUserId().collect { userId ->
                cachedUserId = userId.takeIf { it.isNotBlank() }
            }
        }
    }

    override fun getAccessToken(): String? = cachedAccessToken

    /** Non-suspending read used by the encryption interceptor to build the per-request AAD. */
    fun getCachedUserId(): String? = cachedUserId

    suspend fun saveSession(
        userId: String,
        accessToken: String,
        refreshToken: String,
        sessionId: String
    ) {
        dataStoreHelper.put(DataStoreKey.USER_ID, userId)
        dataStoreHelper.put(DataStoreKey.ACCESS_TOKEN, accessToken)
        dataStoreHelper.put(DataStoreKey.REFRESH_TOKEN, refreshToken)
        dataStoreHelper.put(DataStoreKey.SESSION_ID, sessionId)
        dataStoreHelper.put(DataStoreKey.AUTHENTICATED, true)
    }

    fun getRefreshToken(): Flow<String> =
        dataStoreHelper.get(DataStoreKey.REFRESH_TOKEN, "")

    fun getSessionId(): Flow<String> =
        dataStoreHelper.get(DataStoreKey.SESSION_ID, "")

    fun getToken(): Flow<String> =
        dataStoreHelper.get(DataStoreKey.ACCESS_TOKEN, "")

    fun getUserId(): Flow<String> =
        dataStoreHelper.get(DataStoreKey.USER_ID, "")

    fun isAuthenticated(): Flow<Boolean> =
        dataStoreHelper.get(DataStoreKey.AUTHENTICATED, false)

    suspend fun clearSession() {
        dataStoreHelper.remove(DataStoreKey.USER_ID)
        dataStoreHelper.remove(DataStoreKey.ACCESS_TOKEN)
        dataStoreHelper.remove(DataStoreKey.REFRESH_TOKEN)
        dataStoreHelper.remove(DataStoreKey.SESSION_ID)
        dataStoreHelper.remove(DataStoreKey.AUTHENTICATED)

        cachedAccessToken = null
        cachedUserId = null
    }
}