package com.example.guesstheword.domain.model

enum class LetterStatus {
    CORRECT,
    PRESENT,
    ABSENT;

    val priority: Int
        get() = when (this) {
            CORRECT -> 3
            PRESENT -> 2
            ABSENT -> 1
        }
}
