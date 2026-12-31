package com.sakhicare.app.data.repository

import android.content.Context
import com.sakhicare.app.core.network.RequestCoordinator
import com.sakhicare.app.data.auth.GoogleSignInManager
import com.sakhicare.app.data.local.cache.CacheManager
import com.sakhicare.app.data.local.datastore.SessionDataSource
import com.sakhicare.app.data.mapper.toDomain
import com.sakhicare.app.data.remote.api.AuthApiService
import com.sakhicare.app.data.remote.dto.login.ApiErrorDto
import com.sakhicare.app.data.remote.dto.login.AuthActionResponseDto
import com.sakhicare.app.data.remote.dto.login.GoogleAuthRequestDto
import com.sakhicare.app.data.remote.dto.login.LoginRequestDto
import com.sakhicare.app.data.remote.dto.login.LogoutRequestDto
import com.sakhicare.app.data.remote.dto.login.PasswordResetRequestDto
import com.sakhicare.app.data.remote.dto.login.RefreshTokenRequestDto
import com.sakhicare.app.data.remote.dto.login.RestoreAccountRequestDto
import com.sakhicare.app.data.remote.dto.login.SendOtpRequestDto
import com.sakhicare.app.data.remote.dto.login.SignupRequestDto
import com.sakhicare.app.data.remote.dto.login.VerifyOtpRequestDto
import com.sakhicare.app.domain.model.AuthError
import com.sakhicare.app.domain.model.AuthResult
import com.sakhicare.app.domain.model.AuthTokens
import com.sakhicare.app.domain.model.OtpInfo
import com.sakhicare.app.domain.model.OtpType
import com.sakhicare.app.domain.model.Result
import com.sakhicare.app.domain.repository.AuthRepository
import com.sakhicare.app.domain.repository.ProfileStorage
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionDataSource: SessionDataSource,
    private val googleSignInManager: GoogleSignInManager,
    private val json: Json,
    private val cacheManager: CacheManager,
    private val profileStorage: ProfileStorage
) : AuthRepository {

    override suspend fun sendOtp(
        email: String,
        type: OtpType
    ): Result<OtpInfo> = RequestCoordinator.withAuthLock {
        execute {
            val response = authApiService.sendOtp(
                SendOtpRequestDto(email, type.name)
            )

            response.result.error?.let { throw AuthApiException(it) }

            if (response.result.data == null) {
                throw IllegalStateException("No OTP response returned")
            }
            response.result.data.toDomain()
        }
    }

    override suspend fun verifyOtp(
        email: String,
        code: String,
        type: OtpType
    ): Result<Unit> = RequestCoordinator.withAuthLock {
        execute {
            val request = VerifyOtpRequestDto(email, code, type.name)
            val response = authApiService.verifyOtp(
                request
            )

            response.result.error?.let { throw AuthApiException(it) }

            if (response.result.data?.verified != true) {
                throw IllegalStateException("OTP verification failed")
            }
        }
    }

    override suspend fun signup(
        email: String,
        password: String,
        otpCode: String,
        name: String,
        phoneNumber: String?,
        age: Int?
    ): Result<AuthResult> = RequestCoordinator.withAuthLock {
        execute {
            val response = authApiService.signup(
                SignupRequestDto(
                    email = email,
                    password = password,
                    name = name,
                    phoneNumber = phoneNumber,
                    age = age,
                    otpCode = otpCode
                )
            )

            response.result.error?.let { throw AuthApiException(it) }

            val authResult = response.result.data?.toDomain()
                ?: throw IllegalStateException("No signup data returned")

            saveSession(authResult)
            authResult
        }
    }

    override suspend fun login(
        email: String,
        password: String
    ): Result<AuthResult> = RequestCoordinator.withAuthLock {
        execute {
            val response = authApiService.login(
                LoginRequestDto(email, password)
            )

            response.result.error?.let { throw AuthApiException(it) }

            val authResult = response.result.data?.toDomain()
                ?: throw IllegalStateException("No login data returned")

            saveSession(authResult)
            authResult
        }
    }

    override suspend fun googleLogin(
        context: Context
    ): Result<AuthResult> = execute {
        val idToken = googleSignInManager.getIdToken(context)

        require(idToken.isNotBlank()) {
            "Google authentication returned an empty token"
        }

        val response = authApiService.googleLogin(
            GoogleAuthRequestDto(idToken)
        )

        response.result.error?.let { throw AuthApiException(it) }

        val authResult = response.result.data?.toDomain()
            ?: throw IllegalStateException("No Google login data returned")

        saveSession(authResult)
        authResult
    }

    override suspend fun refreshToken(): Result<AuthTokens> = execute {
        val refreshToken = sessionDataSource.getRefreshToken().first()

        require(refreshToken.isNotBlank()) {
            "Refresh token is missing"
        }

        val response = authApiService.refreshToken(
            RefreshTokenRequestDto(refreshToken)
        )

        response.result.error?.let { apiError ->
            if (apiError.code in setOf(
                "TOKEN_EXPIRED", "SESSION_INACTIVE", "TOKEN_REVOKED",
                "TOKEN_REUSE_DETECTED", "TOKEN_INVALID", "TOKEN_MALFORMED",
                "USER_INACTIVE"
            )) {
                sessionDataSource.clearSession()
            }

            throw AuthApiException(apiError)
        }

        val tokens = response.result.data?.toDomain(refreshToken)
            ?: throw IllegalStateException("No refreshed tokens returned")

        val userId = sessionDataSource.getUserId().first()

        sessionDataSource.saveSession(
            userId = userId,
            accessToken = tokens.accessToken,
            refreshToken = tokens.refreshToken,
            sessionId = tokens.sessionId
        )

        tokens
    }

    override suspend fun resetPassword(
        email: String,
        otpCode: String,
        newPassword: String
    ): Result<Unit> = execute {
        val response = authApiService.resetPassword(
            PasswordResetRequestDto(email, otpCode, newPassword)
        )

        response.result.error?.let { throw AuthApiException(it) }

        if (response.result.data == null) {
            throw IllegalStateException("No password reset response returned")
        }

        // The backend invalidates existing sessions after password reset.
        sessionDataSource.clearSession()
    }

    override suspend fun logout(allDevices: Boolean): Result<Unit> {
        return try {
            val response = authApiService.logout(LogoutRequestDto(allDevices))

            response.result.error?.let { throw AuthApiException(it) }

            if (response.result.data == null) {
                throw IllegalStateException("No logout response returned")
            }

            // Clear all caches and session data
            cacheManager.clearAllCaches(true)

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(AuthError.TIMEOUT)
        } catch (e: IOException) {
            Result.failure(AuthError.NO_INTERNET)
        } catch (e: AuthApiException) {
            Result.failure(e.toAuthError())
        } catch (e: HttpException) {
            Result.failure(
                when (e.code()) {
                    401, 403 -> AuthError.UNAUTHORIZED
                    429 -> AuthError.RATE_LIMIT_EXCEEDED
                    408, 504 -> AuthError.TIMEOUT
                    else -> AuthError.UNKNOWN
                }
            )
        } catch (e: Exception) {
            Result.failure(AuthError.UNKNOWN)
        }
    }

    override suspend fun restoreAccount(
        email: String,
        password: String
    ): Result<AuthResult> = RequestCoordinator.withAuthLock {
        execute {
            val response = authApiService.restoreAccount(
                RestoreAccountRequestDto(email, password, restoreConfirmation = true)
            )

            response.result.error?.let { throw AuthApiException(it) }

            val authResult = response.result.data?.toDomain()
                ?: throw IllegalStateException("No restore-account data returned")

            saveSession(authResult)
            authResult
        }
    }

    private suspend fun saveSession(auth: AuthResult) {
        sessionDataSource.saveSession(
            userId = auth.user.id,
            accessToken = auth.accessToken,
            refreshToken = auth.refreshToken,
            sessionId = auth.sessionId
        )
    }

    private suspend fun <T> execute(
        block: suspend () -> T
    ): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: SocketTimeoutException) {
            Result.failure(AuthError.TIMEOUT)
        } catch (e: IOException) {
            Result.failure(AuthError.NO_INTERNET)
        } catch (e: AuthApiException) {
            Result.failure(e.toAuthError())
        } catch (e: HttpException) {
            val apiError = extractApiError(e)
            if (apiError != null) {
                Result.failure(AuthApiException(apiError).toAuthError())
            } else {
                when (e.code()) {
                    401, 403 -> Result.failure(AuthError.UNAUTHORIZED)
                    409 -> Result.failure(AuthError.ACCOUNT_ALREADY_EXISTS)
                    429 -> Result.failure(AuthError.RATE_LIMIT_EXCEEDED)
                    408, 504 -> Result.failure(AuthError.TIMEOUT)
                    else -> Result.failure(AuthError.UNKNOWN)
                }
            }
        } catch (e: Exception) {
            Result.failure(AuthError.UNKNOWN)
        }
    }

    private fun extractApiError(e: HttpException): ApiErrorDto? {
        return try {
            val body = e.response()?.errorBody()?.string()?.trim()
            if (body.isNullOrBlank()) return null
            json.decodeFromString<AuthActionResponseDto>(body).result.error
        } catch (_: Exception) {
            null
        }
    }

    private fun AuthApiException.toAuthError(): AuthError {
        return when (apiError.code) {
            "INVALID_CREDENTIALS" -> AuthError.INVALID_CREDENTIALS
            "OTP_INVALID" -> AuthError.INVALID_OTP
            "OTP_EXPIRED" -> AuthError.OTP_EXPIRED
            "OTP_MAX_ATTEMPTS" -> AuthError.OTP_MAX_ATTEMPTS
            "OTP_LOCKED" -> AuthError.OTP_MAX_ATTEMPTS
            "RATE_LIMIT_EXCEEDED" -> AuthError.RATE_LIMIT_EXCEEDED
            "TOO_MANY_REQUESTS" -> AuthError.RATE_LIMIT_EXCEEDED
            "CONFLICT" -> AuthError.ACCOUNT_ALREADY_EXISTS
            "ACCOUNT_PENDING_DELETION" -> AuthError.ACCOUNT_PENDING_DELETION
            "VALIDATION_FAILED" -> AuthError.VALIDATION_FAILED
            "NOT_FOUND" -> AuthError.ACCOUNT_NOT_FOUND
            "UNAUTHORIZED" -> {
                if (apiError.message.contains("password", ignoreCase = true) ||
                    apiError.message.contains("credential", ignoreCase = true)) {
                    AuthError.INVALID_CREDENTIALS
                } else {
                    AuthError.UNAUTHORIZED
                }
            }
            "FORBIDDEN" -> AuthError.UNAUTHORIZED
            "USER_INACTIVE" -> AuthError.UNAUTHORIZED
            "TOKEN_EXPIRED" -> AuthError.TOKEN_EXPIRED
            "SESSION_INACTIVE" -> AuthError.TOKEN_EXPIRED
            "TOKEN_REVOKED" -> AuthError.TOKEN_REVOKED
            "TOKEN_REUSE_DETECTED" -> AuthError.TOKEN_REVOKED
            "TOKEN_INVALID" -> AuthError.TOKEN_REVOKED
            "TOKEN_MALFORMED" -> AuthError.TOKEN_REVOKED
            else -> AuthError.UNKNOWN
        }
    }

    private class AuthApiException(
        val apiError: ApiErrorDto
    ) : Exception(apiError.message)
}