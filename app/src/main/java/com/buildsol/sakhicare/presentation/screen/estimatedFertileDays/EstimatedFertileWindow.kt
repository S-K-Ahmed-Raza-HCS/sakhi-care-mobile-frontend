package com.buildsol.sakhicare.presentation.screen.estimatedFertileDays

import java.time.LocalDate

/**
 * A single estimated fertile window (inclusive start/end).
 *
 * Uses java. Time — make sure core library desugaring is enabled if your
 * minSdk is below 26.
 */
data class EstimatedFertileWindow(
    val start: LocalDate,
    val end: LocalDate,
)

/**
 * Computes the estimated fertile window from the user's stored cycle
 * history. The ViewModel depends on this abstraction (Dependency Inversion)
 * rather than a concrete Room DAO / repository, so it stays testable and the
 * real calculation can be swapped in without touching UI or ViewModel code.
 *
 * Bind your real implementation in your Koin module, e.g.:
 *   single<FertileWindowProvider> { RealFertileWindowProvider(get()) }
 */
fun interface FertileWindowProvider {
    suspend fun getEstimatedWindow(): EstimatedFertileWindow
}