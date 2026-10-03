package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.model.AppConfig
import com.buildsol.sakhicare.domain.model.Result
import com.buildsol.sakhicare.domain.model.StartupDecision
import com.buildsol.sakhicare.domain.repository.AppConfigRepository
import jakarta.inject.Inject

class CheckAppConfigUseCase @Inject constructor(
    private val repository: AppConfigRepository
) {

    suspend operator fun invoke(
        currentAppVersion: String
    ): Result<StartupDecision> {

        return when (val result = repository.getConfig()) {

            is Result.Success -> {
                Result.success(
                    evaluate(
                        config = result.value,
                        currentAppVersion = currentAppVersion
                    )
                )
            }

            is Result.Failure -> {
                Result.failure(result.error)
            }
        }
    }

    private fun evaluate(
        config: AppConfig,
        currentAppVersion: String
    ): StartupDecision {

        return when {
            config.isUnderMaintenance -> {
                StartupDecision.Maintenance(
                    message = config.maintenanceMessage ?: ""
                )
            }

            compareVersions(
                currentAppVersion,
                config.minAppVersion
            ) < 0 -> {
                StartupDecision.ForceUpdate
            }

            compareVersions(
                currentAppVersion,
                config.latestAppVersion
            ) < 0 -> {
                StartupDecision.SoftUpdate
            }

            else -> {
                StartupDecision.Continue
            }
        }
    }

    private fun compareVersions(
        current: String,
        required: String
    ): Int {
        val currentParts = current
            .split(".")
            .map { it.toIntOrNull() ?: 0 }

        val requiredParts = required
            .split(".")
            .map { it.toIntOrNull() ?: 0 }

        val size = maxOf(
            currentParts.size,
            requiredParts.size
        )

        for (i in 0 until size) {
            val currentPart = currentParts.getOrElse(i) { 0 }
            val requiredPart = requiredParts.getOrElse(i) { 0 }

            if (currentPart != requiredPart) {
                return currentPart.compareTo(requiredPart)
            }
        }

        return 0
    }
}