package com.example.guesstheword.domain.logic

import com.example.guesstheword.domain.model.LetterHint
import com.example.guesstheword.domain.model.LetterStatus
import com.example.guesstheword.util.normalizedWord

/**
 * Pure Wordle-style evaluator. Duplicate letters are handled in two passes so a
 * letter can only be marked PRESENT as many times as it still occurs in the secret.
 */
object WordEvaluator {

    fun evaluate(secret: String, guess: String): List<LetterHint> {
        val secretWord = secret.normalizedWord
        val guessWord = guess.normalizedWord
        require(secretWord.length == guessWord.length) {
            "secret and guess must have the same length"
        }

        val hints = MutableList(guessWord.length) { index ->
            LetterHint(char = guessWord[index], status = LetterStatus.ABSENT)
        }
        val remainingSecretLetters = mutableMapOf<Char, Int>()

        secretWord.forEachIndexed { index, secretChar ->
            if (guessWord[index] == secretChar) {
                hints[index] = LetterHint(char = secretChar, status = LetterStatus.CORRECT)
            } else {
                remainingSecretLetters[secretChar] =
                    (remainingSecretLetters[secretChar] ?: 0) + 1
            }
        }

        guessWord.forEachIndexed { index, guessChar ->
            if (hints[index].status == LetterStatus.CORRECT) {
                return@forEachIndexed
            }
            val remaining = remainingSecretLetters[guessChar] ?: 0
            if (remaining > 0) {
                hints[index] = LetterHint(char = guessChar, status = LetterStatus.PRESENT)
                remainingSecretLetters[guessChar] = remaining - 1
            }
        }

        return hints
    }
}
