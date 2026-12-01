package com.example.guesstheword.domain.logic

import com.example.guesstheword.data.ArrayWordSource
import com.example.guesstheword.data.WordSourceError
import com.example.guesstheword.data.leaderboard.InMemoryLeaderboardRepository
import com.example.guesstheword.domain.model.GuessResult
import com.example.guesstheword.domain.model.LeaderboardEntry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

class GameManagerTest {

    @Test
    fun `win saves a leaderboard entry`() = runBlocking {
        val repository = InMemoryLeaderboardRepository()
        val manager = GameManager(
            session = GameSession(listOf("APPLE"), maxAttempts = 2),
            repository = repository,
        )
        manager.setPlayer("Alice")

        assertTrue(manager.submitGuess("GRAPE") is GuessResult.Miss)
        assertNull(repository.getPlayerBest("Alice"))

        val result = manager.submitGuess("APPLE")

        assertTrue(result is GuessResult.Win)
        assertEquals(2, (result as GuessResult.Win).attempts)

        val entry = repository.getPlayerBest("Alice")!!
        assertEquals("Alice", entry.nickname)
        assertEquals(1, entry.score)
    }

    @Test
    fun `new win merges with existing leaderboard stats`() = runBlocking {
        val repository = InMemoryLeaderboardRepository()
        repository.saveResult(
            LeaderboardEntry(
                nickname = "Alice",
                score = 4,
                timestamp = 0L,
            ),
        )
        val manager = GameManager(
            session = GameSession(listOf("APPLE"), maxAttempts = 2),
            repository = repository,
        )
        manager.setPlayer("Alice")

        manager.submitGuess("APPLE")

        val entry = repository.getPlayerBest("Alice")!!
        assertEquals(5, entry.score)
    }

    @Test
    fun `fetch leaderboard delegates to repository`() = runBlocking {
        val repository = InMemoryLeaderboardRepository()
        repository.saveResult(LeaderboardEntry("Bob", 2, 1L))
        val manager = GameManager(GameSession(listOf("APPLE")), repository)

        val entries = manager.fetchLeaderboard(5)

        assertEquals(listOf("Bob"), entries.map { it.nickname })
    }

    @Test
    fun `create rejects an empty source`() = runBlocking {
        try {
            GameManager.create(ArrayWordSource(emptyList()), InMemoryLeaderboardRepository())
            fail("Expected WordSourceError.EmptySource")
        } catch (_: WordSourceError.EmptySource) {
            // expected
        }
    }
}
