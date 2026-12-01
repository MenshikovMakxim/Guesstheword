package com.example.guesstheword.data.leaderboard

import com.example.guesstheword.domain.model.LeaderboardEntry
import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class LeaderboardRepositoryTest {

    private lateinit var file: File

    @Before
    fun setUp() {
        file = File.createTempFile("leaderboard", ".json")
        file.delete()
    }

    @After
    fun tearDown() {
        file.delete()
        File(file.parentFile, "${file.name}.tmp").delete()
    }

    @Test
    fun `json repository saves and sorts entries`() = runBlocking {
        val repository = JsonFileLeaderboardRepository(file)
        repository.saveResult(entry("Alice", score = 3, timestamp = 1))
        repository.saveResult(entry("Bob", score = 5, timestamp = 2))
        repository.saveResult(entry("Cara", score = 3, timestamp = 3))

        val top = repository.getTopPlayers(10)

        assertEquals(listOf("Bob", "Alice", "Cara"), top.map { it.nickname })
    }

    @Test
    fun `json repository updates an existing nickname`() = runBlocking {
        val repository = JsonFileLeaderboardRepository(file)
        repository.saveResult(entry("Alice", score = 3, timestamp = 1))
        repository.saveResult(entry("Alice", score = 4, timestamp = 2))

        val best = repository.getPlayerBest("Alice")!!
        assertEquals(4, best.score)
        assertEquals(1, repository.getTopPlayers(10).size)
    }

    @Test
    fun `missing and corrupt files are treated as empty`() = runBlocking {
        val repository = JsonFileLeaderboardRepository(file)
        assertTrue(repository.getTopPlayers(10).isEmpty())
        assertNull(repository.getPlayerBest("Alice"))

        file.writeText("not a json document")
        assertTrue(repository.getTopPlayers(10).isEmpty())
    }

    @Test
    fun `in memory repository works`() = runBlocking {
        val repository = InMemoryLeaderboardRepository()
        repository.saveResult(entry("Alice", score = 3, timestamp = 1))
        repository.saveResult(entry("Bob", score = 5, timestamp = 2))

        assertEquals(listOf("Bob", "Alice"), repository.getTopPlayers(10).map { it.nickname })
        assertEquals(5, repository.getPlayerBest("Bob")!!.score)
    }

    @Test
    fun `zero limit returns no players`() = runBlocking {
        val repository = JsonFileLeaderboardRepository(file)
        repository.saveResult(entry("Alice", score = 3, timestamp = 1))

        assertTrue(repository.getTopPlayers(0).isEmpty())
    }

    private fun entry(
        nickname: String,
        score: Int,
        timestamp: Long,
    ): LeaderboardEntry = LeaderboardEntry(
        nickname = nickname,
        score = score,
        timestamp = timestamp,
    )
}
