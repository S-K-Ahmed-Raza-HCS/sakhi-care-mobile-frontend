package com.sakhicare.app.domain.model

import com.sakhicare.app.core.model.Error

sealed class AppConfigError(
    override val message: String
) : Error {

    data object NETWORK_ERROR : AppConfigError(
        "Unable to connect to the server"
    )

    data object INVALID_RESPONSE : AppConfigError(
        "Invalid configuration received"
    )

    data class UNKNOWN(override val message: String) : AppConfigError(message)
}