package com.example.guesstheword


class ArrayWordSource(private val words: List<String>) : WordSource {
    private lateinit var _words: List<String>
    /**
     * Returns the list of words provided in the constructor.
     * If the list is empty, throws EmptySource from WordSourceError exception.
     */
    override fun loadWords(): List<String> {
        if (words.isEmpty()) {
            throw WordSourceError.EmptySource
        }
        return words
    }

    /**
     * Returns a list of uppercased words, filtering out empty strings.
     * If any word is empty, throws InvalidWord from WordSourceError exception.
     */
    fun normalized(): List<String> {
        val loaded = loadWords()
        val normalized = loaded
            .filter { it.isNotEmpty() }
            .map { it.uppercase() }
        if (normalized.size != loaded.size) {
            throw WordSourceError.InvalidWord("")
        }
        return normalized
    }

    /**
     * Validates the list of words for duplicates.
     * If duplicates are found, throws DuplicateWords from WordSourceError exception with the list of duplicates.
     * Returns the normalized list of words if no duplicates are found.
     */
    fun validateWords(): List<String> {
        val normalized = normalized()
        if (containsDuplicate(normalized)) {
            throw WordSourceError.DuplicateWords(duplicates = normalized.groupingBy { it }.eachCount().filter { it.value > 1 }.keys.toList())
        }
        return normalized
    }
}