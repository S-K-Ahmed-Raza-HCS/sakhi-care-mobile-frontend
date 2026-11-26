package com.buildsol.sakhicare.data.local.datastore

import com.buildsol.sakhicare.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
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
                cachedAccessToken = token.takeIf(String::isNotBlank)
            }
        }

        applicationScope.launch {
            getUserId().collect { userId ->
                cachedUserId = userId.takeIf(String::isNotBlank)
            }
        }
    }

    override fun getAccessToken(): String? = cachedAccessToken

    fun getCachedUserId(): String? = cachedUserId

    suspend fun saveSession(
        userId: String,
        accessToken: String,
        refreshToken: String,
        sessionId: String
    ) {
        dataStoreHelper.updateSession(
            userId = userId,
            accessToken = accessToken,
            refreshToken = refreshToken,
            sessionId = sessionId
        )

        // Update immediately; don't wait for the Flow collector.
        cachedAccessToken = accessToken.takeIf(String::isNotBlank)
        cachedUserId = userId.takeIf(String::isNotBlank)
    }

    suspend fun updateTokens(
        accessToken: String,
        refreshToken: String,
        sessionId: String
    ) {
        val userId = getUserId().first()

        saveSession(
            userId = userId,
            accessToken = accessToken,
            refreshToken = refreshToken,
            sessionId = sessionId
        )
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

    fun isOnboardingCompleted(): Flow<Boolean> =
        dataStoreHelper.get(DataStoreKey.ONBOARDING_COMPLETED, false)

    suspend fun clearSession() {
        dataStoreHelper.clearSession()
        cachedAccessToken = null
        cachedUserId = null
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        dataStoreHelper.putBoolean(DataStoreKey.ONBOARDING_COMPLETED, completed)
    }
}
