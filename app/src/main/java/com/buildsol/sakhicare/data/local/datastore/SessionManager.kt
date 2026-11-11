
package com.buildsol.sakhicare.data.local.datastore

import com.buildsol.sakhicare.data.remote.api.RefreshApiService
import com.buildsol.sakhicare.data.remote.dto.login.RefreshTokenRequestDto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor(
    private val sessionDataSource: SessionDataSource,
    private val refreshApiService: RefreshApiService
) {
    private val refreshMutex = Mutex()

    /**
     * Returns a valid access token after refreshing if necessary.
     *
     * failedAccessToken is the token used by the request that received 401.
     */
    suspend fun refreshAccessToken(
        failedAccessToken: String
    ): String? = refreshMutex.withLock {

        // Another request may already have refreshed the token.
        val currentAccessToken = sessionDataSource.getToken().first()

        if (
            currentAccessToken.isNotBlank() &&
            currentAccessToken != failedAccessToken
        ) {
            return@withLock currentAccessToken
        }

        val refreshToken = sessionDataSource.getRefreshToken().first()

        if (refreshToken.isBlank()) {
            sessionDataSource.clearSession()
            return@withLock null
        }

        try {
            val response = refreshApiService.refreshToken(
                RefreshTokenRequestDto(refreshToken)
            )

            response.result.error?.let { error ->
                if (
                    error.code == "TOKEN_EXPIRED" ||
                    error.code == "TOKEN_REVOKED"
                ) {
                    sessionDataSource.clearSession()
                }
                return@withLock null
            }

            val tokens = response.result.data
                ?: return@withLock null

            val userId = sessionDataSource.getUserId().first()

            if (userId.isBlank()) {
                sessionDataSource.clearSession()
                return@withLock null
            }

            sessionDataSource.saveSession(
                userId = userId,
                accessToken = tokens.accessToken,
                refreshToken = tokens.refreshToken,
                sessionId = tokens.sessionId
            )

            tokens.accessToken
        } catch (e: IOException) {
            // Network failure is not proof that the session is invalid.
            null
        } catch (e: HttpException) {
            if (e.code() == 401) {
                sessionDataSource.clearSession()
            }
            null
        }
    }
}
