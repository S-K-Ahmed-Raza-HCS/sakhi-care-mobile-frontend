package com.buildsol.sakhicare.data.remote.dto.uiText

import kotlinx.serialization.Serializable


@Serializable
data class TextResult(
    val data: Map<String, TextDto>,
    val error: String? = null
)