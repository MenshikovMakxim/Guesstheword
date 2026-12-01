package com.example.guesstheword.data.leaderboard

import com.example.guesstheword.domain.model.LeaderboardEntry
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put

internal val leaderboardJson = Json {
    ignoreUnknownKeys = true
    prettyPrint = true
}

internal fun LeaderboardEntry.toJsonObject(): JsonObject = buildJsonObject {
    put("nickname", nickname)
    put("score", score)
    put("timestamp", timestamp)
}

internal fun JsonObject.toLeaderboardEntry(): LeaderboardEntry = LeaderboardEntry(
    nickname = this["nickname"]?.jsonPrimitive?.contentOrNull ?: "",
    score = this["score"]?.jsonPrimitive?.intOrNull ?: 0,
    timestamp = this["timestamp"]?.jsonPrimitive?.longOrNull ?: 0L,
)

internal fun List<LeaderboardEntry>.toJsonArray(): JsonArray = buildJsonArray {
    forEach { add(it.toJsonObject()) }
}
