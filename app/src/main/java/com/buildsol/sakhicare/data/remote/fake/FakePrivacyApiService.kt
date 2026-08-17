package com.buildsol.sakhicare.data.remote.fake

import com.buildsol.sakhicare.data.remote.api.PrivacyApiService
import com.buildsol.sakhicare.data.remote.dto.ConsentRequestDto
import com.buildsol.sakhicare.data.remote.dto.ConsentResponseDto
import com.buildsol.sakhicare.data.remote.dto.PrivacyScreenDto
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class FakePrivacyApiService : PrivacyApiService {

    override suspend fun getPrivacyPolicyScreen(
        language: String?,
        appVersion: Int?
    ): PrivacyScreenDto {

        delay(300.milliseconds)

        return MockPrivacyDataProvider.privacyScreen
    }

    override suspend fun submitConsent(
        token: String?,
        body: ConsentRequestDto
    ): ConsentResponseDto {

        delay(500.milliseconds)

        return ConsentResponseDto(
            message = "Consent recorded successfully",
            status = "SUCCESS"
        )
    }
}