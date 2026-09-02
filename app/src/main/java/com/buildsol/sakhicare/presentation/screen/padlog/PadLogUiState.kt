package com.buildsol.sakhicare.presentation.screen.padlog

data class PadLogUiState(
    val level: Int = 0,
    val min: Int = 0,
    val max: Int = 5
) {
    val canIncrement: Boolean get() = level < max
    val canDecrement: Boolean get() = level > min
}