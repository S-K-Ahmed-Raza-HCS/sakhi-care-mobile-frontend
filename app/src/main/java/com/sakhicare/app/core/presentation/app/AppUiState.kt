package com.sakhicare.app.core.presentation.app

import com.sakhicare.app.core.presentation.dialog.DialogUiState

data class AppUiState(
    val showTopBar: Boolean = true,
    val topBarTitle: String = "",
    val isLoading: Boolean = false,
    val showDialog:Boolean = false,
    val dialog: DialogUiState? = null
)