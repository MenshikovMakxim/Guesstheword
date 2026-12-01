package com.example.guesstheword.domain.logic

import com.example.guesstheword.domain.model.LetterStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class WordEvaluatorTest {

    @Test
    fun `exact match returns only correct statuses`() {
        val hints = WordEvaluator.evaluate("APPLE", "APPLE")

        assertEquals(
            listOf(
                LetterStatus.CORRECT,
                LetterStatus.CORRECT,
                LetterStatus.CORRECT,
                LetterStatus.CORRECT,
                LetterStatus.CORRECT,
            ),
            hints.map { it.status },
        )
    }

    @Test
    fun `absent and present letters are distinguished`() {
        val hints = WordEvaluator.evaluate("APPLE", "GRAPE")

        assertEquals(
            listOf(
                LetterStatus.ABSENT,
                LetterStatus.ABSENT,
                LetterStatus.PRESENT,
                LetterStatus.PRESENT,
                LetterStatus.CORRECT,
            ),
            hints.map { it.status },
        )
    }

    @Test
    fun `duplicate guess letters respect secret counts`() {
        val hints = WordEvaluator.evaluate("APPLE", "PAPER")

        assertEquals(
            listOf(
                LetterStatus.PRESENT,
                LetterStatus.PRESENT,
                LetterStatus.CORRECT,
                LetterStatus.PRESENT,
                LetterStatus.ABSENT,
            ),
            hints.map { it.status },
        )
    }

    @Test
    fun `extra duplicate guess letters become absent`() {
        val hints = WordEvaluator.evaluate("BANAL", "NANNY")

        assertEquals(
            listOf(
                LetterStatus.ABSENT,
                LetterStatus.CORRECT,
                LetterStatus.CORRECT,
                LetterStatus.ABSENT,
                LetterStatus.ABSENT,
            ),
            hints.map { it.status },
        )
    }

    @Test
    fun `evaluation is case insensitive`() {
        val hints = WordEvaluator.evaluate("apple", "Apple")

        assertEquals(List(5) { LetterStatus.CORRECT }, hints.map { it.status })
    }
}
