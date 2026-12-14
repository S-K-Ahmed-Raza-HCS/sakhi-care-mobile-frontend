package com.sakhicare.app.domain.usecases

import com.sakhicare.app.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class SetFertileWindowEnabledUseCase @Inject constructor(
    private val prefs: UserPreferencesRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = prefs.setEnabled(enabled)
}