package com.buildsol.sakhicare.presentation.screen.helpAndSuggestion

import com.buildsol.sakhicare.domain.model.HelpSupportCategory

data class HelpSupportUiState(
    val category: HelpSupportCategory =
        HelpSupportCategory.SUGGESTION,

    val message: String = "",

    val isLoading: Boolean = false,

    val isSubmitted: Boolean = false,

    val error: String? = null
) {
    val characterCount: Int
        get() = message.length

    val canSubmit: Boolean
        get() = message.isNotBlank() &&
                message.length <= 500 &&
                !isLoading
}