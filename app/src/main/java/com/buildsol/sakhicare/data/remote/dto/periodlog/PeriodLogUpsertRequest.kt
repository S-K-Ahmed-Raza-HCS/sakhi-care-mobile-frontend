package com.buildsol.sakhicare.data.remote.dto.periodlog

import kotlinx.serialization.Serializable

/** Body of `PUT /api/v1/period-logs/{date}`. The date itself travels in the path. */
@Serializable
data class PeriodLogUpsertRequest(
    val type: String,
    val timestamp: String? = null
)
