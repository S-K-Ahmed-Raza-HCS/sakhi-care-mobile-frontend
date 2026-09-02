package com.buildsol.sakhicare.presentation.screen.estimatedFertileDays

import jakarta.inject.Inject
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.time.Duration.Companion.milliseconds

/**
 * TEMPORARY. Bind this in Koin for now so FertileDayViewModel has something
 * to call. Replace with an implementation that reads the user's actual
 * cycle history (Room) and calculates a real fertile window — the delay
 * here only exists to reproduce the "building data" loading state visually.
 *
 *   single<FertileWindowProvider> { StubFertileWindowProvider() }
 */
class StubFertileWindowProvider @Inject constructor() : FertileWindowProvider {
    override suspend fun getEstimatedWindow(): EstimatedFertileWindow {
        delay(1_500.milliseconds)
        val today = LocalDate.now()
        return EstimatedFertileWindow(start = today.plusDays(10), end = today.plusDays(15))
    }
}