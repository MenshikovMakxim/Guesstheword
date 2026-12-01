package com.example.guesstheword.data.leaderboard

import com.example.guesstheword.domain.model.LeaderboardEntry

class InMemoryLeaderboardRepository : LeaderboardRepository {

    private val entries = mutableMapOf<String, LeaderboardEntry>()

    override suspend fun saveResult(entry: LeaderboardEntry) {
        entries[entry.nickname] = entry
    }

    override suspend fun getTopPlayers(limit: Int): List<LeaderboardEntry> =
        entries.values
            .sortedWith(LEADERBOARD_COMPARATOR)
            .take(limit.coerceAtLeast(0))

    override suspend fun getPlayerBest(nickname: String): LeaderboardEntry? = entries[nickname]
}
