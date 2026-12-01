package com.example.guesstheword.data

sealed class WordSourceError : Exception() {
    data object EmptySource : WordSourceError()
    data class InvalidWord(val word: String) : WordSourceError()
    data class LoadFailed(val causeError: Throwable) : WordSourceError()
}

