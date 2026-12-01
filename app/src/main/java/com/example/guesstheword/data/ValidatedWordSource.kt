package com.example.guesstheword.data

class ValidatedWordSource(
    val delegate: WordSource,
    private val expectedLength: Int? = null
) : WordSource {

    override val topic: String?
        get() = delegate.topic

    override suspend fun loadWords(): List<String> =
        delegate.loadWords()
            .let(::normalizeAll)
            .also(::requireNotEmpty)
            .also(::requireValidFormat)
            .distinct()

    private fun normalizeAll(raw: List<String>): List<String> =
        raw.map { it.trim().uppercase() }
            .filter { it.isNotEmpty() }

    private fun requireNotEmpty(words: List<String>) {
        if (words.isEmpty()) throw WordSourceError.EmptySource
    }

    private fun requireValidFormat(words: List<String>) {
        val invalid = words.firstOrNull { !isSingleValidWord(it) }
        if (invalid != null) throw WordSourceError.InvalidWord(invalid)
    }

    private fun isSingleValidWord(word: String): Boolean =
        hasValidLength(word) && hasOnlyAllowedChars(word)

    private fun hasValidLength(word: String): Boolean =
        expectedLength == null || word.length == expectedLength

    private fun hasOnlyAllowedChars(word: String): Boolean =
        word.all { it.isLetter() }
}