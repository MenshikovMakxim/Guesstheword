package com.example.guesstheword.domain.model

data class LetterHint(
    val char: Char,
    val status: LetterStatus,
)
