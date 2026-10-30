package com.example.guesstheword// Level 1 data. No rules, no printing, and no reading.

data class WordGuess(
    val secret: String,
    val attempts: List<AttemptRecord>
)

sealed class GuessResult {
    data class Ignored(val reason: String) : GuessResult()
    data object Miss : GuessResult()
    data class Win(val attempts: Int) : GuessResult()
}
