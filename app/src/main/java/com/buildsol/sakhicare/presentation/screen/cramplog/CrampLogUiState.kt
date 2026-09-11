@file:Suppress("MemberVisibilityCanBePrivate")

package com.buildsol.sakhicare.presentation.screen.cramplog

import java.time.LocalDate

/**
 * UI state for CrampLog screen following WaterLog pattern
 * Contains all fields needed for the 4-pager flow
 */
data class CrampLogUiState(
    val currentPage: Int = 0,
    val selectedDate: LocalDate? = null,
    val symptomSeverity: Int = 1,
    val flowIntensity: Int = 1,
    val symptoms: List<String> = emptyList(),
    val notes: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    // Validation helpers
    val canProceedToNext: Boolean
        get() = when (currentPage) {
            0 -> selectedDate != null // Date page
            1 -> symptoms.isNotEmpty() // Symptoms page
            2 -> flowIntensity >= 1 && flowIntensity <= 10 // Flow page
            3 -> true // Notes page
            else -> false
        }

    val isFirstPage: Boolean get() = currentPage == 0
    val isLastPage: Boolean get() = currentPage == 3
}
