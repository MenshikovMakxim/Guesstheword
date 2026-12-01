package com.example.guesstheword.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Test

class WordSourcesTest {

    @Test
    fun `validated source trims and uppercases words`() = runBlocking {
        val source = ValidatedWordSource(
            ArrayWordSource(listOf(" apple ", "grape")),
        )

        assertEquals(listOf("APPLE", "GRAPE"), source.loadWords())
    }

    @Test
    fun `empty source throws EmptySource`() = runBlocking {
        try {
            ValidatedWordSource(ArrayWordSource(emptyList())).loadWords()
            fail("Expected EmptySource")
        } catch (_: WordSourceError.EmptySource) {
            // expected
        }
    }

    @Test
    fun `blank words are dropped`() = runBlocking {
        val source = ValidatedWordSource(ArrayWordSource(listOf("APPLE", "   ")))

        assertEquals(listOf("APPLE"), source.loadWords())
    }

    @Test
    fun `duplicate words are removed`() = runBlocking {
        val source = ValidatedWordSource(
            ArrayWordSource(listOf("apple", "APPLE", "GRAPE")),
        )

        assertEquals(listOf("APPLE", "GRAPE"), source.loadWords())
    }

    @Test
    fun `fallback uses secondary source when primary fails`() = runBlocking {
        val failing = object : WordSource {
            override suspend fun loadWords(): List<String> = error("offline")
        }
        val source = FallbackWordSource(
            primary = failing,
            fallback = ArrayWordSource(listOf("APPLE")),
        )

        assertEquals(listOf("APPLE"), source.loadWords())
    }

    @Test
    fun `fallback uses primary source when it succeeds`() = runBlocking {
        val source = FallbackWordSource(
            primary = ArrayWordSource(listOf("APPLE")),
            fallback = ArrayWordSource(listOf("GRAPE")),
        )

        assertEquals(listOf("APPLE"), source.loadWords())
    }

    @Test
    fun `fallback exposes the topic of the source that produced the words`() = runBlocking {
        val failing = object : WordSource {
            override suspend fun loadWords(): List<String> = error("offline")
        }
        val themed = object : WordSource {
            override val topic: String = "Ocean"

            override suspend fun loadWords(): List<String> = listOf("CORAL", "SQUID")
        }
        val source = FallbackWordSource(primary = failing, fallback = themed)

        assertEquals(listOf("CORAL", "SQUID"), source.loadWords())
        assertEquals("Ocean", source.topic)
    }

    @Test
    fun `fallback uses the secondary source when the primary returns no words`() = runBlocking {
        val empty = object : WordSource {
            override suspend fun loadWords(): List<String> = emptyList()
        }
        val source = FallbackWordSource(
            primary = empty,
            fallback = ArrayWordSource(listOf("APPLE")),
        )

        assertEquals(listOf("APPLE"), source.loadWords())
        assertEquals(null, source.topic)
    }
}
