package com.example.guesstheword.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class ApiWordSource(
    private val topics: List<String> = DEFAULT_TOPICS,
    private val wordLength: Int = 5,
    private val maxWords: Int = 50
) : WordSource {

    private var previousTopic: String? = null

    override var topic: String? = null
        private set

    override suspend fun loadWords(): List<String> = withContext(Dispatchers.IO) {
        val selected = selectTopic()
        val url = buildUrl(selected)

        val connection = (URL(url).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            connectTimeout = 5_000
            readTimeout = 5_000
        }

        try {
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw WordSourceError.LoadFailed(
                    IllegalStateException("HTTP ${connection.responseCode}")
                )
            }

            val jsonText = connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val words = parseWords(jsonText)
            if (words.isEmpty()) throw WordSourceError.EmptySource

            previousTopic = selected
            topic = selected
            words
        } finally {
            connection.disconnect()
        }
    }

    private fun selectTopic(): String {
        val candidates = if (topics.size > 1) {
            topics.filterNot { it == previousTopic }
        } else {
            topics
        }
        return candidates.random()
    }

    private fun buildUrl(topic: String): String {
        val encodedTopic = URLEncoder.encode(topic, "UTF-8")
        val lengthPattern = "?".repeat(wordLength)
        return "https://api.datamuse.com/words?ml=$encodedTopic&sp=$lengthPattern&max=$maxWords"
    }

    private fun parseWords(json: String): List<String> {
        val array = JSONArray(json)
        return List(array.length()) { index ->
            array.getJSONObject(index).getString("word")
        }.filter { it.length == wordLength && it.all(Char::isLetter) }
    }

    companion object {
        val DEFAULT_TOPICS = listOf(
            "Space", "Nature", "Ocean", "Music", "Sport",
            "Food", "Travel", "Science", "Animals", "Weather"
        )
    }
}