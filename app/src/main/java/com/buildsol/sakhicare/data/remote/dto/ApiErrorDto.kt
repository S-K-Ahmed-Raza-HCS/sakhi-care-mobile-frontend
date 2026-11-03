package com.buildsol.sakhicare.data.remote.dto

import kotlinx.serialization.Serializable

/** Error branch of the `{ "result": { "data", "error" } }` envelope. */
@Serializable
data class ApiErrorDto(
    val code: String? = null,
    val message: String? = null,
)
