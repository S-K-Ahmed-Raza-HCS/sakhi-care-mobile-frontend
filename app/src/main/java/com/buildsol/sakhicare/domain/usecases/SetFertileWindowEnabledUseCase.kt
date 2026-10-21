package com.buildsol.sakhicare.domain.usecases

import com.buildsol.sakhicare.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class SetFertileWindowEnabledUseCase @Inject constructor(
    private val prefs: UserPreferencesRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = prefs.setEnabled(enabled)
}