package com.buildsol.sakhicare.data.repository

import android.content.Context
import com.buildsol.sakhicare.data.auth.GoogleSignInManager
import com.buildsol.sakhicare.data.local.datastore.SessionDataSource
import com.buildsol.sakhicare.data.mapper.toDomain
import com.buildsol.sakhicare.data.remote.api.AuthApiService
import com.buildsol.sakhicare.data.remote.dto.login.GoogleAuthRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.LoginRequestDto
import com.buildsol.sakhicare.data.remote.dto.login.SignupRequestDto
import com.buildsol.sakhicare.domain.model.AuthError
import com.buildsol.sakhicare.domain.model.AuthResult
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.repository.AuthRepository
import java.io.IOException
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val authApiService: AuthApiService,
    private val sessionDataSource: SessionDataSource,
    private val googleSignInManager: GoogleSignInManager
) : AuthRepository {

    override suspend fun signup(
        email: String,
        password: String,
        name: String?
    ): Result<AuthResult> {

        return try {

            val response = authApiService.signup(
                SignupRequestDto(
                    email = email,
                    password = password,
                    name = name
                )
            )

            val data = response.result.data

            if (data == null) {
                Result.failure(
                    AuthError.UNKNOWN
                )
            } else {
                val authResult = data.toDomain()

                sessionDataSource.saveSession(
                    userId = authResult.user.id,
                    accessToken = authResult.token
                )

                Result.success(authResult)
            }

        } catch (e: IOException) {

            Result.failure(
                AuthError.NO_INTERNET
            )

        } catch (e: Exception) {

            Result.failure(
                AuthError.UNKNOWN
            )
        }
    }

    override suspend fun login(
        email: String,
        password: String
    ): Result<AuthResult> {
        return try {
            val response = authApiService.login(
                LoginRequestDto(
                    email = email,
                    password = password
                )
            )
            val data = response.result.data
            if (data == null) {
                Result.failure(AuthError.INVALID_CREDENTIALS)
            } else {
                val authResult = data.toDomain()

                sessionDataSource.saveSession(
                    userId = authResult.user.id,
                    accessToken = authResult.token
                )

                Result.success(authResult)
            }

        } catch (e: IOException) {
            Result.failure(AuthError.NO_INTERNET)
        } catch (e: Exception) {
            Result.failure(AuthError.UNKNOWN)
        }
    }

    override suspend fun googleLogin(context : Context): Result<AuthResult> {

        return try {
            val idToken = googleSignInManager.getIdToken(context)
            if (idToken.isBlank()) {
                return Result.failure(
                    AuthError.INVALID_GOOGLE_TOKEN
                )
            }
            val response = authApiService.googleLogin(
                GoogleAuthRequestDto(
                    idToken = idToken
                )
            )
            val data = response.result.data
            if (data == null) {
                Result.failure(AuthError.UNKNOWN)
            } else {
                val authResult = data.toDomain()

                sessionDataSource.saveSession(
                    userId = authResult.user.id,
                    accessToken = authResult.token
                )

                Result.success(authResult)
            }
        } catch (e: IOException) {
            Result.failure(AuthError.NO_INTERNET)
        } catch (e: Exception) {
            Result.failure(AuthError.UNKNOWN)
        }
    }
}