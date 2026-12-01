package com.example.guesstheword.data.leaderboard

import com.example.guesstheword.domain.model.LeaderboardEntry

internal val LEADERBOARD_COMPARATOR: Comparator<LeaderboardEntry> =
    compareByDescending<LeaderboardEntry> { it.score }
