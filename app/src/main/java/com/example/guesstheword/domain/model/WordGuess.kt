package com.example.guesstheword.domain.model

data class WordGuess(
    val secret: String,
    val maxAttempts: Int,
    val attempts: List<AttemptRecord> = emptyList(),
) {
    init {
        require(maxAttempts > 0) { "maxAttempts must be greater than zero" }
    }

    val remainingAttempts: Int
        get() = (maxAttempts - attempts.size).coerceAtLeast(0)

    val isWon: Boolean
        get() = attempts.lastOrNull()?.isCorrect == true

    val isLost: Boolean
        get() = !isWon && remainingAttempts == 0

    /**
     * Combines hints from all attempts. A letter keeps its strongest known status:
     * CORRECT beats PRESENT, and PRESENT beats ABSENT.
     */
    val keyboardState: Map<Char, LetterStatus>
        get() {
            val result = mutableMapOf<Char, LetterStatus>()
            attempts.forEach { attempt ->
                attempt.hints.forEach { hint ->
                    val previous = result[hint.char]
                    if (previous == null || hint.status.priority > previous.priority) {
                        result[hint.char] = hint.status
                    }
                }
            }
            return result
        }
}
