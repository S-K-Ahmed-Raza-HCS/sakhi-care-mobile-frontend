package com.buildsol.sakhicare.domain.model

import com.buildsol.sakhicare.domain.model.Error

enum class TextError(
    override val message: String
) : Error {
    NETWORK_ERROR("Unable to load app text"),
    INVALID_RESPONSE("Invalid text response"),
    UNKNOWN("Something went wrong while loading text")
}