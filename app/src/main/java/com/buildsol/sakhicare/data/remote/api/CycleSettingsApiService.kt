package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.cyclesettings.CycleSettingsPatchRequest
import com.buildsol.sakhicare.data.remote.dto.cyclesettings.CycleSettingsResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH

/** Contract for `/api/v1/cycle-settings` (guide v1.2.0-bff §3.2). */
interface CycleSettingsApiService {

    /** Returns stored values, or the clinical defaults (28 / 5) for first-time users. */
    @GET("api/v1/cycle-settings")
    suspend fun getSettings(): CycleSettingsResponse

    @PATCH("api/v1/cycle-settings")
    suspend fun updateSettings(@Body request: CycleSettingsPatchRequest): CycleSettingsResponse
}
