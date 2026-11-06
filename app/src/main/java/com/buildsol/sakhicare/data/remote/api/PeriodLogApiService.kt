package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogBatchResponse
import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogBatchUpsertRequest
import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogDeleteResponse
import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogResponse
import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogUpsertRequest
import com.buildsol.sakhicare.data.remote.dto.periodlog.PeriodLogsResponse
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit contract for the daily period-log endpoints (guide v1.2.0-bff §3.3).
 * Dates cross the wire as `YYYY-MM-DD` strings; the repositories convert to/from
 * epoch-millisecond timestamps at this boundary.
 */
interface PeriodLogApiService {

    @GET("api/v1/period-logs")
    suspend fun getDayLogs(
        @Query("startDate") startDate: String? = null,
        @Query("endDate") endDate: String? = null,
        @Query("month") month: String? = null
    ): PeriodLogsResponse

    @PUT("api/v1/period-logs/{date}")
    suspend fun upsertDayLog(
        @Path("date") date: String,
        @Body request: PeriodLogUpsertRequest
    ): PeriodLogResponse

    @DELETE("api/v1/period-logs/{date}")
    suspend fun deleteDayLog(
        @Path("date") date: String
    ): PeriodLogDeleteResponse

    @PUT("api/v1/period-logs/batch")
    suspend fun batchUpsertDayLogs(
        @Body request: PeriodLogBatchUpsertRequest
    ): PeriodLogBatchResponse
}