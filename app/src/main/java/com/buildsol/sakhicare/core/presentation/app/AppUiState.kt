package com.buildsol.sakhicare.core.presentation.app

import com.buildsol.sakhicare.core.presentation.dialog.DialogUiState

data class AppUiState(
    val showTopBar: Boolean = true,
    val topBarTitle: String = "",
    val isLoading: Boolean = false,
    val showDialog:Boolean = false,
    val dialog: DialogUiState? = null
)