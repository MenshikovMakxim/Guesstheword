package com.example.guesstheword

interface WordSource {
    fun loadWords(): List<String>
}

fun WordSource.normalizedWords(): List<String> {
    val loaded = loadWords()
    val normalized = loaded
        .map { it.uppercase() }
        .filter { it.isNotEmpty() }
    if (normalized.size != loaded.size) {
        throw WordSourceError.InvalidWord("")
    }
    return normalized
}

fun wordsResult(source: WordSource): Result<List<String>> {
    return runCatching { source.normalizedWords() }
}