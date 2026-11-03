package com.buildsol.sakhicare.data.remote.dto.periodlog

import kotlinx.serialization.Serializable

/**
 * API payload for a single logged day. The wire format keeps the calendar date as a
 * `YYYY-MM-DD` string; only the domain model uses epoch-millisecond timestamps.
 *
 * [id], [createdAt] and [updatedAt] are absent from the range-query response, so they are optional.
 */
@Serializable
data class PeriodLogDto(
    val date: String,
    val type: String,
    val id: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)
