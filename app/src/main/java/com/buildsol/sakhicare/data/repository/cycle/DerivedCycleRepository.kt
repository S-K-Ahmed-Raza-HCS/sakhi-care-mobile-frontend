package com.buildsol.sakhicare.data.repository.cycle

import com.buildsol.sakhicare.domain.model.CycleHistory
import com.buildsol.sakhicare.domain.repository.CycleRepository
import com.buildsol.sakhicare.domain.usecases.ObserveCycleDataUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Adapts daily-log-derived data to the repository API already used by the UI. */
@Singleton
class DerivedCycleRepository @Inject constructor(
    private val observeCycleData: ObserveCycleDataUseCase,
) : CycleRepository {
    override fun observeHistory(): Flow<CycleHistory> = observeCycleData().map { data ->
        CycleHistory(completedCycles = data.completedCycles, freeDays = null)
    }

    override fun observeCurrentCycle() = observeCycleData().map { it.currentCycle }
}
