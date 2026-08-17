package com.buildsol.sakhicare.data.remote.fake

import com.buildsol.sakhicare.data.remote.api.AuthApiService
import com.buildsol.sakhicare.data.remote.dto.AuthResponseDto
import com.buildsol.sakhicare.data.remote.dto.LoginRequestDto
import com.buildsol.sakhicare.data.remote.dto.RefreshRequestDto
import com.buildsol.sakhicare.data.remote.dto.RegisterRequestDto
import kotlinx.coroutines.delay
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds

class FakeAuthApiService : AuthApiService {

    override suspend fun register(body: RegisterRequestDto): AuthResponseDto {
        delay(600.milliseconds)
        return AuthResponseDto(
            userId = UUID.randomUUID().toString(),
            accessToken = "fake-access-${UUID.randomUUID()}",
            refreshToken = "fake-refresh-${UUID.randomUUID()}",
            expiresIn = TIME_UNIT_HOUR
        )
    }

    override suspend fun login(body: LoginRequestDto): AuthResponseDto {
        delay(600.milliseconds)
        // simulate a bad-password case for testing error handling
        if (body.password == "wrongpass") throw Exception("401: invalid credentials")
        return AuthResponseDto(
            userId = MockDataProvider.MOCK_PROFILE_ID,
            accessToken = "fake-access-token",
            refreshToken = "fake-refresh-token",
            expiresIn = TIME_UNIT_HOUR
        )
    }

    override suspend fun refresh(body: RefreshRequestDto): AuthResponseDto {
        delay(300.milliseconds)
        return AuthResponseDto(
            userId = MockDataProvider.MOCK_PROFILE_ID,
            accessToken = "fake-access-token-refreshed",
            refreshToken = body.refreshToken,
            expiresIn = TIME_UNIT_HOUR
        )
    }

    companion object {
        private const val TIME_UNIT_HOUR = 3600L
    }
}
