package com.example.guesstheword.util

import com.example.guesstheword.domain.model.GuessResult

fun GuessResult.message(): String = when (this) {
    is GuessResult.Ignored -> "Move ignored: $reason"
    is GuessResult.InvalidLength -> "Invalid length: expected $expected letters."
    is GuessResult.Miss -> "Try again"
    is GuessResult.Win -> "Won in $attempts attempts"
    is GuessResult.Lose -> "You lost. The secret was $secret"
}
