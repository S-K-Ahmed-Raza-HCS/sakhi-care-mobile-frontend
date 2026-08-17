package com.buildsol.sakhicare.data.remote.fake

import com.buildsol.sakhicare.data.remote.api.EntitlementApiService
import com.buildsol.sakhicare.data.remote.dto.EntitlementDto
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

class FakeEntitlementApiService(
    private val mockIsPremium: Boolean = false   // flip this to test premium UI
) : EntitlementApiService {
    override suspend fun getEntitlement(token: String): EntitlementDto {
        delay(300.milliseconds)
        return EntitlementDto(
            isPremium = mockIsPremium,
            expiresAt = if (mockIsPremium) System.currentTimeMillis() + 30L * 24 * 60 * 60 * 1000 else null
        )
    }
}
