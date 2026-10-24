package com.buildsol.sakhicare.data.remote.api

import com.buildsol.sakhicare.data.remote.dto.DayLogDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit contract for the daily-log endpoints. Align paths and payload names with your backend.
 * The server stores daily answers only; cycles and trends are derived in the domain layer.
 */
interface CycleDayLogApi {
    @GET("cycle/day-logs")
    suspend fun getDayLogs(@Query("from") fromDate: String): List<DayLogDto>

    @POST("cycle/day-logs")
    suspend fun upsertDayLog(@Body request: DayLogDto): DayLogDto

    @DELETE("cycle/day-logs/{date}")
    suspend fun deleteDayLog(@Path("date") date: String)
}
