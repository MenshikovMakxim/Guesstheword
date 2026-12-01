package com.example.guesstheword.data

interface WordSource {
    /** Human-readable topic of the loaded words, or null when the source has no topic. */
    val topic: String?
        get() = null

    suspend fun loadWords(): List<String>
}
