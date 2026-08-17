package com.buildsol.sakhicare.data.remote.fake

import com.buildsol.sakhicare.data.remote.dto.CycleDto
import com.buildsol.sakhicare.data.remote.dto.DischargeLogDto
import com.buildsol.sakhicare.data.remote.dto.FlowLogDto
import com.buildsol.sakhicare.data.remote.dto.MoodLogDto
import com.buildsol.sakhicare.data.remote.dto.PainLogDto
import com.buildsol.sakhicare.data.remote.dto.ProfileDto

/**
 * Seed data for the fake API layer — realistic-looking period-tracker history
 * so screens (calendar, insights, trend graphs) have something to render
 * while the real backend isn't ready yet.
 */
object MockDataProvider {

    private const val DAY = 24 * 60 * 60 * 1000L
    private val now = System.currentTimeMillis()
    private fun daysAgo(n: Int) = now - (n * DAY)

    const val MOCK_PROFILE_ID = "profile-mock-001"

    val profile = ProfileDto(
        id = MOCK_PROFILE_ID,
        relationship = "SELF",
        createdAt = daysAgo(90)
    )

    // Two past cycles + one ongoing, ~28 days apart
    val cycles = mutableListOf(
        CycleDto("cycle-1", MOCK_PROFILE_ID, daysAgo(84), daysAgo(79), 28, 5, daysAgo(79)),
        CycleDto("cycle-2", MOCK_PROFILE_ID, daysAgo(56), daysAgo(51), 28, 5, daysAgo(51)),
        CycleDto("cycle-3", MOCK_PROFILE_ID, daysAgo(28), daysAgo(23), 28, 5, daysAgo(23)),
        CycleDto("cycle-4", MOCK_PROFILE_ID, daysAgo(2), null, 28, 5, daysAgo(2))
    )

    val moodLogs = mutableListOf(
        MoodLogDto("mood-1", MOCK_PROFILE_ID, "cycle-4", daysAgo(2), 4, "Overwhelmed", daysAgo(2)),
        MoodLogDto("mood-2", MOCK_PROFILE_ID, "cycle-4", daysAgo(1), 3, "Stressed", daysAgo(1)),
        MoodLogDto("mood-3", MOCK_PROFILE_ID, "cycle-4", now, 2, "Calm", now)
    )

    val flowLogs = mutableListOf(
        FlowLogDto("flow-1", MOCK_PROFILE_ID, "cycle-4", daysAgo(2), 3, "MEDIUM", daysAgo(2)),
        FlowLogDto("flow-2", MOCK_PROFILE_ID, "cycle-4", daysAgo(1), 5, "HEAVY", daysAgo(1))
    )

    val dischargeLogs = mutableListOf(
        DischargeLogDto(
            "disc-1",
            MOCK_PROFILE_ID,
            daysAgo(10),
            "Clear & White",
            "Egg-white",
            "Watery",
            "None",
            daysAgo(10)
        )
    )

    val painLogs = mutableListOf(
        PainLogDto("pain-1", MOCK_PROFILE_ID, daysAgo(2), "CenterPelvis", 7, daysAgo(2)),
        PainLogDto("pain-2", MOCK_PROFILE_ID, daysAgo(1), "LowerBack", 4, daysAgo(1))
    )
}