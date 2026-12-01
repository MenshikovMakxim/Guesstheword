package com.example.guesstheword.ui

import com.example.guesstheword.domain.model.AttemptRecord
import com.example.guesstheword.domain.model.LeaderboardEntry
import com.example.guesstheword.domain.model.LetterStatus

data class GameUiState(
    val nickname: String = "",
    val nicknameError: String? = null,
    val isNicknameDialogVisible: Boolean = true,
    val attempts: List<AttemptRecord> = emptyList(),
    val keyboard: Map<Char, LetterStatus> = emptyMap(),
    val currentInput: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val leaderboard: List<LeaderboardEntry> = emptyList(),
    val isLeaderboardVisible: Boolean = false,
    val secretLength: Int = 0,
    val maxAttempts: Int = 6,
    val remainingAttempts: Int = 0,
    val score: Int = 0,
    val topic: String? = null,
    val message: String? = null,
    val isRoundWon: Boolean = false,
    val isRoundLost: Boolean = false,
    val revealedSecret: String? = null,
) {
    val isRoundOver: Boolean
        get() = isRoundWon || isRoundLost
}
