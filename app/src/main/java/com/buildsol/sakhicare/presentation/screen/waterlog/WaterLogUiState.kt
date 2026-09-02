package com.buildsol.sakhicare.presentation.screen.waterlog

data class WaterLogUiState(
    val level: Int = 3,
    val min: Int = 3,
    val max: Int = 9
) {
    val canIncrement: Boolean get() = level < max
    val canDecrement: Boolean get() = level > min
}