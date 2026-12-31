package com.sakhicare.app.domain.model

data class Streak(
    val currentStreak: Int,
    val longestStreak: Int,
    val completedCycles: Int,
    val maxStreak: Int,
    val lastStreakAt: String?,
    val lastStreakDate: String?,
    val incremented: Boolean,
    val wasReset: Boolean,
    val cycleCompleted: Boolean
)