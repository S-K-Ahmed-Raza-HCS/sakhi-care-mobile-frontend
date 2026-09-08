package com.buildsol.sakhicare.presentation.screen.whatDoesSakhiDoes.ui

import androidx.annotation.DrawableRes
import com.buildsol.sakhicare.R


data class SakhiFeature(
    val id:Int,
    @param:DrawableRes val iconRes: Int,
    val title: String,
    val description: String,
) {
    companion object {
        val defaultFeatures = listOf(
            SakhiFeature(
                id = 0,
                iconRes = R.drawable.ic_track,
                title = "Track",
                description = "Your period and cycle",
            ),
            SakhiFeature(
                id = 1,
                iconRes = R.drawable.ic_record,
                title = "Record",
                description = "Your symptoms and how you feel",
            ),
            SakhiFeature(
                id = 2,
                iconRes = R.drawable.ic_understand,
                title = "Understand",
                description = "Patterns in your own history",
            ),
        )
    }
}
