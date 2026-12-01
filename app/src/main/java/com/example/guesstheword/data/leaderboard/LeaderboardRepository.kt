package com.example.guesstheword.data.leaderboard

import com.example.guesstheword.domain.model.LeaderboardEntry

interface LeaderboardRepository {
    /** Inserts or replaces the aggregate entry for a nickname. */
    suspend fun saveResult(entry: LeaderboardEntry)

    suspend fun getTopPlayers(limit: Int): List<LeaderboardEntry>

    suspend fun getPlayerBest(nickname: String): LeaderboardEntry?
}
