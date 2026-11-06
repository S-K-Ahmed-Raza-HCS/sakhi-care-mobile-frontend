package com.buildsol.sakhicare.domain.model

import com.buildsol.sakhicare.core.model.Error

enum class TextError(
    override val message: String
) : Error {

    NETWORK_ERROR("Unable to connect to the server"),
    INVALID_RESPONSE("Received an invalid response from the server"),
    UNKNOWN("Something went wrong")
}