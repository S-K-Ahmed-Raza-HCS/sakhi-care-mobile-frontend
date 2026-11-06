package com.buildsol.sakhicare.presentation.screen.profile

import com.buildsol.sakhicare.domain.model.UpdateProfileParams
import com.buildsol.sakhicare.domain.model.UserProfile

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isAccountActionRunning: Boolean = false,
    val profile: UserProfile? = null,
    // Editable draft, kept separate from the loaded profile
    val name: String = "",
    val age: String = "",
    // Load error only. Save/logout/delete errors go through ProfileEvent.ShowMessage
    val error: String? = null
) {
    private val parsedAge: Int? get() = age.toIntOrNull()

    val isNameError: Boolean
        get() = profile != null && name.isBlank()

    val isAgeError: Boolean
        get() = age.isNotBlank() && parsedAge?.let { it in MIN_AGE..MAX_AGE } != true

    /** Only the fields that actually differ from the loaded profile, or null if nothing changed. */
    val pendingChanges: UpdateProfileParams?
        get() {
            val current = profile ?: return null
            val newName = name.trim().takeIf { it.isNotBlank() && it != current.name }
            val newAge = parsedAge?.takeIf { it in MIN_AGE..MAX_AGE && it != current.age }
            if (newName == null && newAge == null) return null
            return UpdateProfileParams(name = newName, age = newAge)
        }

    val hasDraftEdits: Boolean
        get() {
            val current = profile ?: return false
            return name != current.name || age != current.age?.toString().orEmpty()
        }

    val isBusy: Boolean get() = isSaving || isAccountActionRunning

    val canSave: Boolean
        get() = !isBusy && !isNameError && !isAgeError && pendingChanges != null

    companion object {
        const val MIN_AGE = 1
        const val MAX_AGE = 120
    }
}