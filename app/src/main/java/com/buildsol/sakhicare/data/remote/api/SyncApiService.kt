package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.CycleDto
import com.buildsol.sakhicare.data.remote.dto.DischargeLogDto
import com.buildsol.sakhicare.data.remote.dto.FlowLogDto
import com.buildsol.sakhicare.data.remote.dto.MoodLogDto
import com.buildsol.sakhicare.data.remote.dto.PainLogDto
import com.buildsol.sakhicare.data.remote.dto.SyncResponseDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * Hit ONLY by the background sync worker — not by ViewModels/repositories directly
 * for foreground reads (those always read Room). Mirrors the video's pattern of
 * keeping sync separate from live CRUD, extended across all 5 log entity types.
 */
interface SyncApiService {

    // ---- Cycles ----
    @POST("sync/cycles")
    suspend fun pushCycles(@Header("Authorization") token: String, @Body items: List<CycleDto>): SyncResponseDto

    @GET("sync/cycles")
    suspend fun pullCycles(@Header("Authorization") token: String, @Query("since") since: Long): List<CycleDto>

    // ---- Mood logs ----
    @POST("sync/mood-logs")
    suspend fun pushMoodLogs(@Header("Authorization") token: String, @Body items: List<MoodLogDto>): SyncResponseDto

    @GET("sync/mood-logs")
    suspend fun pullMoodLogs(@Header("Authorization") token: String, @Query("since") since: Long): List<MoodLogDto>

    // ---- Flow (pad count) logs ----
    @POST("sync/flow-logs")
    suspend fun pushFlowLogs(@Header("Authorization") token: String, @Body items: List<FlowLogDto>): SyncResponseDto

    @GET("sync/flow-logs")
    suspend fun pullFlowLogs(@Header("Authorization") token: String, @Query("since") since: Long): List<FlowLogDto>

    // ---- Discharge logs ----
    @POST("sync/discharge-logs")
    suspend fun pushDischargeLogs(@Header("Authorization") token: String, @Body items: List<DischargeLogDto>): SyncResponseDto

    @GET("sync/discharge-logs")
    suspend fun pullDischargeLogs(@Header("Authorization") token: String, @Query("since") since: Long): List<DischargeLogDto>

    // ---- Pain logs ----
    @POST("sync/pain-logs")
    suspend fun pushPainLogs(@Header("Authorization") token: String, @Body items: List<PainLogDto>): SyncResponseDto

    @GET("sync/pain-logs")
    suspend fun pullPainLogs(@Header("Authorization") token: String, @Query("since") since: Long): List<PainLogDto>
}