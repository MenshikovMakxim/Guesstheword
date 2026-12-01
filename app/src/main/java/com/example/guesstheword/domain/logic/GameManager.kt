package com.example.guesstheword.domain.logic

import com.example.guesstheword.data.ValidatedWordSource
import com.example.guesstheword.data.WordSource
import com.example.guesstheword.data.leaderboard.LeaderboardRepository
import com.example.guesstheword.domain.model.AttemptRecord
import com.example.guesstheword.domain.model.GuessResult
import com.example.guesstheword.domain.model.LeaderboardEntry
import com.example.guesstheword.domain.model.LetterStatus
import com.example.guesstheword.util.DEFAULT_MAX_ATTEMPTS
import kotlinx.coroutines.CancellationException

/**
 * Coordinates the current round, the active player profile and the leaderboard.
 * GameSession stays isolated from persistence; GameManager is the only component
 * that knows both about rounds and records.
 */
class GameManager(
    private val session: GameSession,
    private val repository: LeaderboardRepository,
    val currentTopic: String? = null,
) {
    var currentNickname: String = ""
        private set

    val currentScore: Int
        get() = session.score

    val secretLength: Int
        get() = session.secretLength

    val maxAttempts: Int
        get() = session.maxAttempts

    val remainingAttempts: Int
        get() = session.currentGame.remainingAttempts

    val attempts: List<AttemptRecord>
        get() = session.currentGame.attempts

    val keyboardState: Map<Char, LetterStatus>
        get() = session.currentGame.keyboardState

    val isRoundWon: Boolean
        get() = session.isRoundWon

    val isRoundLost: Boolean
        get() = session.isRoundLost

    val revealedSecret: String?
        get() = if (session.isRoundLost) session.currentGame.secret else null

    fun setPlayer(nickname: String) {
        currentNickname = nickname.trim()
    }

    suspend fun submitGuess(raw: String): GuessResult {
        val result = session.guess(raw)
        if (result is GuessResult.Win) {
            saveWin()
        }
        return result
    }

    suspend fun fetchLeaderboard(limit: Int = 10): List<LeaderboardEntry> =
        repository.getTopPlayers(limit)

    fun restart() {
        session.restart()
    }

    private suspend fun saveWin() {
        val nickname = currentNickname.ifBlank { "Player" }
        val existing = loadExistingEntry(nickname)

        val entry = LeaderboardEntry(
            nickname = nickname,
            score = (existing?.score ?: 0) + 1,
            timestamp = System.currentTimeMillis(),
        )

        try {
            repository.saveResult(entry)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            // A leaderboard failure must not break the game round.
        }
    }

    private suspend fun loadExistingEntry(nickname: String): LeaderboardEntry? {
        return try {
            repository.getPlayerBest(nickname)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        suspend fun create(
            source: WordSource,
            repository: LeaderboardRepository,
            maxAttempts: Int = DEFAULT_MAX_ATTEMPTS,
        ): GameManager {
            val validated = ValidatedWordSource(source)
            val words = validated.loadWords()
            return GameManager(GameSession(words, maxAttempts), repository, validated.topic)
        }
    }
}
