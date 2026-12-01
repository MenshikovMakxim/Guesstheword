package com.example.guesstheword.domain.logic

import com.example.guesstheword.domain.model.GuessResult
import com.example.guesstheword.domain.model.LetterStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSessionTest {

    @Test
    fun `empty guess is ignored`() {
        val session = GameSession(listOf("APPLE"))

        val result = session.guess("")

        assertTrue(result is GuessResult.Ignored)
        assertEquals("The guess is empty.", (result as GuessResult.Ignored).reason)
        assertTrue(session.currentGame.attempts.isEmpty())
    }

    @Test
    fun `wrong length returns invalid length`() {
        val session = GameSession(listOf("APPLE"))

        val result = session.guess("APP")

        assertEquals(GuessResult.InvalidLength(expected = 5), result)
        assertTrue(session.currentGame.attempts.isEmpty())
    }

    @Test
    fun `already tried word is ignored`() {
        val session = GameSession(listOf("APPLE"))

        assertTrue(session.guess("GRAPE") is GuessResult.Miss)
        val duplicate = session.guess("GRAPE")

        assertTrue(duplicate is GuessResult.Ignored)
        assertEquals(
            "The word has already been tried.",
            (duplicate as GuessResult.Ignored).reason,
        )
        assertEquals(1, session.currentGame.attempts.size)
    }

    @Test
    fun `miss stores hints and does not change score`() {
        val session = GameSession(listOf("APPLE"))

        val result = session.guess("GRAPE")

        assertTrue(result is GuessResult.Miss)
        assertEquals(5, (result as GuessResult.Miss).hints.size)
        assertEquals(1, session.currentGame.attempts.size)
        assertEquals(0, session.score)
    }

    @Test
    fun `win stores attempt and increments score`() {
        val session = GameSession(listOf("APPLE"))

        val result = session.guess("APPLE")

        assertEquals(GuessResult.Win(attempts = 1), result)
        assertEquals(1, session.score)
        assertTrue(session.isRoundWon)
        assertEquals(1, session.currentGame.attempts.size)
    }

    @Test
    fun `lose after max attempts reveals secret`() {
        val session = GameSession(listOf("APPLE"), maxAttempts = 2)

        assertTrue(session.guess("GRAPE") is GuessResult.Miss)
        val result = session.guess("LEMON")

        assertEquals(GuessResult.Lose(secret = "APPLE"), result)
        assertTrue(session.isRoundLost)
        assertEquals(0, session.currentGame.remainingAttempts)
    }

    @Test
    fun `restart clears attempts and preserves score`() {
        val session = GameSession(listOf("APPLE"))
        session.guess("APPLE")

        session.restart()

        assertEquals(1, session.score)
        assertTrue(session.currentGame.attempts.isEmpty())
        assertFalse(session.isRoundWon)
        assertFalse(session.isRoundLost)
    }

    @Test
    fun `guess after win is ignored`() {
        val session = GameSession(listOf("APPLE"))
        session.guess("APPLE")

        val result = session.guess("GRAPE")

        assertTrue(result is GuessResult.Ignored)
        assertEquals(
            "The round is already won.",
            (result as GuessResult.Ignored).reason,
        )
    }

    @Test
    fun `keyboard state keeps the strongest hint`() {
        val session = GameSession(listOf("APPLE"))
        session.guess("GRAPE")

        assertEquals(LetterStatus.PRESENT, session.currentGame.keyboardState['P'])

        session.guess("APPLE")

        assertEquals(LetterStatus.CORRECT, session.currentGame.keyboardState['P'])
        assertEquals(LetterStatus.CORRECT, session.currentGame.keyboardState['A'])
    }
}
