@file:Suppress("MemberVisibilityCanBePrivate")

package com.buildsol.sakhicare.presentation.screen.painlog

import java.time.LocalDate

/**
 * UI state for PainLog screen using a horizontal pager.
 * Holds the current page index and optional loading/error states.
 */
data class PainLogUiState(
    val currentPage: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val isFirstPage: Boolean get() = currentPage == 0
    val isLastPage: Boolean get() = currentPage == PAGE_COUNT - 1
    companion object {
        const val PAGE_COUNT = 4
    }
}
