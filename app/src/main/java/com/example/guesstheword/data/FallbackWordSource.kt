package com.example.guesstheword.data

import kotlinx.coroutines.CancellationException

/**
 * Tries the primary source first and falls back to the secondary source when the
 * primary fails or returns no words. Useful for offline mode.
 */
class FallbackWordSource(
    private val primary: WordSource,
    private val fallback: WordSource,
) : WordSource {

    private var active: WordSource? = null

    override val topic: String?
        get() = active?.topic

    override suspend fun loadWords(): List<String> {
        val primaryWords = try {
            primary.loadWords()
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            emptyList()
        }

        if (primaryWords.isNotEmpty()) {
            active = primary
            return primaryWords
        }

        val fallbackWords = fallback.loadWords()
        active = fallback
        return fallbackWords
    }
}
