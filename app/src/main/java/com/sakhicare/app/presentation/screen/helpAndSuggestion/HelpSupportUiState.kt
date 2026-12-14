package com.sakhicare.app.presentation.screen.helpAndSuggestion

import com.sakhicare.app.domain.model.HelpSupportCategory

data class HelpSupportUiState(
    val category: HelpSupportCategory = HelpSupportCategory.SUGGESTION,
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