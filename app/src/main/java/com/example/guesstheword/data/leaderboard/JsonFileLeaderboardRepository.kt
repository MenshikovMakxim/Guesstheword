package com.example.guesstheword.data.leaderboard

import com.example.guesstheword.domain.model.LeaderboardEntry
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject

class JsonFileLeaderboardRepository(private val file: File) : LeaderboardRepository {

    private val mutex = Mutex()

    override suspend fun saveResult(entry: LeaderboardEntry) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val updated = readEntries()
                .filterNot { it.nickname == entry.nickname } + entry
            writeEntries(updated)
        }
    }

    override suspend fun getTopPlayers(limit: Int): List<LeaderboardEntry> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                readEntries()
                    .sortedWith(LEADERBOARD_COMPARATOR)
                    .take(limit.coerceAtLeast(0))
            }
        }

    override suspend fun getPlayerBest(nickname: String): LeaderboardEntry? =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                readEntries().firstOrNull { it.nickname == nickname }
            }
        }

    private fun readEntries(): List<LeaderboardEntry> {
        if (!file.exists()) {
            return emptyList()
        }
        val text = file.readText().trim()
        if (text.isEmpty()) {
            return emptyList()
        }
        return runCatching {
            leaderboardJson.parseToJsonElement(text).jsonArray
                .map { it.jsonObject.toLeaderboardEntry() }
        }.getOrElse { emptyList() }
    }

    private fun writeEntries(entries: List<LeaderboardEntry>) {
        val parent = file.absoluteFile.parentFile
        parent?.mkdirs()

        val text = leaderboardJson.encodeToString(
            JsonElement.serializer(),
            entries.toJsonArray(),
        )
        val temp = File(parent, "${file.name}.tmp")
        temp.writeText(text)

        if (!temp.renameTo(file)) {
            file.writeText(text)
            temp.delete()
        }
    }
}
