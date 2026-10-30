package com.example.guesstheword

sealed class WordSourceError : Exception() {
    data object EmptySource : WordSourceError()
    data class InvalidWord(val word: String) : WordSourceError()

    data class DuplicateWords(val duplicates: List<String>) : WordSourceError()
}

