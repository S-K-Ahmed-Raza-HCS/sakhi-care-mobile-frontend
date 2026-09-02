package com.buildsol.sakhicare.core.presentation.dialog

import androidx.annotation.DrawableRes

data class DialogUiState(
    val title: String = "",
    @param:DrawableRes
    val icon: Int? = null,
    val confirmButtonText: String = "Confirm",
    val dismissButtonText: String = "Cancel",
    val description: String? = null,
    val onDismiss: () -> Unit = {},
    val onConfirm: () -> Unit = {}
)