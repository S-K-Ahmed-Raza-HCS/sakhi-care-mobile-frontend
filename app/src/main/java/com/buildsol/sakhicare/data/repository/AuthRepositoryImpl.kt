package com.buildsol.sakhicare.data.repository

import android.content.Context
import android.util.Log
import com.buildsol.sakhicare.data.auth.GoogleSignInManager
import com.buildsol.sakhicare.data.local.datastore.SessionDataSource
import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.remote.api.AuthApiService
import com.buildsol.sakhicare.data.remote.dto.login.ApiErrorDto
import com.buildsol.sakhicare.data.remote.dto.login.GoogleAuthRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.LoginRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.LogoutRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.PasswordResetRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.RefreshTokenRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.SendOtpRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.SignupRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.VerifyOtpRequestDto
import com.buildsol.sakhicare.domain.model.AuthError
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.AuthTokens
import com.buildsol.sakhicare.domain.model.OtpInfo
import com.buildsol.sakhicare.domain.model.OtpType
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionDataSource: SessionDataSource,
    private val googleSignInManager: GoogleSignInManager
) : AuthRepository {

    override suspend fun sendOtp(
        email: String,
        type: OtpType
    ): Result<OtpInfo> = execute {
        val response = authApiService.sendOtp(
            SendOtpRequestDto(email, type.name)
        )

        response.result.error?.let { throw AuthApiException(it) }

        if (response.result.data == null) {
            throw IllegalStateException("No OTP response returned")
        }
        response.result.data.toDomain()
    }

    override suspend fun verifyOtp(
        email: String,
        code: String,
        type: OtpType
    ): Result<Unit> = execute {
        val request = VerifyOtpRequestDto(email, code, type.name)
        println(request)
        Log.d("TAG", "verifyOtp: $request")
        val response = authApiService.verifyOtp(
            request
        )

        response.result.error?.let { throw AuthApiException(it) }

        if (response.result.data?.verified != true) {
            throw IllegalStateException("OTP verification failed")
        }
    }

    override suspend fun signup(
        email: String,
        password: String,
        otpCode: String,
        name: String,
        phoneNumber: String?,
        age: Int?
    ): Result<AuthResult> = execute {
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

    override suspend fun login(
        email: String,
        password: String
    ): Result<AuthResult> = execute {
        val response = authApiService.login(
            LoginRequestDto(email, password)
        )

        response.result.error?.let { throw AuthApiException(it) }

        val authResult = response.result.data?.toDomain()
            ?: throw IllegalStateException("No login data returned")

        saveSession(authResult)
        authResult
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
            if (apiError.code == "TOKEN_EXPIRED" ||
                apiError.code == "TOKEN_REVOKED"
            ) {
                sessionDataSource.clearSession()
            }

            throw AuthApiException(apiError)
        }

        val tokens = response.result.data?.toDomain()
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

    override suspend fun logout(
        allDevices: Boolean
    ): Result<Unit> = execute {
        val response = authApiService.logout(
            LogoutRequestDto(allDevices)
        )

        response.result.error?.let { throw AuthApiException(it) }

        if (response.result.data == null) {
            throw IllegalStateException("No logout response returned")
        }

        sessionDataSource.clearSession()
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
        } catch (e: IOException) {
            Result.failure(AuthError.NO_INTERNET)
        } catch (e: AuthApiException) {
            Result.failure(e.toAuthError())
        } catch (e: HttpException) {
            when (e.code()) {
                401 -> Result.failure(AuthError.UNAUTHORIZED)
                else -> Result.failure(AuthError.UNKNOWN)
            }
        } catch (e: Exception) {
            Result.failure(AuthError.UNKNOWN)
        }
    }

    private fun AuthApiException.toAuthError(): AuthError {
        return when (apiError.code) {
            "INVALID_CREDENTIALS" -> AuthError.INVALID_CREDENTIALS
            "OTP_INVALID" -> AuthError.INVALID_OTP
            "OTP_EXPIRED" -> AuthError.OTP_EXPIRED
            "OTP_MAX_ATTEMPTS" -> AuthError.OTP_MAX_ATTEMPTS
            "RATE_LIMIT_EXCEEDED" -> AuthError.RATE_LIMIT_EXCEEDED
            "CONFLICT" -> AuthError.ACCOUNT_ALREADY_EXISTS
            "ACCOUNT_PENDING_DELETION" -> AuthError.ACCOUNT_PENDING_DELETION
            "TOKEN_EXPIRED" -> AuthError.TOKEN_EXPIRED
            "TOKEN_REVOKED" -> AuthError.TOKEN_REVOKED
            else -> AuthError.UNKNOWN
        }
    }

    private class AuthApiException(
        val apiError: ApiErrorDto
    ) : Exception(apiError.message)
}