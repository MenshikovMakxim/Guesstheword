package com.example.guesstheword.domain.model

data class LeaderboardEntry(
    val nickname: String,
    val score: Int,
    val timestamp: Long,
)
