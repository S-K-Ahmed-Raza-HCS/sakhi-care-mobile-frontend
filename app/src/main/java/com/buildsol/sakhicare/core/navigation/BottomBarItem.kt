package com.buildsol.sakhicare.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomBarItem(
    val label: String,
    val icon: ImageVector
) {
    HOME(
        label = "Home",
        icon = Icons.Default.Home
    ),
    CYCLE(
        label = "My cycle",
        icon = Icons.Default.WaterDrop
    ),
    LOG(
        label = "Log",
        icon = Icons.Default.Add
    ),
    PROFILE(
        label = "Profile",
        icon = Icons.Default.BarChart
    ),
}