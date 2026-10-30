package com.example.guesstheword
import java.util.UUID

data class AttemptRecord(
    val id: String = UUID.randomUUID().toString(),
    val word: String,
    val isCorrect: Boolean,
)

