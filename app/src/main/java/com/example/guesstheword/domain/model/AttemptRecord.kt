package com.example.guesstheword.domain.model

import java.util.UUID

data class AttemptRecord(
    val id: String = UUID.randomUUID().toString(),
    val word: String,
    val hints: List<LetterHint> = emptyList(),
    val isCorrect: Boolean = false,
)
