package com.buildsol.sakhicare.core.model

enum class ProfileError(
    override val message: String
) : Error {
    EMPTY_PROFILE("Profile has no data "),
    INVALID_RESPONSE("Invalid text response"),
    UNKNOWN("Something went wrong while loading text")
}