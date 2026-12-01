package com.example.guesstheword.domain.logic

import com.example.guesstheword.domain.model.AttemptRecord
import com.example.guesstheword.domain.model.GuessResult
import com.example.guesstheword.domain.model.LetterStatus
import com.example.guesstheword.domain.model.WordGuess
import com.example.guesstheword.util.DEFAULT_MAX_ATTEMPTS
import com.example.guesstheword.util.normalizedWord

/**
 * Pure round rules. This class never reads input, never prints, and never persists data.
 */
class GameSession(
    words: List<String>,
    maxAttempts: Int = DEFAULT_MAX_ATTEMPTS,
) {
    private val allWords: List<String>
    private var game: WordGuess

    init {
        require(maxAttempts > 0) { "maxAttempts must be greater than zero" }
        val normalizedWords = words.map { it.normalizedWord }.filter { it.isNotEmpty() }
        require(normalizedWords.isNotEmpty()) { "The word list must not be empty" }
        allWords = normalizedWords
        game = newGame(maxAttempts)
    }

    var score: Int = 0
        private set

    val secretLength: Int
        get() = game.secret.length

    val currentGame: WordGuess
        get() = game

    val maxAttempts: Int
        get() = game.maxAttempts

    val isRoundWon: Boolean
        get() = game.isWon

    val isRoundLost: Boolean
        get() = game.isLost

    /**
     * Applies one guess:
     * - empty input and repeated words are ignored;
     * - words of the wrong length return InvalidLength;
     * - a correct word stores a winning attempt, increments score and returns Win;
     * - the last wrong attempt returns Lose with the revealed secret;
     * - any other wrong attempt returns Miss with letter hints.
     */
    fun guess(raw: String): GuessResult {
        if (game.isWon) {
            return GuessResult.Ignored("The round is already won.")
        }
        if (game.isLost) {
            return GuessResult.Ignored("No attempts left. Restart to play again.")
        }

        val guess = raw.normalizedWord
        if (guess.isEmpty()) {
            return GuessResult.Ignored("The guess is empty.")
        }
        if (guess.length != game.secret.length) {
            return GuessResult.InvalidLength(expected = game.secret.length)
        }
        if (game.attempts.any { it.word == guess }) {
            return GuessResult.Ignored("The word has already been tried.")
        }

        val hints = WordEvaluator.evaluate(game.secret, guess)
        val isCorrect = hints.all { it.status == LetterStatus.CORRECT }
        val record = AttemptRecord(word = guess, hints = hints, isCorrect = isCorrect)
        game = game.copy(attempts = game.attempts + record)

        return when {
            isCorrect -> {
                score++
                GuessResult.Win(attempts = game.attempts.size)
            }

            game.remainingAttempts == 0 -> GuessResult.Lose(secret = game.secret)

            else -> GuessResult.Miss(hints = hints)
        }
    }

    /** Starts a new round with a fresh secret and an empty attempt list. Score is preserved. */
    fun restart() {
        game = newGame(game.maxAttempts)
    }

    private fun newGame(maxAttempts: Int): WordGuess {
        val secret = allWords.random()
        return WordGuess(secret = secret, maxAttempts = maxAttempts)
    }
}
