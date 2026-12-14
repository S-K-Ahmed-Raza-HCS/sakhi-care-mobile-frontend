package com.sakhicare.app.domain.model

sealed interface StartupDecision {

    data object Continue : StartupDecision

    data class Maintenance(
        val message: String
    ) : StartupDecision

    data object ForceUpdate : StartupDecision

    data object SoftUpdate : StartupDecision
}