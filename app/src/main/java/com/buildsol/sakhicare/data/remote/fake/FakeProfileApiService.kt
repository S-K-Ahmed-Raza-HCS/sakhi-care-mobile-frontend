package com.buildsol.sakhicare.data.remote.fake

import com.buildsol.sakhicare.data.remote.api.ProfileApiService
import com.buildsol.sakhicare.data.remote.dto.ProfileDto
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class FakeProfileApiService : ProfileApiService {
    override suspend fun getProfile(token: String): ProfileDto {
        delay(300.milliseconds)
        return MockDataProvider.profile
    }

    override suspend fun updateProfile(token: String, body: ProfileDto): ProfileDto {
        delay(300.milliseconds)
        return body
    }
}
