package com.buildsol.sakhicare.data.remote.dto

import kotlinx.serialization.json.JsonElement

data class PrivacyScreenDto(
    val screenKey: String,
    val version: Int,
    val components: List<PrivacyComponentDto>
)

data class PrivacyComponentDto(
    val id: String,
    val type: String,
    val order: Int,
    val actionUrl: String?,
    val style: JsonElement?,
    val content: JsonElement?
)

data class ConsentRequestDto(
    val deviceId: String,
    val consents: List<ConsentItemDto>
)

data class ConsentItemDto(
    val policyKey: String,
    val isAccepted: Boolean
)

data class ConsentResponseDto(
    val message: String,
    val status: String
)