package com.example.guesstheword.domain.model

sealed class GuessResult {
    data class Ignored(val reason: String) : GuessResult()

    data class InvalidLength(val expected: Int) : GuessResult()

    data class Miss(val hints: List<LetterHint>) : GuessResult()

    data class Win(val attempts: Int) : GuessResult()

    data class Lose(val secret: String) : GuessResult()
}
