package com.buildsol.sakhicare.core.presentation.dialog

import androidx.annotation.DrawableRes

data class DialogUiState(
    val title: String = "",
    val confirmButtonText: String = "Confirm",
    val rejectButtonText: String = "Cancel",
    val description: String? = null,
    val onDismiss: (() -> Unit)? = null,
    val onReject : (() -> Unit) = {},
    val onConfirm: () -> Unit = {}
)